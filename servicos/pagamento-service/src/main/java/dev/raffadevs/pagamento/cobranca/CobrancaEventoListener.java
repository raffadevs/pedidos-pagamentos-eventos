package dev.raffadevs.pagamento.cobranca;

import dev.raffadevs.pagamento.config.RabbitConfig;
import dev.raffadevs.pagamento.evento.EstoqueReservadoEvento;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CobrancaEventoListener {

    private final CobrancaService cobrancaService;

    public CobrancaEventoListener(CobrancaService cobrancaService) {
        this.cobrancaService = cobrancaService;
    }

    @RabbitListener(queues = RabbitConfig.FILA_ESTOQUE_RESERVADO)
    public void aoEstoqueReservado(EstoqueReservadoEvento evento, @Header("eventId") String eventId) {
        cobrancaService.aoEstoqueReservado(UUID.fromString(eventId), evento);
    }
}
