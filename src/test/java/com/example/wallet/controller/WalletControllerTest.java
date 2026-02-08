package com.example.wallet.controller;

import com.example.wallet.dto.OperationType;
import com.example.wallet.dto.WalletBalanceResponse;
import com.example.wallet.dto.WalletOperationRequest;
import com.example.wallet.service.WalletService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.is;

@WebMvcTest(controllers = WalletController.class)
public class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WalletService walletService;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void getBalance_returnsBalance() throws Exception {
        UUID id = UUID.randomUUID();
        Mockito.when(walletService.getBalance(id)).thenReturn(500L);

        mockMvc.perform(get("/api/v1/wallets/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId", is(id.toString())))
                .andExpect(jsonPath("$.balance", is(500)));
    }

    @Test
    void postDeposit_callsService() throws Exception {
        UUID id = UUID.randomUUID();
        WalletOperationRequest req = new WalletOperationRequest();
        req.setWalletId(id);
        req.setOperationType(OperationType.DEPOSIT);
        req.setAmount(100);

        Mockito.when(walletService.processOperation(id, OperationType.DEPOSIT, 100)).thenReturn(600L);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.walletId", is(id.toString())))
                .andExpect(jsonPath("$.balance", is(600)));
    }
}
