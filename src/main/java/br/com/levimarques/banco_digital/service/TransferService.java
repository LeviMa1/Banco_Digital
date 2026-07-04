package br.com.levimarques.banco_digital.service;

import br.com.levimarques.banco_digital.dto.TransferRequestDTO;
import br.com.levimarques.banco_digital.dto.TransferResponseDTO;
import br.com.levimarques.banco_digital.entity.Account;
import br.com.levimarques.banco_digital.entity.Transfer;
import br.com.levimarques.banco_digital.entity.TransferStatus;
import br.com.levimarques.banco_digital.exception.AccountNotFoundException;
import br.com.levimarques.banco_digital.exception.InsufficientBalanceException;
import br.com.levimarques.banco_digital.exception.TransferException;
import br.com.levimarques.banco_digital.repository.AccountRepository;
import br.com.levimarques.banco_digital.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final NotificationService notificationService;

    @Transactional
    public TransferResponseDTO transfer(TransferRequestDTO dto) {
        if (dto.sourceAccountId().equals(dto.destinationAccountId())) {
            throw new TransferException("Conta de origem e destino devem ser diferentes");
        }

        Account source = findAccount(dto.sourceAccountId());
        Account destination = findAccount(dto.destinationAccountId());

        if (source.getBalance().compareTo(dto.amount()) < 0) {
            throw new InsufficientBalanceException(source.getId());
        }

        source.debit(dto.amount());
        destination.credit(dto.amount());

        accountRepository.saveAll(List.of(source, destination));

        Transfer transfer = Transfer.builder()
                .sourceAccount(source)
                .destinationAccount(destination)
                .amount(dto.amount())
                .status(TransferStatus.COMPLETED)
                .build();

        Transfer savedTransfer = transferRepository.save(transfer);

        notifyTransfer(source, destination, dto.amount());

        return toResponseDTO(savedTransfer);
    }

    @Transactional(readOnly = true)
    public List<TransferResponseDTO> getTransfersByAccountId(Long accountId) {
        Account account = findAccount(accountId);

        return transferRepository.findByAccount(account).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    private void notifyTransfer(Account source, Account destination, BigDecimal amount) {
        String formattedAmount = amount.toString();
        notificationService.notify(source, "Transferência de " + formattedAmount + " enviada para conta " + destination.getId());
        notificationService.notify(destination, "Transferência de " + formattedAmount + " recebida da conta " + source.getId());
    }

    private TransferResponseDTO toResponseDTO(Transfer transfer) {
        return new TransferResponseDTO(
                transfer.getId(),
                transfer.getSourceAccount().getId(),
                transfer.getSourceAccount().getName(),
                transfer.getDestinationAccount().getId(),
                transfer.getDestinationAccount().getName(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getFailureReason(),
                transfer.getCreatedAt()
        );
    }
}
