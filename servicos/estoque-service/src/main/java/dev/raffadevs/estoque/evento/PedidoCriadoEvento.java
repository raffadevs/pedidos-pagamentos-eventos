package dev.raffadevs.estoque.evento;

import java.math.BigDecimal;
import java.util.List;

public record PedidoCriadoEvento(Long pedidoId, Long clienteId, BigDecimal valorTotal, List<Item> itens) {

    public record Item(Long produtoId, int quantidade, BigDecimal preco) {
    }
}
