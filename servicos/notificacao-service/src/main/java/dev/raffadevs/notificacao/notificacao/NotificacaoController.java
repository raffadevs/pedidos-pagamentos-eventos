package dev.raffadevs.notificacao.notificacao;

import dev.raffadevs.notificacao.notificacao.dto.NotificacaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notificacoes")
@Tag(name = "Notificações", description = "Histórico de notificações de um pedido — espelha a saga em linguagem humana")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping("/pedido/{pedidoId}")
    @Operation(summary = "Lista as notificações geradas para um pedido, em ordem cronológica")
    public ResponseEntity<List<NotificacaoResponse>> listarPorPedido(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(notificacaoService.listarPorPedido(pedidoId));
    }
}
