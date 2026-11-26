package com.aptigen.wallet;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface GiftRedemptionRepository extends JpaRepository<GiftRedemption, Long> {
    boolean existsByGiftCodeIdAndUserId(Long giftCodeId, Long userId);
    List<GiftRedemption> findByGiftCodeIdOrderByRedeemedAtDesc(Long giftCodeId);
    long countByGiftCodeId(Long giftCodeId);
}
