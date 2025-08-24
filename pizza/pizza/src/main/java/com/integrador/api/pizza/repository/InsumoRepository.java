package com.integrador.api.pizza.repository;

import com.integrador.api.pizza.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsumoRepository extends JpaRepository<Insumo, Long> {
    // Optional<Insumo> findByNomeContainingIgnoreCase(String nome);
}