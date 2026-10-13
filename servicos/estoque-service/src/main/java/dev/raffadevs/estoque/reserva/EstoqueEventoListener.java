package dev.raffadevs.estoque.reserva;

import dev.raffadevs.estoque.config.RabbitConfig;
import dev.raffadevs.estoque.evento.PagamentoExpiradoEvento;
import dev.raffadevs.estoque.evento.PedidoCriadoEvento;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EstoqueEventoListener {

    private final EstoqueService estoqueService;

    public EstoqueEventoListener(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @RabbitListener(queues = RabbitConfig.FILA_PEDIDO_CRIADO)
    public void aoPedidoCriado(PedidoCriadoEvento evento, @Header("eventId") String eventId) {
        estoqueService.aoPedidoCriado(UUID.fromString(eventId), evento);
    }

    @RabbitListener(queues = RabbitConfig.FILA_PAGAMENTO_EXPIRADO)
    public void aoPagamentoExpirado(PagamentoExpiradoEvento evento, @Header("eventId") String eventId) {
        estoqueService.aoPagamentoExpirado(UUID.fromString(eventId), evento);
    }
}
