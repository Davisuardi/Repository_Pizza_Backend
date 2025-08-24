package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.ProdutoCadastroDTO;
import com.integrador.api.pizza.model.Produto;
import com.integrador.api.pizza.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository repository;

    @Transactional
    public Produto cadastrarProduto(ProdutoCadastroDTO dados) {
        Produto produto = new Produto(
                dados.getNome(),
                dados.getDescricao(),
                dados.getPreco()
        );
        return repository.save(produto);
    }

    public List<Produto> listarTodos() {
        return repository.findAll();
    }

    public Optional<Produto> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Produto atualizarProduto(Long id, ProdutoCadastroDTO dados) {
        return repository.findById(id).map(produtoExistente -> {
            produtoExistente.setNome(dados.getNome());
            produtoExistente.setDescricao(dados.getDescricao());
            produtoExistente.setPreco(dados.getPreco());
            return repository.save(produtoExistente);
        }).orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + id));
    }

    public void deletarProduto(Long id) {
        repository.deleteById(id);
    }
}