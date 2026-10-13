package dev.raffadevs.pedido.pedido;

import dev.raffadevs.pedido.common.IdempotenciaService;
import dev.raffadevs.pedido.common.RecursoNaoEncontradoException;
import dev.raffadevs.pedido.evento.*;
import dev.raffadevs.pedido.outbox.OutboxService;
import dev.raffadevs.pedido.pedido.dto.CriarPedidoRequest;
import dev.raffadevs.pedido.pedido.dto.PedidoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final OutboxService outboxService;
    private final IdempotenciaService idempotenciaService;

    public PedidoService(PedidoRepository pedidoRepository, ItemPedidoRepository itemPedidoRepository,
                          OutboxService outboxService, IdempotenciaService idempotenciaService) {
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.outboxService = outboxService;
        this.idempotenciaService = idempotenciaService;
    }

    @Transactional
    public PedidoResponse criar(CriarPedidoRequest request) {
        BigDecimal valorTotal = request.itens().stream()
                .map(item -> item.preco().multiply(BigDecimal.valueOf(item.quantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Pedido pedido = pedidoRepository.save(new Pedido(request.clienteId(), valorTotal));

        List<ItemPedido> itens = request.itens().stream()
                .map(item -> itemPedidoRepository.save(
                        new ItemPedido(pedido.getId(), item.produtoId(), item.quantidade(), item.preco())))
                .toList();

        var eventoItens = itens.stream()
                .map(i -> new PedidoCriadoEvento.Item(i.getProdutoId(), i.getQuantidade(), i.getPreco()))
                .toList();
        outboxService.registrar(pedido.getId(), "PedidoCriado", RoutingKeys.PEDIDO_CRIADO,
                new PedidoCriadoEvento(pedido.getId(), pedido.getClienteId(), pedido.getValorTotal(), eventoItens));

        return PedidoResponse.from(pedido, itens);
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscar(Long id) {
        Pedido pedido = buscarOuFalhar(id);
        return PedidoResponse.from(pedido, itemPedidoRepository.findByPedidoId(id));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAll().stream()
                .map(p -> PedidoResponse.from(p, itemPedidoRepository.findByPedidoId(p.getId())))
                .toList();
    }

    @Transactional
    public void aoEstoqueReservado(UUID eventId, EstoqueReservadoEvento evento) {
        String consumidor = "pedido-service:estoque-reservado";
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }
        pedidoRepository.findById(evento.pedidoId())
                .ifPresent(pedido -> pedido.mudarStatus(StatusPedido.AGUARDANDO_PAGAMENTO));
        idempotenciaService.marcarProcessada(eventId, consumidor);
    }

    @Transactional
    public void aoEstoqueIndisponivel(UUID eventId, EstoqueIndisponivelEvento evento) {
        String consumidor = "pedido-service:estoque-indisponivel";
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }
        pedidoRepository.findById(evento.pedidoId())
                .ifPresent(pedido -> pedido.mudarStatus(StatusPedido.CANCELADO));
        idempotenciaService.marcarProcessada(eventId, consumidor);
    }

    @Transactional
    public void aoPagamentoConfirmado(UUID eventId, PagamentoConfirmadoEvento evento) {
        String consumidor = "pedido-service:pagamento-confirmado";
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }
        pedidoRepository.findById(evento.pedidoId())
                .ifPresent(pedido -> pedido.mudarStatus(StatusPedido.CONFIRMADO));
        idempotenciaService.marcarProcessada(eventId, consumidor);
    }

    @Transactional
    public void aoPagamentoExpirado(UUID eventId, PagamentoExpiradoEvento evento) {
        String consumidor = "pedido-service:pagamento-expirado";
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }
        pedidoRepository.findById(evento.pedidoId())
                .ifPresent(pedido -> pedido.mudarStatus(StatusPedido.CANCELADO));
        idempotenciaService.marcarProcessada(eventId, consumidor);
    }

    private Pedido buscarOuFalhar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado"));
    }
}
