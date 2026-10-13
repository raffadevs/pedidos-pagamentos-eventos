package dev.raffadevs.estoque.reserva;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "reserva_estoque")
public class ReservaEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @Column(name = "produto_id", nullable = false)
    private Long produtoId;

    @Column(nullable = false)
    private int quantidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusReserva status;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected ReservaEstoque() {
    }

    public ReservaEstoque(Long pedidoId, Long produtoId, int quantidade, StatusReserva status) {
        this.pedidoId = pedidoId;
        this.produtoId = produtoId;
        this.quantidade = quantidade;
        this.status = status;
        this.criadoEm = Instant.now();
    }

    public void marcarLiberado() {
        this.status = StatusReserva.LIBERADO;
    }

    public Long getId() {
        return id;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
