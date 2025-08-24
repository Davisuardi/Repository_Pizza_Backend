package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.UsuarioCadastroDTO;
import com.integrador.api.pizza.model.Usuario;
import com.integrador.api.pizza.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Adicione este import
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(); // Instancia o encoder

    @Transactional
    public Usuario cadastrarUsuario(UsuarioCadastroDTO dados) {
        // Criptografar a senha antes de salvar
        String senhaCriptografada = passwordEncoder.encode(dados.getSenha());
        Usuario usuario = new Usuario(
                dados.getNome(),
                dados.getEmail(),
                senhaCriptografada, // Senha criptografada
                dados.getPerfil()
        );
        
        var existente = repository.findByEmail(dados.getEmail());
        if (existente.isPresent()) {
            throw new RuntimeException("Usuário já cadastrado com o email: " + dados.getEmail() + ". Por favor, utilize outro email.");
        }
        
        return repository.save(usuario);
    }

    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Usuario atualizarUsuario(Long id, UsuarioCadastroDTO dados) {
        return repository.findById(id).map(usuarioExistente -> {
            usuarioExistente.setNome(dados.getNome());
            usuarioExistente.setEmail(dados.getEmail());
            // Atualizar senha apenas se uma nova for fornecida
            if (dados.getSenha() != null && !dados.getSenha().isEmpty()) {
                usuarioExistente.setSenha(passwordEncoder.encode(dados.getSenha()));
            }
            usuarioExistente.setPerfil(dados.getPerfil());
            return repository.save(usuarioExistente);
        }).orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + id));
    }

    public void deletarUsuario(Long id) {
        repository.deleteById(id);
    }
}