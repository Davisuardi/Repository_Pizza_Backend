package com.integrador.api.pizza.service;

import com.integrador.api.pizza.dto.ItemComandaCadastroDTO;
import com.integrador.api.pizza.model.Comanda;
import com.integrador.api.pizza.model.ItemComanda;
import com.integrador.api.pizza.model.Produto;
import com.integrador.api.pizza.repository.ComandaRepository;
import com.integrador.api.pizza.repository.ItemComandaRepository;
import com.integrador.api.pizza.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ItemComandaService {

    @Autowired
    private ItemComandaRepository itemComandaRepository;

    @Autowired
    private ComandaRepository comandaRepository; // Para buscar a comanda

    @Autowired
    private ProdutoRepository produtoRepository; // Para buscar o produto

    @Transactional
    public ItemComanda cadastrarItemComanda(Long comandaId, ItemComandaCadastroDTO dados) {
        Comanda comanda = comandaRepository.findById(comandaId)
                .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + comandaId));

        Produto produto = produtoRepository.findById(dados.getProdutoId())
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com ID: " + dados.getProdutoId()));

        ItemComanda itemComanda = new ItemComanda(
                dados.getQuantidade(),
                dados.getPrecoUnitario(),
                comanda,
                produto
        );
        // O subtotal já é calculado no construtor do ItemComanda ou aqui.
        // itemComanda.setSubtotal(dados.getQuantidade() * dados.getPrecoUnitario());

        // Adicionar o item à lista de itens da comanda e recalcular o total da comanda
        comanda.getItens().add(itemComanda);
        comanda.setTotal(comanda.getItens().stream()
                .mapToDouble(ItemComanda::getSubtotal)
                .sum());
        comandaRepository.save(comanda); // Salva a comanda e o item em cascata

        return itemComandaRepository.save(itemComanda); // Ou simplesmente retorna o item criado
    }

    public List<ItemComanda> listarTodos() {
        return itemComandaRepository.findAll();
    }

    public Optional<ItemComanda> buscarPorId(Long id) {
        return itemComandaRepository.findById(id);
    }

    // Método para listar itens de uma comanda específica
    public List<ItemComanda> listarItensPorComanda(Long comandaId) {
        Comanda comanda = comandaRepository.findById(comandaId)
                .orElseThrow(() -> new RuntimeException("Comanda não encontrada com ID: " + comandaId));
        return comanda.getItens(); // Retorna a lista de itens carregada pela comanda
    }


    @Transactional
    public ItemComanda atualizarItemComanda(Long id, ItemComandaCadastroDTO dados) {
        return itemComandaRepository.findById(id).map(itemExistente -> {
            // Recalcular subtotal se quantidade ou preço unitário mudar
            if (!itemExistente.getQuantidade().equals(dados.getQuantidade()) ||
                    !itemExistente.getPrecoUnitario().equals(dados.getPrecoUnitario())) {
                itemExistente.setQuantidade(dados.getQuantidade());
                itemExistente.setPrecoUnitario(dados.getPrecoUnitario());
                itemExistente.setSubtotal(dados.getQuantidade() * dados.getPrecoUnitario());

                // Recalcular o total da comanda após a atualização do item
                Comanda comanda = itemExistente.getComanda();
                comanda.setTotal(comanda.getItens().stream()
                        .mapToDouble(ItemComanda::getSubtotal)
                        .sum());
                comandaRepository.save(comanda);
            }
            // Se o produto mudar, você pode buscar e setar o novo produto, mas isso geralmente não é comum para itens de comanda existentes.
            // if (!itemExistente.getProduto().getId().equals(dados.getProdutoId())) {
            //     Produto novoProduto = produtoRepository.findById(dados.getProdutoId())
            //             .orElseThrow(() -> new RuntimeException("Novo Produto não encontrado com ID: " + dados.getProdutoId()));
            //     itemExistente.setProduto(novoProduto);
            // }

            return itemComandaRepository.save(itemExistente);
        }).orElseThrow(() -> new RuntimeException("Item de Comanda não encontrado com ID: " + id));
    }

    @Transactional
    public void deletarItemComanda(Long id) {
        // Antes de deletar o item, recalcule o total da comanda
        ItemComanda itemToDelete = itemComandaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item de Comanda não encontrado com ID: " + id));

        Comanda comanda = itemToDelete.getComanda();
        comanda.getItens().remove(itemToDelete); // Remove o item da coleção da comanda

        comanda.setTotal(comanda.getItens().stream()
                .mapToDouble(ItemComanda::getSubtotal)
                .sum());
        comandaRepository.save(comanda); // Salva a comanda com o total atualizado

        itemComandaRepository.deleteById(id);
    }
}