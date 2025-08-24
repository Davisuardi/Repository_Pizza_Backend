package com.integrador.api.pizza.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PedidoCadastroDTO {
    @NotNull(message = "O ID do cliente é obrigatório") private Long clienteId;
    @NotNull(message = "O ID do usuário é obrigatório") private Long usuarioId;
    @NotBlank(message = "O tipo do pedido é obrigatório") @Size(max = 50, message = "O tipo não pode ter mais de 50 caracteres") private String tipo;
    private Long comandaId;
}