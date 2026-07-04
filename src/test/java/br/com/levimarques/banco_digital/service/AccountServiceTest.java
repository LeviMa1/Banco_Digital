package br.com.levimarques.banco_digital.service;

import br.com.levimarques.banco_digital.dto.AccountRequestDTO;
import br.com.levimarques.banco_digital.dto.AccountResponseDTO;
import br.com.levimarques.banco_digital.entity.Account;
import br.com.levimarques.banco_digital.exception.AccountNotFoundException;
import br.com.levimarques.banco_digital.repository.AccountRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void shouldCreateAccount() {
        AccountRequestDTO request = new AccountRequestDTO("João Silva", new BigDecimal("1000.00"));
        Account saved = Account.builder()
                .id(1L)
                .name(request.name())
                .balance(request.initialBalance())
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.save(any(Account.class))).thenReturn(saved);

        AccountResponseDTO response = accountService.createAccount(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("João Silva");
        assertThat(response.balance()).isEqualTo(new BigDecimal("1000.00"));
    }

    @Test
    void shouldFindAccountById() {
        Account account = Account.builder()
                .id(1L)
                .name("Maria Souza")
                .balance(new BigDecimal("500.00"))
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        AccountResponseDTO response = accountService.findById(1L);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Maria Souza");
    }

    @Test
    void shouldThrowWhenAccountNotFound() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.findById(99L))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void shouldListAllAccounts() {
        Account account1 = Account.builder().id(1L).name("A").balance(BigDecimal.TEN).createdAt(LocalDateTime.now()).build();
        Account account2 = Account.builder().id(2L).name("B").balance(BigDecimal.TEN).createdAt(LocalDateTime.now()).build();

        when(accountRepository.findAll()).thenReturn(List.of(account1, account2));

        List<AccountResponseDTO> response = accountService.listAll();

        assertThat(response).hasSize(2);
    }
}
