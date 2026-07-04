package br.com.levimarques.banco_digital.controller;

import br.com.levimarques.banco_digital.dto.TransferResponseDTO;
import br.com.levimarques.banco_digital.entity.TransferStatus;
import br.com.levimarques.banco_digital.exception.InsufficientBalanceException;
import br.com.levimarques.banco_digital.service.TransferService;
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

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferService transferService;

    @Test
    void shouldExecuteTransfer() throws Exception {
        TransferResponseDTO response = new TransferResponseDTO(
                10L, 1L, "Origem", 2L, "Destino", new BigDecimal("200.00"),
                TransferStatus.COMPLETED, null, LocalDateTime.now()
        );

        when(transferService.transfer(any())).thenReturn(response);

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\":1,\"destinationAccountId\":2,\"amount\":200.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void shouldReturnUnprocessableWhenBalanceIsInsufficient() throws Exception {
        when(transferService.transfer(any())).thenThrow(new InsufficientBalanceException(1L));

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\":1,\"destinationAccountId\":2,\"amount\":5000.00}"))
                .andExpect(status().is(422));
    }

    @Test
    void shouldListTransfersByAccount() throws Exception {
        TransferResponseDTO transfer = new TransferResponseDTO(
                10L, 1L, "Origem", 2L, "Destino", new BigDecimal("200.00"),
                TransferStatus.COMPLETED, null, LocalDateTime.now()
        );
        when(transferService.getTransfersByAccountId(1L)).thenReturn(List.of(transfer));

        mockMvc.perform(get("/api/transfers/account/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void shouldReturnBadRequestWhenAmountIsZero() throws Exception {
        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sourceAccountId\":1,\"destinationAccountId\":2,\"amount\":0}"))
                .andExpect(status().isBadRequest());
    }
}
