package dev.raffadevs.pagamento.cobranca.dto;

import dev.raffadevs.pagamento.cobranca.Cobranca;
import dev.raffadevs.pagamento.cobranca.StatusCobranca;

import java.math.BigDecimal;
import java.time.Instant;

public record CobrancaResponse(
        Long pedidoId, BigDecimal valor, String codigoPix, StatusCobranca status, Instant expiraEm
) {
    public static CobrancaResponse from(Cobranca cobranca) {
        return new CobrancaResponse(cobranca.getPedidoId(), cobranca.getValor(), cobranca.getCodigoPix(),
                cobranca.getStatus(), cobranca.getExpiraEm());
    }
}
