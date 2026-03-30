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
        Insumo insumo = null;

        // 1. Encontra Produto ou Insumo
        if (dados.getProdutoId() != null) {
            produto = produtoRepository.findById(dados.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado."));
        }
        // ... (Logica para Insumo se aplicável) ...

        // 2. LÓGICA DE ESTOQUE (VALIDAÇÃO E ATUALIZAÇÃO)
        if (produto != null) {
            // 🚨 Trata o 'null' como 0.0 para qualquer cálculo
            Double estoqueAtual = produto.getQuantidade() != null ? produto.getQuantidade() : 0.0;
            Double novaQuantidade = estoqueAtual;

            if ("SAIDA".equals(dados.getTipo())) {
                // Lógica de Saída (Consumo/Venda)
                novaQuantidade = estoqueAtual - dados.getQuantidade();

                // Validação de Estoque Insuficiente SÓ para SAÍDA
                if (novaQuantidade < 0) {
                    throw new RuntimeException("Quantidade insuficiente no estoque para o produto: " + produto.getNome() +
                            ". Saldo Atual: " + estoqueAtual.intValue() + ", Pedido: " + dados.getQuantidade().intValue());
                }

            } else if ("ENTRADA".equals(dados.getTipo())) {
                // 🚨 Lógica de Entrada (Reposição/Compra)
                novaQuantidade = estoqueAtual + dados.getQuantidade();

            } else {
                // Opcional: Lançar erro se o tipo for inválido
                throw new RuntimeException("Tipo de movimento de estoque inválido: " + dados.getTipo());
            }

            // Atualiza o saldo na entidade Produto (mestre)
            produto.setQuantidade(novaQuantidade);
            produtoRepository.save(produto);
        }

        // 3. Cria e Salva o registro do movimento
        MovimentoEstoque movimento = new MovimentoEstoque(
                LocalDateTime.now(),
                dados.getTipo(),
                dados.getQuantidade(),
                produto,
                insumo
        );
        return movimentoEstoqueRepository.save(movimento);
    }

    // 🚨 Este método não é mais necessário, pois o saldo está diretamente no Produto.
    // public Double calcularSaldoAtual(Long produtoId) { ... }

    // ... (Seus outros métodos, listarTodos, buscarPorId, atualizarMovimento, deletarMovimento)

    public List<MovimentoEstoque> listarTodos() {
        return movimentoEstoqueRepository.findAll();
    }

    public Optional<MovimentoEstoque> buscarPorId(Long id) {
        return movimentoEstoqueRepository.findById(id);
    }

    @Transactional
    public MovimentoEstoque atualizarMovimento(Long id, MovimentoEstoqueCadastroDTO dados) {
        // ... (Seu código original de atualização) ...
        return movimentoEstoqueRepository.findById(id).map(movimentoExistente -> {
            movimentoExistente.setTipo(dados.getTipo());
            movimentoExistente.setQuantidade(dados.getQuantidade());
            return movimentoEstoqueRepository.save(movimentoExistente);
        }).orElseThrow(() -> new RuntimeException("Movimento de Estoque não encontrado com ID: " + id));
    }

    public void deletarMovimento(Long id) {
        movimentoEstoqueRepository.deleteById(id);
    }
}