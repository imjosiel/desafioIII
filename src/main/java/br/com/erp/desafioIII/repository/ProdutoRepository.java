package br.com.erp.desafioIII.repository;

import br.com.erp.desafioIII.domain.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ProdutoRepository extends JpaRepository<Produto, UUID>, QuerydslPredicateExecutor<Produto> {
    Optional<Produto> findByNome(String nome);
}
