package com.integrador.api.pizza.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComandaFechamentoDTO {

    @NotNull(message = "O tipo de pagamento é obrigatório.")
    @NotBlank(message = "O tipo de pagamento não pode ser vazio.")
    @Pattern(regexp = "CREDITO|DEBITO", message = "O tipo de pagamento deve ser 'CREDITO' ou 'DEBITO'.")
    private String tipoPagamento;
}