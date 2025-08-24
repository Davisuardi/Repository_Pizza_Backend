package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.InsumoCadastroDTO;
import com.integrador.api.pizza.model.Insumo;
import com.integrador.api.pizza.repository.InsumoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class InsumoService {

    @Autowired
    private InsumoRepository repository;

    @Transactional
    public Insumo cadastrarInsumo(InsumoCadastroDTO dados) {
        Insumo insumo = new Insumo( // Usar o novo construtor
                dados.getNome(),
                dados.getQuantidade(),
                dados.getUnidade()
        );
        return repository.save(insumo);
    }

    public List<Insumo> listarTodos() {
        return repository.findAll();
    }

    public Optional<Insumo> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Insumo atualizarInsumo(Long id, InsumoCadastroDTO dados) {
        return repository.findById(id).map(insumoExistente -> {
            insumoExistente.setNome(dados.getNome());
            insumoExistente.setQuantidade(dados.getQuantidade());
            insumoExistente.setUnidade(dados.getUnidade());
            return repository.save(insumoExistente);
        }).orElseThrow(() -> new RuntimeException("Insumo não encontrado com ID: " + id));
    }

    public void deletarInsumo(Long id) {
        repository.deleteById(id);
    }
}