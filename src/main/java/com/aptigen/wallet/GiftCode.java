package com.aptigen.wallet;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gift_codes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GiftCode {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 80) private String code;
    @Column(name = "coin_amount", nullable = false) private int coinAmount;
    @Column(name = "expires_at") private LocalDateTime expiresAt;
    @Column(nullable = false) @Builder.Default private boolean enabled = true;
    @Column(name = "created_by", nullable = false) private Long createdBy;
    @Column(name = "created_at", nullable = false, updatable = false) @Builder.Default private LocalDateTime createdAt = LocalDateTime.now();
}
