package com.aptigen.wallet;

import com.aptigen.common.AuthUtil;
import com.aptigen.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/gifts")
@RequiredArgsConstructor
public class GiftClaimController {
    private final GiftCodeRepository giftCodeRepository;
    private final GiftRedemptionRepository redemptionRepository;
    private final UserService userService;
    private final AuthUtil authUtil;
    private final WalletService walletService;

    @PostMapping("/claim")
    @Transactional
    public ResponseEntity<?> claim(Authentication auth, @RequestBody Map<String, String> body) {
        Long userId = userService.findByEmail(authUtil.extractEmail(auth)).getId();
        String code = body.getOrDefault("code", "").trim().toUpperCase();
        if (code.isBlank()) return ResponseEntity.badRequest().body(Map.of("message", "Enter a gift code"));
        GiftCode gift = giftCodeRepository.findByCodeForUpdate(code).orElse(null);
        if (gift == null) return ResponseEntity.badRequest().body(Map.of("message", "Invalid gift code"));
        if (!gift.isEnabled()) return ResponseEntity.badRequest().body(Map.of("message", "This gift code is disabled"));
        if (gift.getExpiresAt() != null && !gift.getExpiresAt().isAfter(LocalDateTime.now())) return ResponseEntity.badRequest().body(Map.of("message", "This gift code has expired"));
        if (redemptionRepository.existsByGiftCodeIdAndUserId(gift.getId(), userId)) return ResponseEntity.badRequest().body(Map.of("message", "You have already claimed this gift code"));
        redemptionRepository.save(GiftRedemption.builder().giftCodeId(gift.getId()).userId(userId).coinAmount(gift.getCoinAmount()).build());
        CoinWallet wallet = walletService.creditGift(userId, gift.getCoinAmount(), gift.getId());
        return ResponseEntity.ok(Map.of("message", "Gift claimed successfully", "creditedCoins", gift.getCoinAmount(), "balance", wallet.getBalance()));
    }
}
