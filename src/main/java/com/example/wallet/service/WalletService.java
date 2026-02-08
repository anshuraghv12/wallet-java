package com.example.wallet.service;

import com.example.wallet.dto.OperationType;
import com.example.wallet.exception.InsufficientFundsException;
import com.example.wallet.exception.WalletNotFoundException;
import com.example.wallet.model.Wallet;
import com.example.wallet.repository.WalletRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private static final int MAX_RETRIES = 5;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional(readOnly = true)
    public long getBalance(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        return wallet.getBalance();
    }

    @Transactional
    public long processOperation(UUID walletId, OperationType operationType, long amount) {
        int attempt = 0;
        while (true) {
            attempt++;
            try {
                Wallet wallet = walletRepository.findById(walletId)
                        .orElseThrow(() -> new WalletNotFoundException(walletId));

                if (operationType == OperationType.DEPOSIT) {
                    long newBalance = wallet.getBalance() + amount;
                    wallet.setBalance(newBalance);
                } else if (operationType == OperationType.WITHDRAW) {
                    if (wallet.getBalance() < amount) {
                        throw new InsufficientFundsException("Insufficient funds: requested=" + amount + ", available=" + wallet.getBalance());
                    }
                    wallet.setBalance(wallet.getBalance() - amount);
                }

                Wallet saved = walletRepository.save(wallet);
                // flush occurs at transaction commit, but save may trigger optimistic checks depending on provider
                return saved.getBalance();
            } catch (OptimisticLockingFailureException e) {
                if (attempt >= MAX_RETRIES) {
                    throw e; // will be handled by global exception handler
                }
                // retry
            }
        }
    }

    // helper to create wallet (used in tests/initialization)
    @Transactional
    public Wallet createIfNotExists(UUID walletId, long initialBalance) {
        Optional<Wallet> found = walletRepository.findById(walletId);
        if (found.isPresent()) return found.get();
        Wallet w = new Wallet(walletId, initialBalance);
        return walletRepository.save(w);
    }
}
