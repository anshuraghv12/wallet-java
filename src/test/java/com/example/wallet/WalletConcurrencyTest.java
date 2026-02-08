package com.example.wallet;

import com.example.wallet.model.Wallet;
import com.example.wallet.repository.WalletRepository;
import com.example.wallet.service.WalletService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@SpringBootTest
@ActiveProfiles("test")
public class WalletConcurrencyTest {

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletRepository walletRepository;

    private UUID walletId;

    @BeforeEach
    void setUp() {
        walletId = UUID.randomUUID();
        walletService.createIfNotExists(walletId, 1000L);
    }

    @Test
    void concurrentDepositsAndWithdrawals_shouldResolveConsistently() throws InterruptedException {
        int threads = 50;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        // 25 deposits of 100, 25 withdrawals of 50 => net +1250
        for (int i = 0; i < 25; i++) {
            exec.submit(() -> {
                try {
                    walletService.processOperation(walletId, com.example.wallet.dto.OperationType.DEPOSIT, 100);
                } finally {
                    latch.countDown();
                }
            });
        }
        for (int i = 0; i < 25; i++) {
            exec.submit(() -> {
                try {
                    walletService.processOperation(walletId, com.example.wallet.dto.OperationType.WITHDRAW, 50);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        Wallet w = walletRepository.findById(walletId).orElseThrow();
        // initial 1000 + (25*100) - (25*50) = 1000 + 2500 - 1250 = 2250
        Assertions.assertEquals(2250L, w.getBalance());
    }
}
