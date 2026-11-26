package com.aptigen.wallet;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final CoinWalletRepository walletRepository;
    private final CoinTransactionRepository transactionRepository;

    @Transactional
    public CoinWallet createWallet(Long userId) {
        CoinWallet wallet = CoinWallet.builder()
                .userId(userId)
                .balance(0)
                .build();
        return walletRepository.save(wallet);
    }

    public CoinWallet getWallet(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("No wallet for user " + userId));
    }

    @Retryable(retryFor = OptimisticLockingFailureException.class, maxAttempts = 3, backoff = @Backoff(delay = 100))
    @Transactional
    public void credit(Long userId, int amount, TransactionType type, Long referenceId) {
        CoinWallet wallet = getWallet(userId);
        wallet.setBalance(wallet.getBalance() + amount);
        walletRepository.save(wallet);

        transactionRepository.save(CoinTransaction.builder()
                .userId(userId)
                .amount(amount)
                .type(type)
                .referenceId(referenceId)
                .build());
    }

    @Retryable(retryFor = OptimisticLockingFailureException.class, maxAttempts = 3, backoff = @Backoff(delay = 100))
    @Transactional
    public void debit(Long userId, int amount, TransactionType type, Long referenceId) {
        CoinWallet wallet = getWallet(userId);
        if (wallet.getBalance() < amount) {
            throw new InsufficientCoinsException("Not enough AG coins. Balance: " + wallet.getBalance());
        }
        wallet.setBalance(wallet.getBalance() - amount);
        walletRepository.save(wallet);

        transactionRepository.save(CoinTransaction.builder()
                .userId(userId)
                .amount(-amount)
                .type(type)
                .referenceId(referenceId)
                .build());
    }

    @Transactional
    public CoinWallet adjustByAdmin(Long userId, int delta, String reason, Long adminId) {
        if (delta == 0) throw new IllegalArgumentException("Coin adjustment cannot be zero");
        CoinWallet wallet = getWallet(userId);
        int updatedBalance = wallet.getBalance() + delta;
        if (updatedBalance < 0) throw new IllegalArgumentException("Coin balance cannot be negative");
        wallet.setBalance(updatedBalance);
        walletRepository.save(wallet);
        transactionRepository.save(CoinTransaction.builder().userId(userId).amount(delta)
                .type(TransactionType.ADMIN_ADJUSTMENT).reason(reason).actorUserId(adminId)
                .balanceAfter(updatedBalance).build());
        return wallet;
    }

    @Transactional
    public CoinWallet creditGift(Long userId, int amount, Long giftCodeId) {
        CoinWallet wallet = getWallet(userId);
        wallet.setBalance(wallet.getBalance() + amount);
        walletRepository.save(wallet);
        transactionRepository.save(CoinTransaction.builder().userId(userId).amount(amount)
                .type(TransactionType.GIFT_REDEMPTION).referenceId(giftCodeId)
                .reason("Gift code redemption").balanceAfter(wallet.getBalance()).build());
        return wallet;
    }
}
