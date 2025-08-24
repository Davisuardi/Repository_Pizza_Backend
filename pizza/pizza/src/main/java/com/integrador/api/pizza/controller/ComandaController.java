package com.integrador.api.pizza.controller;

import com.integrador.api.pizza.dto.ComandaCadastroDTO;
import com.integrador.api.pizza.model.Comanda;
import com.integrador.api.pizza.service.ComandaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/comandas")
public class ComandaController {

    @Autowired
    private ComandaService service;

    @PostMapping
    public ResponseEntity<Comanda> cadastrar(@RequestBody @Valid ComandaCadastroDTO dados) {
        Comanda comandaSalva = service.cadastrarComanda(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(comandaSalva);
    }

    @GetMapping
    public ResponseEntity<List<Comanda>> listarTodas() {
        List<Comanda> comandas = service.listarTodas();
        return ResponseEntity.ok(comandas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Comanda> buscarPorId(@PathVariable Long id) {
        Optional<Comanda> comanda = service.buscarPorId(id);
        return comanda.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Comanda> atualizar(@PathVariable Long id, @RequestBody @Valid ComandaCadastroDTO dados) {
        try {
            Comanda comandaAtualizada = service.atualizarComanda(id, dados);
            return ResponseEntity.ok(comandaAtualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/fechar")
    public ResponseEntity<Comanda> fecharComanda(@PathVariable Long id) {
        try {
            Comanda comandaFechada = service.fecharComanda(id);
            return ResponseEntity.ok(comandaFechada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletarComanda(id);
        return ResponseEntity.noContent().build();
    }
}