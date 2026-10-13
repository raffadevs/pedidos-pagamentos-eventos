package dev.raffadevs.pagamento.outbox;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox")
public class OutboxEvento {

    @Id
    private UUID id;

    @Column(name = "agregado_id", nullable = false)
    private Long agregadoId;

    @Column(name = "tipo_evento", nullable = false, length = 60)
    private String tipoEvento;

    @Column(name = "routing_key", nullable = false, length = 100)
    private String routingKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    @Column(name = "publicado_em")
    private Instant publicadoEm;

    protected OutboxEvento() {
    }

    public OutboxEvento(Long agregadoId, String tipoEvento, String routingKey, String payloadJson) {
        this.id = UUID.randomUUID();
        this.agregadoId = agregadoId;
        this.tipoEvento = tipoEvento;
        this.routingKey = routingKey;
        this.payload = payloadJson;
        this.criadoEm = Instant.now();
    }

    public void marcarPublicado() {
        this.publicadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Long getAgregadoId() {
        return agregadoId;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public String getRoutingKey() {
        return routingKey;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getPublicadoEm() {
        return publicadoEm;
    }
}
