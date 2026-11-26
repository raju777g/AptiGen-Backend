package com.aptigen.wallet;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface GiftCodeRepository extends JpaRepository<GiftCode, Long> {
    Optional<GiftCode> findByCodeIgnoreCase(String code);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from GiftCode g where upper(g.code) = upper(:code)")
    Optional<GiftCode> findByCodeForUpdate(@Param("code") String code);
    List<GiftCode> findAllByOrderByCreatedAtDesc();
}
