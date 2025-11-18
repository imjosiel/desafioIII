package br.com.erp.desafioIII.repository;

import br.com.erp.desafioIII.domain.ItemPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, UUID> {
    boolean existsByProduto_Id(UUID produtoId);
    Page<ItemPedido> findByPedido_Id(UUID pedidoId, Pageable pageable);
}