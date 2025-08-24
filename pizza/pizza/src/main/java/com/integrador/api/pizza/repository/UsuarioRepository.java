package com.integrador.api.pizza.repository;

import com.integrador.api.pizza.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // Importar Optional, se você precisar de métodos que retornem Optional

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Exemplo de método de busca personalizado, útil para autenticação
    Optional<Usuario> findByEmail(String email);
}