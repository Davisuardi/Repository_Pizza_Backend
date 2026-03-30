package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.ItemPedidoDTO;
import com.integrador.api.pizza.dto.MovimentoEstoqueCadastroDTO;
import com.integrador.api.pizza.dto.PedidoCadastroDTO;
import com.integrador.api.pizza.model.*;
import com.integrador.api.pizza.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {
// ... (Injeções de Repositórios) ...

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ItemPedidoRepository itemPedidoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private MovimentoEstoqueService movimentoEstoqueService;

    @Autowired
    private ComandaRepository comandaRepository;

    @Transactional
    public Pedido cadastrarPedido(PedidoCadastroDTO dados) {

        // 1. Busca Entidades (Cliente, Usuário, Comanda)
        Cliente cliente = clienteRepository.findById(dados.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com ID: " + dados.getClienteId()));

        Usuario usuario = usuarioRepository.findById(dados.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + dados.getUsuarioId()));

        Comanda comanda = null;
        if (dados.getComandaId() != null) {
            comanda = comandaRepository.findById(dados.getComandaId())
                    .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + dados.getComandaId()));
        }

        // 2. Criação e Salva do Pedido Principal
        Pedido pedido = new Pedido(
                LocalDateTime.now(),
                dados.getTipo(),
                "CONCLUIDO",
                cliente,
                usuario,
                comanda
        );
        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        // 3. Salva os Itens do Pedido e REGISTRA A SAÍDA DE ESTOQUE
        for (ItemPedidoDTO itemDto : dados.getItens()) {

            // 🚨 CORREÇÃO 1: Restaurando a busca do Produto
            Produto produto = produtoRepository.findById(itemDto.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + itemDto.getProdutoId()));

            ItemPedido itemPedido = new ItemPedido(
                    pedidoSalvo,
                    produto,
                    itemDto.getQuantidade(),
                    itemDto.getPrecoUnitario()
            );
            itemPedidoRepository.save(itemPedido);

            // 🚨 CORREÇÃO 2: Restaurando a lógica de Movimento de Estoque
            MovimentoEstoqueCadastroDTO movimentoDto = new MovimentoEstoqueCadastroDTO();
            movimentoDto.setTipo("SAIDA");
            movimentoDto.setQuantidade(itemDto.getQuantidade().doubleValue());
            movimentoDto.setProdutoId(itemDto.getProdutoId());

            movimentoEstoqueService.cadastrarMovimento(movimentoDto);
        } // 🚨 CORREÇÃO 3: Fechando corretamente o loop 'for'

        return pedidoSalvo;
    } // 🚨 CORREÇÃO 4: Fechando corretamente o método 'cadastrarPedido'


    // ... (Os outros métodos) ...

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }
    //... (Restante dos métodos)
// ...
// ... (Métodos atualizarPedido, atualizarStatusPedido e deletarPedido continuam aqui)
    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    @Transactional
    public Pedido atualizarPedido(Long id, PedidoCadastroDTO dados) {
        return pedidoRepository.findById(id).map(pedidoExistente -> {
            pedidoExistente.setTipo(dados.getTipo());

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
            if (dados.getComandaId() != null) {
                Comanda comanda = comandaRepository.findById(dados.getComandaId())
                        .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + dados.getComandaId()));
                pedidoExistente.setComanda(comanda);
            } else {
                pedidoExistente.setComanda(null);
            }

            return pedidoRepository.save(pedidoExistente);
        }).orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + id));
    }

    @Transactional
    public Pedido atualizarStatusPedido(Long id, String status) {
        return pedidoRepository.findById(id).map(pedidoExistente -> {
            pedidoExistente.setStatus(status);
            return pedidoRepository.save(pedidoExistente);
        }).orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + id));
    }

    public void deletarPedido(Long id) {
        pedidoRepository.deleteById(id);
    }
}