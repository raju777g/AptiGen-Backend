package com.aptigen.wallet;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gift_redemptions", uniqueConstraints = @UniqueConstraint(name = "uk_gift_user", columnNames = {"gift_code_id", "user_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GiftRedemption {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "gift_code_id", nullable = false) private Long giftCodeId;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "coin_amount", nullable = false) private int coinAmount;
    @Column(name = "redeemed_at", nullable = false, updatable = false) @Builder.Default private LocalDateTime redeemedAt = LocalDateTime.now();
}
