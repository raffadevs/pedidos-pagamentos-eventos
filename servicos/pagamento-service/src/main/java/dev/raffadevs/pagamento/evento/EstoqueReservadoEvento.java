package dev.raffadevs.pagamento.evento;

import java.math.BigDecimal;

public record EstoqueReservadoEvento(Long pedidoId, BigDecimal valorTotal) {
}
