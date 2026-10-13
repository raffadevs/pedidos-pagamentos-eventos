package dev.raffadevs.pagamento.evento;

import java.time.Instant;

public record CobrancaCriadaEvento(Long pedidoId, String codigoPix, Instant expiraEm) {
}
