package dev.raffadevs.pedido.pedido;

import dev.raffadevs.pedido.config.RabbitConfig;
import dev.raffadevs.pedido.evento.EstoqueIndisponivelEvento;
import dev.raffadevs.pedido.evento.EstoqueReservadoEvento;
import dev.raffadevs.pedido.evento.PagamentoConfirmadoEvento;
import dev.raffadevs.pedido.evento.PagamentoExpiradoEvento;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PedidoEventoListener {

    private final PedidoService pedidoService;

    public PedidoEventoListener(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @RabbitListener(queues = RabbitConfig.FILA_ESTOQUE_RESERVADO)
    public void aoEstoqueReservado(EstoqueReservadoEvento evento, @Header("eventId") String eventId) {
        pedidoService.aoEstoqueReservado(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_ESTOQUE_INDISPONIVEL)
    public void aoEstoqueIndisponivel(EstoqueIndisponivelEvento evento, @Header("eventId") String eventId) {
        pedidoService.aoEstoqueIndisponivel(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO_CONFIRMADO)
    public void aoPagamentoConfirmado(PagamentoConfirmadoEvento evento, @Header("eventId") String eventId) {
        pedidoService.aoPagamentoConfirmado(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO_EXPIRADO)
    public void aoPagamentoExpirado(PagamentoExpiradoEvento evento, @Header("eventId") String eventId) {
        pedidoService.aoPagamentoExpirado(UUID.fromString(eventId), evento);
    }
}
