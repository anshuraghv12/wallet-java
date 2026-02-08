package com.example.wallet.controller;

import com.example.wallet.dto.OperationType;
import com.example.wallet.dto.WalletBalanceResponse;
import com.example.wallet.dto.WalletOperationRequest;
import com.example.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/wallet")
    public ResponseEntity<WalletBalanceResponse> operate(@Valid @RequestBody WalletOperationRequest request) {
        UUID id = request.getWalletId();
        OperationType op = request.getOperationType();
        long amount = request.getAmount();
        long balance = walletService.processOperation(id, op, amount);
        WalletBalanceResponse resp = new WalletBalanceResponse(id, balance);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/wallets/{walletId}")
    public ResponseEntity<WalletBalanceResponse> getBalance(@PathVariable UUID walletId) {
        long balance = walletService.getBalance(walletId);
        return ResponseEntity.ok(new WalletBalanceResponse(walletId, balance));
    }
}
