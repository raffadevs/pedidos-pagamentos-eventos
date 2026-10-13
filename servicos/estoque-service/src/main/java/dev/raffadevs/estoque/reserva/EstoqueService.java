package dev.raffadevs.estoque.reserva;

import dev.raffadevs.estoque.common.IdempotenciaService;
import dev.raffadevs.estoque.evento.*;
import dev.raffadevs.estoque.outbox.OutboxService;
import dev.raffadevs.estoque.produto.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class EstoqueService {

    private final ProdutoRepository produtoRepository;
    private final ReservaEstoqueRepository reservaEstoqueRepository;
    private final OutboxService outboxService;
    private final IdempotenciaService idempotenciaService;

    public EstoqueService(ProdutoRepository produtoRepository, ReservaEstoqueRepository reservaEstoqueRepository,
                           OutboxService outboxService, IdempotenciaService idempotenciaService) {
        this.produtoRepository = produtoRepository;
        this.reservaEstoqueRepository = reservaEstoqueRepository;
        this.outboxService = outboxService;
        this.idempotenciaService = idempotenciaService;
    }

    /**
     * Tenta reservar todos os itens do pedido numa única transação local.
     * Se algum item não tiver estoque suficiente, os itens já decrementados
     * nesta MESMA tentativa são compensados (devolvidos) antes de desistir —
     * uma mini-saga interna ao próprio serviço, que espelha em pequena escala
     * a saga maior entre os quatro serviços.
     */
    @Transactional
    public void aoPedidoCriado(UUID eventId, PedidoCriadoEvento evento) {
        String consumidor = "estoque-service:pedido-criado";
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }

        List<PedidoCriadoEvento.Item> reservadosNestaTentativa = new ArrayList<>();
        String motivoFalha = null;

        for (PedidoCriadoEvento.Item item : evento.itens()) {
            int linhasAfetadas = produtoRepository.reservar(item.produtoId(), item.quantidade());
            if (linhasAfetadas == 0) {
                motivoFalha = "Produto " + item.produtoId() + " sem estoque suficiente";
                break;
            }
            reservadosNestaTentativa.add(item);
        }

        if (motivoFalha == null) {
            for (PedidoCriadoEvento.Item item : evento.itens()) {
                reservaEstoqueRepository.save(new ReservaEstoque(
                        evento.pedidoId(), item.produtoId(), item.quantidade(), StatusReserva.RESERVADO));
            }
            outboxService.registrar(evento.pedidoId(), "EstoqueReservado", RoutingKeys.ESTOQUE_RESERVADO,
                    new EstoqueReservadoEvento(evento.pedidoId(), evento.valorTotal()));
        } else {
            for (PedidoCriadoEvento.Item item : reservadosNestaTentativa) {
                produtoRepository.liberar(item.produtoId(), item.quantidade());
            }
            outboxService.registrar(evento.pedidoId(), "EstoqueIndisponivel", RoutingKeys.ESTOQUE_INDISPONIVEL,
                    new EstoqueIndisponivelEvento(evento.pedidoId(), motivoFalha));
        }

        idempotenciaService.marcarProcessada(eventId, consumidor);
    }

    /**
     * Compensação acionada pelo fim da saga por outro motivo (PIX expirado):
     * libera de volta ao estoque os itens que haviam sido reservados.
     */
    @Transactional
    public void aoPagamentoExpirado(UUID eventId, PagamentoExpiradoEvento evento) {
        String consumidor = "estoque-service:pagamento-expirado";
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }

        List<ReservaEstoque> reservas = reservaEstoqueRepository
                .findByPedidoIdAndStatus(evento.pedidoId(), StatusReserva.RESERVADO);
        for (ReservaEstoque reserva : reservas) {
            produtoRepository.liberar(reserva.getProdutoId(), reserva.getQuantidade());
            reserva.marcarLiberado();
        }

        idempotenciaService.marcarProcessada(eventId, consumidor);
    }
}
