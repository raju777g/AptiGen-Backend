package com.aptigen.wallet;

import com.aptigen.common.AuthUtil;
import com.aptigen.user.User;
import com.aptigen.user.UserRepository;
import com.aptigen.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin/coins")
@RequiredArgsConstructor
public class AdminCoinController {
    private final UserRepository userRepository;
    private final UserService userService;
    private final AuthUtil authUtil;
    private final WalletService walletService;
    private final CoinTransactionRepository transactionRepository;
    private final GiftCodeRepository giftCodeRepository;
    private final GiftRedemptionRepository redemptionRepository;

    record UserSummary(Long id, String name, String email, int balance, String role, boolean blocked, LocalDateTime createdAt) {}
    record AdjustmentRequest(String operation, Integer amount, String reason) {}
    record TransactionView(Long id, int amount, TransactionType type, String reason, Integer balanceAfter, Long actorUserId, LocalDateTime createdAt) {}
    record GiftRequest(String code, Integer coinAmount, LocalDateTime expiresAt) {}
    record GiftView(Long id, String code, int coinAmount, LocalDateTime createdAt, LocalDateTime expiresAt, boolean enabled, long redemptionCount) {}

    @GetMapping("/users")
    public List<UserSummary> searchUsers(Authentication auth, @RequestParam(defaultValue = "") String query) {
        requireAdmin(auth);
        String term = query == null ? "" : query.trim();
        List<User> users = term.isEmpty() ? userRepository.findTop30ByOrderByNameAsc() :
                userRepository.findTop30ByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByNameAsc(term, term);
        return users.stream().map(this::userSummary).toList();
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> user(Authentication auth, @PathVariable Long id) {
        requireAdmin(auth);
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<TransactionView> transactions = transactionRepository.findTop100ByUserIdOrderByCreatedAtDesc(id).stream()
                .map(t -> new TransactionView(t.getId(), t.getAmount(), t.getType(), t.getReason(), t.getBalanceAfter(), t.getActorUserId(), t.getCreatedAt())).toList();
        return ResponseEntity.ok(Map.of("user", userSummary(user), "transactions", transactions));
    }

    @PatchMapping("/users/{id}/balance")
    public ResponseEntity<?> adjust(Authentication auth, @PathVariable Long id, @RequestBody AdjustmentRequest request) {
        Long adminId = requireAdmin(auth);
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (request.amount() == null || request.amount() <= 0) return ResponseEntity.badRequest().body("Amount must be greater than zero");
        String operation = request.operation() == null ? "" : request.operation().toUpperCase();
        if (!operation.equals("ADD") && !operation.equals("DEDUCT")) return ResponseEntity.badRequest().body("Operation must be ADD or DEDUCT");
        if (request.reason() == null || request.reason().isBlank()) return ResponseEntity.badRequest().body("A reason is required");
        int delta = operation.equals("ADD") ? request.amount() : -request.amount();
        CoinWallet wallet = walletService.adjustByAdmin(user.getId(), delta, request.reason().trim(), adminId);
        return ResponseEntity.ok(userSummary(user, wallet.getBalance()));
    }

    @GetMapping("/gift-codes")
    public List<GiftView> giftCodes(Authentication auth) {
        requireAdmin(auth);
        return giftCodeRepository.findAllByOrderByCreatedAtDesc().stream().map(this::giftView).toList();
    }

    @PostMapping("/gift-codes")
    public ResponseEntity<?> createGiftCode(Authentication auth, @RequestBody GiftRequest request) {
        Long adminId = requireAdmin(auth);
        String code = request.code() == null ? "" : request.code().trim().toUpperCase();
        if (code.isEmpty() || code.length() > 80 || !code.matches("[A-Z0-9_-]+")) return ResponseEntity.badRequest().body("Code may contain only letters, numbers, _ and -");
        if (request.coinAmount() == null || request.coinAmount() <= 0) return ResponseEntity.badRequest().body("Coin amount must be greater than zero");
        if (giftCodeRepository.findByCodeIgnoreCase(code).isPresent()) return ResponseEntity.badRequest().body("That gift code already exists");
        GiftCode gift = giftCodeRepository.save(GiftCode.builder().code(code).coinAmount(request.coinAmount()).expiresAt(request.expiresAt()).createdBy(adminId).build());
        return ResponseEntity.ok(giftView(gift));
    }

    @PatchMapping("/gift-codes/{id}/enabled")
    public ResponseEntity<?> toggleGiftCode(Authentication auth, @PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        requireAdmin(auth);
        GiftCode gift = giftCodeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Gift code not found"));
        gift.setEnabled(Boolean.TRUE.equals(body.get("enabled")));
        return ResponseEntity.ok(giftView(giftCodeRepository.save(gift)));
    }

    private UserSummary userSummary(User user) { return userSummary(user, walletService.getWallet(user.getId()).getBalance()); }
    private UserSummary userSummary(User user, int balance) { return new UserSummary(user.getId(), user.getName(), user.getEmail(), balance, user.getRole(), user.isBlocked(), user.getCreatedAt()); }
    private GiftView giftView(GiftCode gift) { return new GiftView(gift.getId(), gift.getCode(), gift.getCoinAmount(), gift.getCreatedAt(), gift.getExpiresAt(), gift.isEnabled(), redemptionRepository.countByGiftCodeId(gift.getId())); }
    private Long requireAdmin(Authentication auth) { User user = userService.findByEmail(authUtil.extractEmail(auth)); if (!"ADMIN".equals(user.getRole())) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Administrator access required"); return user.getId(); }
}
