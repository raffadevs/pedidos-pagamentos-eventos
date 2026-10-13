package dev.raffadevs.pagamento.cobranca;

import dev.raffadevs.pagamento.cobranca.dto.CobrancaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pagamentos")
@Tag(name = "Pagamentos", description = "Cobrança PIX simulada: consulta e confirmação (webhook)")
public class CobrancaController {

    private final CobrancaService cobrancaService;

    public CobrancaController(CobrancaService cobrancaService) {
        this.cobrancaService = cobrancaService;
    }

    @GetMapping("/pedido/{pedidoId}")
    @Operation(summary = "Consulta a cobrança PIX gerada para um pedido")
    public ResponseEntity<CobrancaResponse> buscarPorPedido(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(cobrancaService.buscarPorPedido(pedidoId));
    }

    @PostMapping("/{pedidoId}/confirmar")
    @Operation(summary = "Simula o webhook de confirmação de pagamento PIX")
    public ResponseEntity<CobrancaResponse> confirmar(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(cobrancaService.confirmar(pedidoId));
    }
}
