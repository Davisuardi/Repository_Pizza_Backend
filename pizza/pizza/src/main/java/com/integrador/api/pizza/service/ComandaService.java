package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.ComandaCadastroDTO;
import com.integrador.api.pizza.model.Comanda;
import com.integrador.api.pizza.model.Usuario;
import com.integrador.api.pizza.repository.ComandaRepository;
import com.integrador.api.pizza.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ComandaService {

    @Autowired
    private ComandaRepository comandaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional
    public Comanda cadastrarComanda(ComandaCadastroDTO dados) {
        Usuario usuario = usuarioRepository.findById(dados.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + dados.getUsuarioId()));

        Comanda comanda = new Comanda();
        comanda.setNumero(dados.getNumero());
        comanda.setDataHoraAbertura(LocalDateTime.now());
        comanda.setStatus("ABERTA"); // Definido no serviço
        comanda.setTotal(0.0);       // Definido no serviço
        comanda.setUsuario(usuario);

        return comandaRepository.save(comanda);
    }

    public List<Comanda> listarTodas() {
        return comandaRepository.findAll();
    }

    public Optional<Comanda> buscarPorId(Long id) {
        return comandaRepository.findById(id);
    }

    @Transactional
    public Comanda atualizarComanda(Long id, ComandaCadastroDTO dados) {
        return comandaRepository.findById(id).map(comandaExistente -> {
            comandaExistente.setNumero(dados.getNumero()); // OK, campo existe no DTO

            // === AS LINHAS PROBLEMATICAS ESTAVAM AQUI E FORAM REMOVIDAS/COMENTADAS ===
            // O DTO ComandaCadastroDTO NÃO possui status e total.
            // Para atualizar status/total, precisaria de um DTO de atualização ou um endpoint específico.
            // if ("FECHADA".equalsIgnoreCase(dados.getStatus()) ... (erro de compilação)
            // comandaExistente.setTotal(dados.getTotal()); (erro de compilação)
            // ========================================================================

            if (dados.getUsuarioId() != null) {
                Usuario usuario = usuarioRepository.findById(dados.getUsuarioId())
                        .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + dados.getUsuarioId()));
                comandaExistente.setUsuario(usuario);
            }
            return comandaRepository.save(comandaExistente);
        }).orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + id));
    }

    @Transactional
    public Comanda fecharComanda(Long comandaId) {
        return comandaRepository.findById(comandaId).map(comanda -> {
            if (!"FECHADA".equalsIgnoreCase(comanda.getStatus())) {
                comanda.setStatus("FECHADA");
                comanda.setDataHoraFechamento(LocalDateTime.now());
                if (comanda.getItens() != null && !comanda.getItens().isEmpty()) {
                    double totalCalculado = comanda.getItens().stream()
                            .mapToDouble(item -> item.getPrecoUnitario() * item.getQuantidade())
                            .sum();
                    comanda.setTotal(totalCalculado);
                } else {
                    comanda.setTotal(0.0);
                }
                return comandaRepository.save(comanda);
            }
            return comanda; // Retorna a comanda existente se já estiver fechada
        }).orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + comandaId));
    }

    public void deletarComanda(Long id) {
        comandaRepository.deleteById(id);
    }
}