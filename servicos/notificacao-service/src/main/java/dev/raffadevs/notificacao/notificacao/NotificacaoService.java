package dev.raffadevs.notificacao.notificacao;

import dev.raffadevs.notificacao.common.IdempotenciaService;
import dev.raffadevs.notificacao.evento.*;
import dev.raffadevs.notificacao.notificacao.dto.NotificacaoResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Serviço de notificação deliberadamente simples: não envia e-mail de
 * verdade, apenas registra e loga a mensagem que seria enviada. O ponto do
 * projeto é a coreografia de eventos entre serviços, não um cliente de
 * e-mail — ver o projeto agendamento-de-servicos para um exemplo real de
 * envio via SMTP/MailHog.
 */
@Service
public class NotificacaoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);

    private final NotificacaoRepository notificacaoRepository;
    private final IdempotenciaService idempotenciaService;

    public NotificacaoService(NotificacaoRepository notificacaoRepository, IdempotenciaService idempotenciaService) {
        this.notificacaoRepository = notificacaoRepository;
        this.idempotenciaService = idempotenciaService;
    }

    @Transactional
    public void aoPedidoCriado(UUID eventId, PedidoCriadoEvento evento) {
        registrar(eventId, "pedido-criado", evento.pedidoId(), "PEDIDO_CRIADO",
                "Recebemos seu pedido #" + evento.pedidoId() + ". Estamos verificando o estoque.");
    }

    @Transactional
    public void aoEstoqueIndisponivel(UUID eventId, EstoqueIndisponivelEvento evento) {
        registrar(eventId, "estoque-indisponivel", evento.pedidoId(), "PEDIDO_CANCELADO",
                "Seu pedido #" + evento.pedidoId() + " foi cancelado: " + evento.motivo() + ".");
    }

    @Transactional
    public void aoCobrancaCriada(UUID eventId, CobrancaCriadaEvento evento) {
        registrar(eventId, "cobranca-criada", evento.pedidoId(), "PIX_GERADO",
                "Pague o PIX " + evento.codigoPix() + " até " + evento.expiraEm()
                        + " para confirmar o pedido #" + evento.pedidoId() + ".");
    }

    @Transactional
    public void aoPagamentoConfirmado(UUID eventId, PagamentoConfirmadoEvento evento) {
        registrar(eventId, "pagamento-confirmado", evento.pedidoId(), "PEDIDO_CONFIRMADO",
                "Pagamento confirmado! Seu pedido #" + evento.pedidoId() + " está a caminho.");
    }

    @Transactional
    public void aoPagamentoExpirado(UUID eventId, PagamentoExpiradoEvento evento) {
        registrar(eventId, "pagamento-expirado", evento.pedidoId(), "PEDIDO_CANCELADO",
                "O prazo do PIX venceu e seu pedido #" + evento.pedidoId() + " foi cancelado.");
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResponse> listarPorPedido(Long pedidoId) {
        return notificacaoRepository.findByPedidoIdOrderByEnviadoEmAsc(pedidoId).stream()
                .map(NotificacaoResponse::from)
                .toList();
    }

    private void registrar(UUID eventId, String sufixoConsumidor, Long pedidoId, String tipo, String mensagem) {
        String consumidor = "notificacao-service:" + sufixoConsumidor;
        if (idempotenciaService.jaProcessada(eventId, consumidor)) {
            return;
        }
        notificacaoRepository.save(new Notificacao(pedidoId, tipo, mensagem));
        log.info("[notificação] pedido {} - {}: {}", pedidoId, tipo, mensagem);
        idempotenciaService.marcarProcessada(eventId, consumidor);
    }
}
