package com.integrador.api.pizza.repository;

import com.integrador.api.pizza.model.MovimentoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimentoEstoqueRepository extends JpaRepository<MovimentoEstoque, Long> {
    List<MovimentoEstoque> findByTipo(String tipo);
    List<MovimentoEstoque> findByDataHoraBetween(LocalDateTime start, LocalDateTime end);
    List<MovimentoEstoque> findByProdutoId(Long produtoId);
    List<MovimentoEstoque> findByInsumoId(Long insumoId);
}