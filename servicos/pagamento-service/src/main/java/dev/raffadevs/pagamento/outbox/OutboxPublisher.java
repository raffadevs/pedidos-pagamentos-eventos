package dev.raffadevs.pagamento.outbox;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisher {

    private final OutboxService outboxService;

    public OutboxPublisher(OutboxService outboxService) {
        this.outboxService = outboxService;
    }

    @Scheduled(fixedDelayString = "${app.outbox.intervalo-ms}")
    public void publicar() {
        outboxService.publicarPendentes();
    }
}
