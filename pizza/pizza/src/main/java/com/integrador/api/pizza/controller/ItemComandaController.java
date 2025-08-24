package com.integrador.api.pizza.controller;

import com.integrador.api.pizza.dto.ItemComandaCadastroDTO;
import com.integrador.api.pizza.model.ItemComanda;
import com.integrador.api.pizza.service.ItemComandaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/itens-comanda") // ou /comandas/{comandaId}/itens
public class ItemComandaController {

    @Autowired
    private ItemComandaService service;

    // POST /itens-comanda ou POST /comandas/{comandaId}/itens
    @PostMapping("/comanda/{comandaId}")
    public ResponseEntity<ItemComanda> cadastrar(@PathVariable Long comandaId, @RequestBody @Valid ItemComandaCadastroDTO dados) {
        ItemComanda itemSalvo = service.cadastrarItemComanda(comandaId, dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(itemSalvo);
    }

    // GET /itens-comanda para listar todos os itens de todas as comandas (se necessário)
    @GetMapping
    public ResponseEntity<List<ItemComanda>> listarTodos() {
        List<ItemComanda> itens = service.listarTodos();
        return ResponseEntity.ok(itens);
    }

    // GET /itens-comanda/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ItemComanda> buscarPorId(@PathVariable Long id) {
        Optional<ItemComanda> item = service.buscarPorId(id);
        return item.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET /comandas/{comandaId}/itens para listar itens de uma comanda específica
    @GetMapping("/comanda/{comandaId}")
    public ResponseEntity<List<ItemComanda>> listarItensPorComanda(@PathVariable Long comandaId) {
        try {
            List<ItemComanda> itens = service.listarItensPorComanda(comandaId);
            return ResponseEntity.ok(itens);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // Comanda não encontrada
        }
    }

    // PUT /itens-comanda/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ItemComanda> atualizar(@PathVariable Long id, @RequestBody @Valid ItemComandaCadastroDTO dados) {
        try {
            ItemComanda itemAtualizado = service.atualizarItemComanda(id, dados);
            return ResponseEntity.ok(itemAtualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /itens-comanda/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            service.deletarItemComanda(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}