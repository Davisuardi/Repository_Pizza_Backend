package com.integrador.api.pizza.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ComandaCadastroDTO {
    @NotNull(message = "O número da comanda é obrigatório") @Min(value = 1, message = "O número da comanda deve ser maior que zero") private Integer numero;
    @NotNull(message = "O ID do usuário é obrigatório") private Long usuarioId;
}