package dev.raffadevs.notificacao.notificacao;

import dev.raffadevs.notificacao.config.RabbitConfig;
import dev.raffadevs.notificacao.evento.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NotificacaoEventoListener {

    private final NotificacaoService notificacaoService;

    public NotificacaoEventoListener(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @RabbitListener(queues = RabbitConfig.FILA_PEDIDO_CRIADO)
    public void aoPedidoCriado(PedidoCriadoEvento evento, @Header("eventId") String eventId) {
        notificacaoService.aoPedidoCriado(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_ESTOQUE_INDISPONIVEL)
    public void aoEstoqueIndisponivel(EstoqueIndisponivelEvento evento, @Header("eventId") String eventId) {
        notificacaoService.aoEstoqueIndisponivel(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_COBRANCA_CRIADA)
    public void aoCobrancaCriada(CobrancaCriadaEvento evento, @Header("eventId") String eventId) {
        notificacaoService.aoCobrancaCriada(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO_CONFIRMADO)
    public void aoPagamentoConfirmado(PagamentoConfirmadoEvento evento, @Header("eventId") String eventId) {
        notificacaoService.aoPagamentoConfirmado(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO_EXPIRADO)
    public void aoPagamentoExpirado(PagamentoExpiradoEvento evento, @Header("eventId") String eventId) {
        notificacaoService.aoPagamentoExpirado(UUID.fromString(eventId), evento);
    }
}
