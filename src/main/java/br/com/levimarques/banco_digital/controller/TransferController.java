package br.com.levimarques.banco_digital.controller;

import br.com.levimarques.banco_digital.dto.TransferRequestDTO;
import br.com.levimarques.banco_digital.dto.TransferResponseDTO;
import br.com.levimarques.banco_digital.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    public ResponseEntity<TransferResponseDTO> transfer(@RequestBody @Valid TransferRequestDTO dto) {
        TransferResponseDTO result = transferService.transfer(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransferResponseDTO>> listByAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(transferService.getTransfersByAccountId(accountId));
    }
}
