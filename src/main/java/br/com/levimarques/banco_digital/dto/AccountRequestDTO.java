package br.com.levimarques.banco_digital.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AccountRequestDTO(
        @NotBlank(message = "Nome do titular é obrigatório")
        String name,

        @NotNull(message = "Saldo inicial é obrigatório")
        @DecimalMin(value = "0.00", inclusive = true, message = "Saldo inicial não pode ser negativo")
        BigDecimal initialBalance
) {
}
