package br.com.levimarques.banco_digital.controller;

import br.com.levimarques.banco_digital.dto.AccountResponseDTO;
import br.com.levimarques.banco_digital.exception.AccountNotFoundException;
import br.com.levimarques.banco_digital.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void shouldCreateAccount() throws Exception {
        AccountResponseDTO response = new AccountResponseDTO(1L, "João Silva", new BigDecimal("1000.00"), LocalDateTime.now());

        when(accountService.createAccount(any())).thenReturn(response);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"João Silva\",\"initialBalance\":1000.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("João Silva"))
                .andExpect(jsonPath("$.balance").value(1000.00));
    }

    @Test
    void shouldFindAccountById() throws Exception {
        AccountResponseDTO response = new AccountResponseDTO(1L, "Maria", new BigDecimal("500.00"), LocalDateTime.now());
        when(accountService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Maria"));
    }

    @Test
    void shouldReturnNotFoundWhenAccountDoesNotExist() throws Exception {
        when(accountService.findById(99L)).thenThrow(new AccountNotFoundException(99L));

        mockMvc.perform(get("/api/accounts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldListAllAccounts() throws Exception {
        AccountResponseDTO account1 = new AccountResponseDTO(1L, "A", BigDecimal.TEN, LocalDateTime.now());
        AccountResponseDTO account2 = new AccountResponseDTO(2L, "B", BigDecimal.TEN, LocalDateTime.now());
        when(accountService.listAll()).thenReturn(List.of(account1, account2));

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"initialBalance\":1000.00}"))
                .andExpect(status().isBadRequest());
    }
}
