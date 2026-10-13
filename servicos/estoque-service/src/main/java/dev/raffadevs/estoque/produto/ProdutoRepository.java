package dev.raffadevs.estoque.produto;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /**
     * Decrementa o estoque de forma atômica: a condição
     * "quantidade_disponivel >= :quantidade" é verificada pelo próprio banco
     * na mesma instrução UPDATE, então duas reservas concorrentes para o
     * último item nunca decrementam as duas — a segunda simplesmente afeta
     * zero linhas (sem precisar de um SELECT ... FOR UPDATE separado).
     *
     * @return 1 se a reserva teve sucesso, 0 se não havia estoque suficiente
     */
    @Modifying
    @Query("""
            UPDATE Produto p SET p.quantidadeDisponivel = p.quantidadeDisponivel - :quantidade
            WHERE p.id = :produtoId AND p.quantidadeDisponivel >= :quantidade
            """)
    int reservar(@Param("produtoId") Long produtoId, @Param("quantidade") int quantidade);

    @Modifying
    @Query("UPDATE Produto p SET p.quantidadeDisponivel = p.quantidadeDisponivel + :quantidade WHERE p.id = :produtoId")
    void liberar(@Param("produtoId") Long produtoId, @Param("quantidade") int quantidade);
}
