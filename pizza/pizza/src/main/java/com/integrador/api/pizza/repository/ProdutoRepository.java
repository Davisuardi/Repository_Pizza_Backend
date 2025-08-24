package com.integrador.api.pizza.repository;

import com.integrador.api.pizza.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    // Optional<Produto> findByNomeContainingIgnoreCase(String nome);
}