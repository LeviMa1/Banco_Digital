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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldTransferBetweenAccounts() {
        Account source = Account.builder()
                .id(1L)
                .name("Origem")
                .balance(new BigDecimal("1000.00"))
                .build();
        Account destination = Account.builder()
                .id(2L)
                .name("Destino")
                .balance(new BigDecimal("100.00"))
                .build();
        Transfer saved = Transfer.builder()
                .id(10L)
                .sourceAccount(source)
                .destinationAccount(destination)
                .amount(new BigDecimal("200.00"))
                .status(TransferStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(source));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(destination));
        when(accountRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(transferRepository.save(any(Transfer.class))).thenReturn(saved);

        TransferRequestDTO request = new TransferRequestDTO(1L, 2L, new BigDecimal("200.00"));
        TransferResponseDTO response = transferService.transfer(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.status()).isEqualTo(TransferStatus.COMPLETED);
        assertThat(source.getBalance()).isEqualTo(new BigDecimal("800.00"));
        assertThat(destination.getBalance()).isEqualTo(new BigDecimal("300.00"));
        verify(notificationService, times(2)).notify(any(Account.class), anyString());
    }

    @Test
    void shouldThrowWhenSourceAccountNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        TransferRequestDTO request = new TransferRequestDTO(1L, 2L, new BigDecimal("100.00"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    void shouldThrowWhenInsufficientBalance() {
        Account source = Account.builder().id(1L).name("Origem").balance(new BigDecimal("50.00")).build();
        Account destination = Account.builder().id(2L).name("Destino").balance(new BigDecimal("100.00")).build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(source));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(destination));

        TransferRequestDTO request = new TransferRequestDTO(1L, 2L, new BigDecimal("100.00"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(InsufficientBalanceException.class);
    }

    @Test
    void shouldThrowWhenAccountsAreEqual() {
        TransferRequestDTO request = new TransferRequestDTO(1L, 1L, new BigDecimal("100.00"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(TransferException.class)
                .hasMessageContaining("diferentes");
    }

    @Test
    void shouldListTransfersByAccount() {
        Account account = Account.builder().id(1L).name("João").balance(BigDecimal.TEN).build();
        Transfer transfer = Transfer.builder()
                .id(10L)
                .sourceAccount(account)
                .destinationAccount(Account.builder().id(2L).name("Maria").balance(BigDecimal.TEN).build())
                .amount(new BigDecimal("5.00"))
                .status(TransferStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(transferRepository.findByAccount(account)).thenReturn(List.of(transfer));

        List<TransferResponseDTO> response = transferService.getTransfersByAccountId(1L);

        assertThat(response).hasSize(1);
        assertThat(response.get(0).amount()).isEqualTo(new BigDecimal("5.00"));
    }
}
