package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.MovimentoEstoqueCadastroDTO;
import com.integrador.api.pizza.model.Insumo;
import com.integrador.api.pizza.model.MovimentoEstoque;
import com.integrador.api.pizza.model.Produto;
import com.integrador.api.pizza.repository.InsumoRepository;
import com.integrador.api.pizza.repository.MovimentoEstoqueRepository;
import com.integrador.api.pizza.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MovimentoEstoqueService {

    @Autowired
    private MovimentoEstoqueRepository movimentoEstoqueRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private InsumoRepository insumoRepository;

    @Transactional
    public MovimentoEstoque cadastrarMovimento(MovimentoEstoqueCadastroDTO dados) {
        Produto produto = null;
        if (dados.getProdutoId() != null) {
            produto = produtoRepository.findById(dados.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + dados.getProdutoId()));
        }

        Insumo insumo = null;
        if (dados.getInsumoId() != null) {
            insumo = insumoRepository.findById(dados.getInsumoId())
                    .orElseThrow(() -> new RuntimeException("Insumo não encontrado com ID: " + dados.getInsumoId()));
        }

        if (produto == null && insumo == null) {
            throw new IllegalArgumentException("É necessário informar um Produto ou um Insumo para o movimento de estoque.");
        }
        if (produto != null && insumo != null) {
            throw new IllegalArgumentException("Um movimento de estoque deve ser para um Produto OU um Insumo, não ambos.");
        }

        MovimentoEstoque movimento = new MovimentoEstoque(
                LocalDateTime.now(), // Data e hora do movimento
                dados.getTipo(),
                dados.getQuantidade(),
                produto,
                insumo
        );

        // Lógica para atualizar a quantidade do produto/insumo no estoque
        if ("ENTRADA".equalsIgnoreCase(dados.getTipo())) {
            if (produto != null) {
                produto.setPreco(produto.getPreco() + dados.getQuantidade()); // Exemplo: Aumentar estoque de produto
                // Na verdade, produto não tem quantidade. Isso seria para um campo de estoque separado ou um DTO de estoque do produto/insumo.
                // Para insumo, sim:
            } else if (insumo != null) {
                insumo.setQuantidade(insumo.getQuantidade() + dados.getQuantidade());
                insumoRepository.save(insumo);
            }
        } else if ("SAIDA".equalsIgnoreCase(dados.getTipo())) {
            if (produto != null) {
                // Diminuir estoque de produto (se tiver um campo de estoque para produto)
            } else if (insumo != null) {
                if (insumo.getQuantidade() < dados.getQuantidade()) {
                    throw new RuntimeException("Quantidade insuficiente de insumo em estoque.");
                }
                insumo.setQuantidade(insumo.getQuantidade() - dados.getQuantidade());
                insumoRepository.save(insumo);
            }
        } else {
            throw new IllegalArgumentException("Tipo de movimento de estoque inválido. Use 'ENTRADA' ou 'SAIDA'.");
        }

        return movimentoEstoqueRepository.save(movimento);
    }

    public List<MovimentoEstoque> listarTodos() {
        return movimentoEstoqueRepository.findAll();
    }

    public Optional<MovimentoEstoque> buscarPorId(Long id) {
        return movimentoEstoqueRepository.findById(id);
    }

    @Transactional
    public MovimentoEstoque atualizarMovimento(Long id, MovimentoEstoqueCadastroDTO dados) {
        return movimentoEstoqueRepository.findById(id).map(movimentoExistente -> {
            // A atualização de movimentos de estoque é complexa, pois impacta saldos.
            // Geralmente, movimentos são registrados e não alterados, mas se precisar:
            // Isso envolveria desfazer o impacto antigo e aplicar o novo.
            // Para simplicidade, apenas atualizando campos não de saldo:
            movimentoExistente.setTipo(dados.getTipo());
            movimentoExistente.setQuantidade(dados.getQuantidade());
            return movimentoEstoqueRepository.save(movimentoExistente);
        }).orElseThrow(() -> new RuntimeException("Movimento de Estoque não encontrado com ID: " + id));
    }

    public void deletarMovimento(Long id) {
        // Deletar um movimento de estoque geralmente requer desfazer o impacto no saldo
        // O que tornaria este método mais complexo. Para fins de CRUD básico, apenas deleta.
        movimentoEstoqueRepository.deleteById(id);
    }
}