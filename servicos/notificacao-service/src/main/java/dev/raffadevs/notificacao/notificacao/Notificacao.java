package dev.raffadevs.notificacao.notificacao;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "notificacao")
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @Column(nullable = false, length = 40)
    private String tipo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(name = "enviado_em", nullable = false)
    private Instant enviadoEm;

    protected Notificacao() {
    }

    public Notificacao(Long pedidoId, String tipo, String mensagem) {
        this.pedidoId = pedidoId;
        this.tipo = tipo;
        this.mensagem = mensagem;
        this.enviadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public String getTipo() {
        return tipo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public Instant getEnviadoEm() {
        return enviadoEm;
    }
}
