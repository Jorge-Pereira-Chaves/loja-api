package br.com.loja.repository;

import br.com.loja.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    @EntityGraph(attributePaths = {"cliente", "itens"})
    List<Pedido> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"cliente", "itens"})
    List<Pedido> findByClienteEmailOrderByIdDesc(String email);
}
