package dev.raffadevs.pedido.pedido.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record CriarPedidoRequest(
        @NotNull(message = "O cliente é obrigatório") Long clienteId,
        @NotEmpty(message = "O pedido precisa de ao menos um item")
        @Valid List<ItemRequest> itens
) {
    public record ItemRequest(
            @NotNull(message = "O produto é obrigatório") Long produtoId,
            @Min(value = 1, message = "A quantidade deve ser ao menos 1") int quantidade,
            @NotNull @Positive(message = "O preço deve ser positivo") BigDecimal preco
    ) {
    }
}
