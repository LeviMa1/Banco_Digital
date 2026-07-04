package br.com.levimarques.banco_digital.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponseDTO(
        Long id,
        String name,
        BigDecimal balance,
        LocalDateTime createdAt
) {
}
