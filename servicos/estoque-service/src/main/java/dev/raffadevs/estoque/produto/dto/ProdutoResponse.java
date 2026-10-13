package dev.raffadevs.estoque.produto.dto;

import dev.raffadevs.estoque.produto.Produto;

import java.math.BigDecimal;

public record ProdutoResponse(Long id, String nome, BigDecimal preco, int quantidadeDisponivel) {

    public static ProdutoResponse from(Produto produto) {
        return new ProdutoResponse(produto.getId(), produto.getNome(), produto.getPreco(),
                produto.getQuantidadeDisponivel());
    }
}
