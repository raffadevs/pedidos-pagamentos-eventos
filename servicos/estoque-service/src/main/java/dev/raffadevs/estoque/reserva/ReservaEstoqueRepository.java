package dev.raffadevs.estoque.reserva;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservaEstoqueRepository extends JpaRepository<ReservaEstoque, Long> {

    List<ReservaEstoque> findByPedidoIdAndStatus(Long pedidoId, StatusReserva status);
}
