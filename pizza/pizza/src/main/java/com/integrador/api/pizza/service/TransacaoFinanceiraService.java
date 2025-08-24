package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.TransacaoFinanceiraCadastroDTO;
import com.integrador.api.pizza.model.Comanda;
import com.integrador.api.pizza.model.Pedido;
import com.integrador.api.pizza.model.TransacaoFinanceira;
import com.integrador.api.pizza.repository.ComandaRepository;
import com.integrador.api.pizza.repository.PedidoRepository;
import com.integrador.api.pizza.repository.TransacaoFinanceiraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TransacaoFinanceiraService {

    @Autowired
    private TransacaoFinanceiraRepository transacaoRepository;

    @Autowired
    private ComandaRepository comandaRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Transactional
    public TransacaoFinanceira cadastrarTransacao(TransacaoFinanceiraCadastroDTO dados) {
        Comanda comanda = null;
        if (dados.getComandaId() != null) {
            comanda = comandaRepository.findById(dados.getComandaId())
                    .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + dados.getComandaId()));
        }

        Pedido pedido = null;
        if (dados.getPedidoId() != null) {
            pedido = pedidoRepository.findById(dados.getPedidoId())
                    .orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + dados.getPedidoId()));
        }

        TransacaoFinanceira transacao = new TransacaoFinanceira(
                LocalDateTime.now(), // Data e hora da transação
                dados.getTipo(),
                dados.getValor(),
                dados.getDescricao(),
                comanda,
                pedido
        );
        return transacaoRepository.save(transacao);
    }

    public List<TransacaoFinanceira> listarTodas() {
        return transacaoRepository.findAll();
    }

    public Optional<TransacaoFinanceira> buscarPorId(Long id) {
        return transacaoRepository.findById(id);
    }

    @Transactional
    public TransacaoFinanceira atualizarTransacao(Long id, TransacaoFinanceiraCadastroDTO dados) {
        return transacaoRepository.findById(id).map(transacaoExistente -> {
            transacaoExistente.setTipo(dados.getTipo());
            transacaoExistente.setValor(dados.getValor());
            transacaoExistente.setDescricao(dados.getDescricao());

            // Lógica para atualizar associações (Comanda/Pedido)
            if (dados.getComandaId() != null) {
                Comanda comanda = comandaRepository.findById(dados.getComandaId())
                        .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + dados.getComandaId()));
                transacaoExistente.setComanda(comanda);
            } else {
                transacaoExistente.setComanda(null);
            }
            if (dados.getPedidoId() != null) {
                Pedido pedido = pedidoRepository.findById(dados.getPedidoId())
                        .orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + dados.getPedidoId()));
                transacaoExistente.setPedido(pedido);
            } else {
                transacaoExistente.setPedido(null);
            }

            return transacaoRepository.save(transacaoExistente);
        }).orElseThrow(() -> new RuntimeException("Transação Financeira não encontrada com ID: " + id));
    }

    public void deletarTransacao(Long id) {
        transacaoRepository.deleteById(id);
    }
}