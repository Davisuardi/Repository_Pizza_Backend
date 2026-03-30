package com.integrador.api.pizza.controller;

import com.integrador.api.pizza.dto.ComandaCadastroDTO;
import com.integrador.api.pizza.dto.ComandaFechamentoDTO; // 🚨 NOVO IMPORT: DTO para o tipo de pagamento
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
@RequestMapping("/api/comandas") // Rota base sugerida
public class ComandaController {

    @Autowired
    private ComandaService service;

    // POST /api/comandas
    // 1. ABRIR COMANDA / FAZER PEDIDO
    @PostMapping
    public ResponseEntity<Comanda> abrirComanda(@RequestBody @Valid ComandaCadastroDTO dados) {
        Comanda comandaAberta = service.abrirComanda(dados);
        return ResponseEntity.status(HttpStatus.CREATED).body(comandaAberta);
    }

    // GET /api/comandas/abertas
    // 2. LISTAR COMANDAS ABERTAS
    @GetMapping("/abertas")
    public ResponseEntity<List<Comanda>> listarComandasAbertas() {
        List<Comanda> comandasAbertas = service.buscarComandasAbertas();
        return ResponseEntity.ok(comandasAbertas);
    }

    // GET /api/comandas
    // 3. LISTAR TODAS
    @GetMapping
    public ResponseEntity<List<Comanda>> listarTodas() {
        List<Comanda> comandas = service.listarTodas();
        return ResponseEntity.ok(comandas);
    }

    // GET /api/comandas/{id}
    // 4. BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<Comanda> buscarPorId(@PathVariable Long id) {
        Optional<Comanda> comanda = service.buscarPorId(id);
        return comanda.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PUT /api/comandas/{id}
    // 5. ATUALIZAR
    @PutMapping("/{id}")
    public ResponseEntity<Comanda> atualizar(@PathVariable Long id, @RequestBody @Valid ComandaCadastroDTO dados) {
        try {
            Comanda comandaAtualizada = service.atualizarComanda(id, dados);
            return ResponseEntity.ok(comandaAtualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // PATCH /api/comandas/{id}/fechar
    // 6. FECHAR COMANDA COM PAGAMENTO
    @PatchMapping("/{id}/fechar")
    public ResponseEntity<Comanda> fecharComanda(
            @PathVariable Long id,
            @RequestBody @Valid ComandaFechamentoDTO dadosPagamento) { // 🚨 MODIFICADO: Recebe o DTO
        try {
            // 🚨 MODIFICADO: Passa o DTO para o Service
            Comanda comandaFechada = service.fecharComanda(id, dadosPagamento);
            return ResponseEntity.ok(comandaFechada);
        } catch (RuntimeException e) {
            // Geralmente, erros de validação do Service devem retornar 400 (Bad Request)
            return ResponseEntity.badRequest().body(null);
        }
    }

    // DELETE /api/comandas/{id}
    // 7. DELETAR
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            service.deletarComanda(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}