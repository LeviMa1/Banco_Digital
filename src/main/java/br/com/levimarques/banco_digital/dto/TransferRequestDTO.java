package br.com.levimarques.banco_digital.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequestDTO(
        @NotNull(message = "Conta de origem é obrigatória")
        Long sourceAccountId,

        @NotNull(message = "Conta de destino é obrigatória")
        Long destinationAccountId,

        @NotNull(message = "Valor da transferência é obrigatório")
        @DecimalMin(value = "0.01", inclusive = true, message = "Valor da transferência deve ser maior que zero")
        BigDecimal amount
) {
}
