package br.com.levimarques.banco_digital.service;

import br.com.levimarques.banco_digital.dto.AccountRequestDTO;
import br.com.levimarques.banco_digital.dto.AccountResponseDTO;
import br.com.levimarques.banco_digital.entity.Account;
import br.com.levimarques.banco_digital.exception.AccountNotFoundException;
import br.com.levimarques.banco_digital.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO dto) {
        Account account = Account.builder()
                .name(dto.name())
                .balance(dto.initialBalance())
                .build();
        return toResponseDTO(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponseDTO findById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return toResponseDTO(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> listAll() {
        return accountRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private AccountResponseDTO toResponseDTO(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getName(),
                account.getBalance(),
                account.getCreatedAt()
        );
    }
}
