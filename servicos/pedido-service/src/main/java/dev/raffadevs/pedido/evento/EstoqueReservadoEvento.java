package dev.raffadevs.pedido.evento;

import java.math.BigDecimal;

public record EstoqueReservadoEvento(Long pedidoId, BigDecimal valorTotal) {
}
