package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.PedidoCadastroDTO;
import com.integrador.api.pizza.model.Cliente;
import com.integrador.api.pizza.model.Comanda;
import com.integrador.api.pizza.model.Pedido;
import com.integrador.api.pizza.model.Usuario;
import com.integrador.api.pizza.repository.ClienteRepository;
import com.integrador.api.pizza.repository.ComandaRepository;
import com.integrador.api.pizza.repository.PedidoRepository;
import com.integrador.api.pizza.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ComandaRepository comandaRepository; // Para associar a comanda, se houver

    @Transactional
    public Pedido cadastrarPedido(PedidoCadastroDTO dados) {
        Cliente cliente = clienteRepository.findById(dados.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com ID: " + dados.getClienteId()));

        Usuario usuario = usuarioRepository.findById(dados.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + dados.getUsuarioId()));

        Comanda comanda = null;
        if (dados.getComandaId() != null) {
            comanda = comandaRepository.findById(dados.getComandaId())
                    .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + dados.getComandaId()));
        }

        Pedido pedido = new Pedido(
                LocalDateTime.now(), // Data e hora de abertura do pedido
                dados.getTipo(),
                "PENDENTE", // Status inicial do pedido
                cliente,
                usuario,
                comanda
        );

        return pedidoRepository.save(pedido);
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    @Transactional
    public Pedido atualizarPedido(Long id, PedidoCadastroDTO dados) {
        return pedidoRepository.findById(id).map(pedidoExistente -> {
            pedidoExistente.setTipo(dados.getTipo());
            // Atualizar status (se o DTO tiver campo para isso ou se for uma lógica separada)
            // pedidoExistente.setStatus(dados.getStatus());

            if (dados.getClienteId() != null) {
                Cliente cliente = clienteRepository.findById(dados.getClienteId())
                        .orElseThrow(() -> new RuntimeException("Cliente não encontrado com ID: " + dados.getClienteId()));
                pedidoExistente.setCliente(cliente);
            }
            if (dados.getUsuarioId() != null) {
                Usuario usuario = usuarioRepository.findById(dados.getUsuarioId())
                        .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + dados.getUsuarioId()));
                pedidoExistente.setUsuario(usuario);
            }
            // Lógica para associar/desassociar comanda
            if (dados.getComandaId() != null) {
                Comanda comanda = comandaRepository.findById(dados.getComandaId())
                        .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + dados.getComandaId()));
                pedidoExistente.setComanda(comanda);
            } else {
                pedidoExistente.setComanda(null); // Remove associação se o ID for nulo
            }

            return pedidoRepository.save(pedidoExistente);
        }).orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + id));
    }

    // Método para atualizar apenas o status do pedido
    @Transactional
    public Pedido atualizarStatusPedido(Long id, String novoStatus) {
        return pedidoRepository.findById(id).map(pedidoExistente -> {
            pedidoExistente.setStatus(novoStatus);
            return pedidoRepository.save(pedidoExistente);
        }).orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + id));
    }

    public void deletarPedido(Long id) {
        pedidoRepository.deleteById(id);
    }
}