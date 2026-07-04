package br.com.levimarques.banco_digital.dto;

import br.com.levimarques.banco_digital.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponseDTO(
        Long id,
        Long sourceAccountId,
        String sourceAccountName,
        Long destinationAccountId,
        String destinationAccountName,
        BigDecimal amount,
        TransferStatus status,
        String failureReason,
        LocalDateTime createdAt
) {
}
