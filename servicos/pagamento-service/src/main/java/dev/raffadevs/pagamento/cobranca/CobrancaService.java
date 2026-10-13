package dev.raffadevs.pagamento.cobranca;

import dev.raffadevs.pagamento.common.CobrancaJaProcessadaException;
import dev.raffadevs.pagamento.common.IdempotenciaService;
import dev.raffadevs.pagamento.common.RecursoNaoEncontradoException;
import dev.raffadevs.pagamento.cobranca.dto.CobrancaResponse;
import dev.raffadevs.pagamento.evento.CobrancaCriadaEvento;
import dev.raffadevs.pagamento.evento.EstoqueReservadoEvento;
import dev.raffadevs.pagamento.evento.PagamentoConfirmadoEvento;
import dev.raffadevs.pagamento.evento.PagamentoExpiradoEvento;
import dev.raffadevs.pagamento.evento.RoutingKeys;
import dev.raffadevs.pagamento.outbox.OutboxService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;
    private final OutboxService outboxService;
    private final IdempotenciaService idempotenciaService;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.pix.expiracao-minutos}")
    private int expiracaoMinutos;

    public CobrancaService(CobrancaRepository cobrancaRepository, OutboxService outboxService,
                            IdempotenciaService idempotenciaService) {
        this.cobrancaRepository = cobrancaRepository;
        this.outboxService = outboxService;
        this.idempotenciaService = idempotenciaService;
    }

    @Transactional
    public void aoEstoqueReservado(UUID eventId, EstoqueReservadoEvento evento) {
        String consumidor = "pagamento-service:estoque-reservado";
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }

        String codigoPix = "PIX-" + gerarCodigo();
        Instant expiraEm = Instant.now().plus(expiracaoMinutos, ChronoUnit.MINUTES);
        Cobranca cobranca = cobrancaRepository.save(
                new Cobranca(evento.pedidoId(), evento.valorTotal(), codigoPix, expiraEm));

        outboxService.registrar(evento.pedidoId(), "CobrancaCriada", RoutingKeys.COBRANCA_CRIADA,
                new CobrancaCriadaEvento(cobranca.getPedidoId(), cobranca.getCodigoPix(), cobranca.getExpiraEm()));

        idempotenciaService.marcarProcessada(eventId, consumidor);
    }

    /**
     * Simula o webhook que um provedor de PIX real chamaria ao confirmar o
     * pagamento. Só aceita a confirmação se a cobrança ainda estiver
     * PENDENTE — uma cobrança já paga ou expirada não pode ser reaberta.
     */
    @Transactional
    public CobrancaResponse confirmar(Long pedidoId) {
        Cobranca cobranca = buscarOuFalhar(pedidoId);
        if (!cobranca.estaPendente()) {
            throw new CobrancaJaProcessadaException(
                    "Esta cobrança já está " + cobranca.getStatus().name().toLowerCase() + " e não pode ser confirmada");
        }

        cobranca.marcarPaga();
        outboxService.registrar(pedidoId, "PagamentoConfirmado", RoutingKeys.PAGAMENTO_CONFIRMADO,
                new PagamentoConfirmadoEvento(pedidoId));

        return CobrancaResponse.from(cobranca);
    }

    @Transactional(readOnly = true)
    public CobrancaResponse buscarPorPedido(Long pedidoId) {
        return CobrancaResponse.from(buscarOuFalhar(pedidoId));
    }

    /**
     * Compensação por timeout: cobranças PIX pendentes que passaram do prazo
     * são marcadas como expiradas, e o evento resultante aciona o
     * cancelamento do pedido e a liberação do estoque reservado — sem
     * nenhuma ação manual.
     */
    @Scheduled(fixedDelayString = "${app.outbox.intervalo-ms}")
    @Transactional
    public void expirarCobrancasVencidas() {
        List<Cobranca> vencidas = cobrancaRepository.findByStatusAndExpiraEmBefore(
                StatusCobranca.PENDENTE, Instant.now());
        for (Cobranca cobranca : vencidas) {
            cobranca.marcarExpirada();
            outboxService.registrar(cobranca.getPedidoId(), "PagamentoExpirado", RoutingKeys.PAGAMENTO_EXPIRADO,
                    new PagamentoExpiradoEvento(cobranca.getPedidoId()));
        }
    }

    private String gerarCodigo() {
        byte[] bytes = new byte[12];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes).toUpperCase();
    }

    private Cobranca buscarOuFalhar(Long pedidoId) {
        return cobrancaRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cobrança não encontrada para este pedido"));
    }
}
