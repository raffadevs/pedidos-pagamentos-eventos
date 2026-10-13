package dev.raffadevs.estoque.evento;

import java.math.BigDecimal;

public record EstoqueReservadoEvento(Long pedidoId, BigDecimal valorTotal) {
}
