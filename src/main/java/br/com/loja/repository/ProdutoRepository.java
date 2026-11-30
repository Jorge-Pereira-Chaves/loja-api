package br.com.loja.repository;

import br.com.loja.model.Produto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByCategoriaIdOrderById(Long categoriaId);

    @EntityGraph(attributePaths = "categoria")
    List<Produto> findByNomeContainingIgnoreCaseAndCorContainingIgnoreCaseOrderById(String nome, String cor);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> buscarParaEscrita(@Param("id") Long id);
}
