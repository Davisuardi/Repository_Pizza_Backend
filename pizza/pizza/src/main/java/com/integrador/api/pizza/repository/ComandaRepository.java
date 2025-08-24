package com.integrador.api.pizza.repository;

import com.integrador.api.pizza.model.Comanda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComandaRepository extends JpaRepository<Comanda, Long> {
    Optional<Comanda> findByNumero(Integer numero);
    List<Comanda> findByStatus(String status);
}