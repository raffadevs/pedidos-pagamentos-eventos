package dev.raffadevs.pedido.pedido.dto;

import dev.raffadevs.pedido.pedido.ItemPedido;
import dev.raffadevs.pedido.pedido.Pedido;
import dev.raffadevs.pedido.pedido.StatusPedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoResponse(
        Long id, Long clienteId, StatusPedido status, BigDecimal valorTotal,
        Instant criadoEm, Instant atualizadoEm, List<ItemResponse> itens
) {
    public record ItemResponse(Long produtoId, int quantidade, BigDecimal preco) {
        static ItemResponse from(ItemPedido item) {
            return new ItemResponse(item.getProdutoId(), item.getQuantidade(), item.getPreco());
        }
    }

    public static PedidoResponse from(Pedido pedido, List<ItemPedido> itens) {
        return new PedidoResponse(pedido.getId(), pedido.getClienteId(), pedido.getStatus(), pedido.getValorTotal(),
                pedido.getCriadoEm(), pedido.getAtualizadoEm(), itens.stream().map(ItemResponse::from).toList());
    }
}
