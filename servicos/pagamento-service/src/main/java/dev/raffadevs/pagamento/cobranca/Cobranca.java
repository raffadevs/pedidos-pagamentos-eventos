package dev.raffadevs.pagamento.cobranca;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "cobranca")
public class Cobranca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_id", nullable = false, unique = true)
    private Long pedidoId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "codigo_pix", nullable = false, length = 64)
    private String codigoPix;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCobranca status;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Cobranca() {
    }

    public Cobranca(Long pedidoId, BigDecimal valor, String codigoPix, Instant expiraEm) {
        this.pedidoId = pedidoId;
        this.valor = valor;
        this.codigoPix = codigoPix;
        this.status = StatusCobranca.PENDENTE;
        this.expiraEm = expiraEm;
        this.criadoEm = Instant.now();
    }

    public boolean estaPendente() {
        return status == StatusCobranca.PENDENTE;
    }

    public void marcarPaga() {
        this.status = StatusCobranca.PAGA;
    }

    public void marcarExpirada() {
        this.status = StatusCobranca.EXPIRADA;
    }

    public Long getId() {
        return id;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getCodigoPix() {
        return codigoPix;
    }

    public StatusCobranca getStatus() {
        return status;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
