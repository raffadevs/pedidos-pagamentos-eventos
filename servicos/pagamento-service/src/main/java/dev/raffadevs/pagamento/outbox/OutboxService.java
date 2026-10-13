package dev.raffadevs.pagamento.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.raffadevs.pagamento.evento.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class OutboxService {

    private static final Logger log = LoggerFactory.getLogger(OutboxService.class);
    private static final int LOTE = 50;

    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public OutboxService(OutboxRepository outboxRepository, RabbitTemplate rabbitTemplate,
                          ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void registrar(Long agregadoId, String tipoEvento, String routingKey, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            outboxRepository.save(new OutboxEvento(agregadoId, tipoEvento, routingKey, json));
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao serializar evento de outbox: " + tipoEvento, e);
        }
    }

    public void publicarPendentes() {
        List<OutboxEvento> pendentes = outboxRepository.findByPublicadoEmIsNullOrderByCriadoEmAsc(Limit.of(LOTE));
        for (OutboxEvento evento : pendentes) {
            publicarEMarcarUm(evento.getId());
        }
    }

    @Transactional
    public void publicarEMarcarUm(UUID eventoId) {
        OutboxEvento evento = outboxRepository.findById(eventoId).orElse(null);
        if (evento == null || evento.getPublicadoEm() != null) {
            return;
        }
        try {
            Message mensagem = new Message(evento.getPayload().getBytes(StandardCharsets.UTF_8),
                    propriedades(evento));
            rabbitTemplate.send(RoutingKeys.EXCHANGE, evento.getRoutingKey(), mensagem);
            evento.marcarPublicado();
        } catch (Exception e) {
            log.warn("Falha ao publicar evento de outbox {} ({}): {}", evento.getId(), evento.getTipoEvento(),
                    e.getMessage());
        }
    }

    private MessageProperties propriedades(OutboxEvento evento) {
        MessageProperties props = new MessageProperties();
        props.setContentType("application/json");
        props.setHeader("eventId", evento.getId().toString());
        props.setHeader("eventType", evento.getTipoEvento());
        return props;
    }
}
