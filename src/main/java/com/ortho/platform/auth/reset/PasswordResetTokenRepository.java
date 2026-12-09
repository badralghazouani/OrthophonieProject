package com.ortho.platform.auth.reset;

import com.ortho.platform.user.User;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    /** Burns every still-open reset token of the user, so only the newest link ever works. */
    @Modifying
    @Query(
            "update PasswordResetToken t set t.usedAt = :now"
                    + " where t.user = :user and t.usedAt is null")
    int invalidateOpenTokens(@Param("user") User user, @Param("now") LocalDateTime now);
}
