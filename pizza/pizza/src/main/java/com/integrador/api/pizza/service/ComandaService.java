package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.ComandaCadastroDTO;
import com.integrador.api.pizza.dto.ComandaFechamentoDTO; // 🚨 NOVO IMPORT
import com.integrador.api.pizza.dto.MovimentoEstoqueCadastroDTO;
import com.integrador.api.pizza.dto.TransacaoFinanceiraCadastroDTO;
import com.integrador.api.pizza.model.*;
import com.integrador.api.pizza.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ComandaService {

    // Repositories injetados
    @Autowired private ComandaRepository comandaRepository;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private ItemComandaRepository itemComandaRepository;
    @Autowired private PedidoRepository pedidoRepository;

    // Services injetados
    @Autowired private MovimentoEstoqueService movimentoEstoqueService;
    @Autowired private TransacaoFinanceiraService transacaoFinanceiraService;

    // =========================================================================================
    // 1. ABRIR COMANDA / FAZER PEDIDO (POST /api/comandas)
    // =========================================================================================
    @Transactional
    public Comanda abrirComanda(ComandaCadastroDTO dados) {

        // 1. Lógica de geração/validação do número da comanda
        Integer proximoNumero;
        if (dados.getNumero() != null && dados.getNumero() > 0) {
            if (comandaRepository.findByNumero(dados.getNumero())
                    .filter(c -> "ABERTA".equals(c.getStatus()))
                    .isPresent()) {
                throw new RuntimeException("Já existe uma comanda aberta com o número: " + dados.getNumero());
            }
            proximoNumero = dados.getNumero();
        } else {
            Integer maxNumero = comandaRepository.findMaxNumeroComanda().orElse(0);
            proximoNumero = maxNumero + 1;
        }

        // 2. Busca o Usuário
        Usuario usuario = usuarioRepository.findById(dados.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + dados.getUsuarioId()));

        // 3. Inicializa e SALVA A COMANDA para obter o ID
        Comanda comanda = new Comanda();
        comanda.setNumero(proximoNumero);
        comanda.setDataHoraAbertura(LocalDateTime.now());
        comanda.setStatus("ABERTA");
        comanda.setUsuario(usuario);

        // CORREÇÃO CRÍTICA (Resolve o erro "total_comanda" NOT NULL):
        comanda.setTotal(0.0);

        // PASSO CRÍTICO: SALVA A COMANDA para gerar o ID antes de criar o Pedido
        comanda = comandaRepository.save(comanda);

        // =====================================================================================
        // CRIAÇÃO E VINCULAÇÃO DO PEDIDO (Garante comanda_id não seja nulo)
        // =====================================================================================

        // 4. Busca o Cliente (necessário para o Pedido)
        Cliente cliente = clienteRepository.findById(dados.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado com ID: " + dados.getClienteId()));

        // 5. Cria o Pedido Inicial
        Pedido pedidoInicial = new Pedido();
        pedidoInicial.setDataHora(LocalDateTime.now());
        pedidoInicial.setTipo("PRESENCIAL");
        pedidoInicial.setStatus("ABERTO");
        pedidoInicial.setUsuario(usuario);
        pedidoInicial.setCliente(cliente);

        // VINCULAÇÃO ESSENCIAL: Vincula a Comanda (que agora tem ID) ao Pedido
        pedidoInicial.setComanda(comanda);

        // Salva o Pedido
        pedidoRepository.save(pedidoInicial);
        // =====================================================================================


        // 6. Processa Itens (Continua usando ItemComanda)
        List<ItemComanda> itensComanda = new ArrayList<>();
        double totalComanda = 0.0;

        for (var itemDto : dados.getItens()) {
            Produto produto = produtoRepository.findById(itemDto.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto (ID: " + itemDto.getProdutoId() + ") não encontrado."));

            double precoUnitario = itemDto.getPrecoUnitario();
            double subtotal = precoUnitario * itemDto.getQuantidade();

            ItemComanda itemComanda = new ItemComanda();
            itemComanda.setComanda(comanda);
            itemComanda.setProduto(produto);
            itemComanda.setQuantidade(itemDto.getQuantidade());
            itemComanda.setPrecoUnitario(precoUnitario);
            itemComanda.setSubtotal(subtotal);

            itensComanda.add(itemComanda);
            totalComanda += subtotal;
        }

        // 7. Atualiza Comanda com Itens e Total
        comanda.setTotal(totalComanda); // Sobrescreve o 0.0 inicial com o valor real
        comanda.setItens(itensComanda);

        return comandaRepository.save(comanda);
    }

    // =========================================================================================
    // 2. BUSCAR TODOS (GET /api/comandas)
    // =========================================================================================
    public List<Comanda> listarTodas() {
        return comandaRepository.findAll();
    }

    // =========================================================================================
    // 3. BUSCAR POR ID (GET /api/comandas/{id})
    // =========================================================================================
    public Optional<Comanda> buscarPorId(Long id) {
        return comandaRepository.findById(id);
    }

    // =========================================================================================
    // 4. ATUALIZAR COMANDA (PUT /api/comandas/{id})
    // =========================================================================================
    @Transactional
    public Comanda atualizarComanda(Long id, ComandaCadastroDTO dados) {
        return comandaRepository.findById(id).map(comandaExistente -> {
            comandaExistente.setNumero(dados.getNumero());

            Usuario usuario = usuarioRepository.findById(dados.getUsuarioId())
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado com ID: " + dados.getUsuarioId()));
            comandaExistente.setUsuario(usuario);

            return comandaRepository.save(comandaExistente);
        }).orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + id));
    }

    // =========================================================================================
    // 5. FECHAR COMANDA COM PAGAMENTO (PATCH /api/comandas/{id}/fechar)
    // =========================================================================================
    @Transactional
    public Comanda fecharComanda(Long id, ComandaFechamentoDTO dados) { // 🚨 MODIFICADO
        return comandaRepository.findById(id).map(comanda -> {
            if ("FECHADA".equals(comanda.getStatus())) {
                throw new RuntimeException("Comanda já está fechada.");
            }

            // 1. Recalcula o total final
            recalcularTotal(comanda);

            // 2. Lógica de SAÍDA de estoque
            List<ItemComanda> itens = itemComandaRepository.findByComandaId(comanda.getId());
            for (ItemComanda item : itens) {

                // Criação do MovimentoEstoque DTO
                MovimentoEstoqueCadastroDTO movimentoDTO = new MovimentoEstoqueCadastroDTO();
                movimentoDTO.setProdutoId(item.getProduto().getId());
                movimentoDTO.setQuantidade(item.getQuantidade().doubleValue());
                movimentoDTO.setTipo("SAIDA");

                movimentoEstoqueService.cadastrarMovimento(movimentoDTO);
            }

            // 3. Cria a transação financeira
            TransacaoFinanceiraCadastroDTO transacaoDTO = new TransacaoFinanceiraCadastroDTO();

            // 🚨 AJUSTE CRÍTICO: Usa o tipo de pagamento recebido do DTO
            transacaoDTO.setTipo(dados.getTipoPagamento());

            transacaoDTO.setValor(comanda.getTotal());
            // Atualiza a descrição para incluir o tipo de pagamento para melhor auditoria
            transacaoDTO.setDescricao("Pagamento da comanda " + comanda.getNumero() + " (" + dados.getTipoPagamento() + ")");
            transacaoDTO.setComandaId(comanda.getId());

            transacaoFinanceiraService.cadastrarTransacao(transacaoDTO);

            // 4. Atualiza o status da comanda
            comanda.setDataHoraFechamento(LocalDateTime.now());
            comanda.setStatus("FECHADA");

            return comandaRepository.save(comanda);
        }).orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + id));
    }

    // =========================================================================================
    // 6. BUSCAR ABERTAS (GET /api/comandas/abertas)
    // =========================================================================================
    public List<Comanda> buscarComandasAbertas() {
        return comandaRepository.findByStatus("ABERTA");
    }

    // =========================================================================================
    // 7. DELETAR COMANDA (DELETE /api/comandas/{id})
    // =========================================================================================
    @Transactional
    public void deletarComanda(Long id) {
        if (!comandaRepository.existsById(id)) {
            throw new RuntimeException("Comanda não encontrada com ID: " + id);
        }
        comandaRepository.deleteById(id);
    }

    // =========================================================================================
    // MÉTODOS AUXILIARES
    // =========================================================================================
    private void recalcularTotal(Comanda comanda) {
        List<ItemComanda> itens = comanda.getItens();
        if (itens == null) {
            itens = itemComandaRepository.findByComandaId(comanda.getId());
        }

        double total = itens.stream()
                .mapToDouble(item -> item.getPrecoUnitario() * item.getQuantidade())
                .sum();
        comanda.setTotal(total);
    }
}