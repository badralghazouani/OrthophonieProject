package com.ortho.platform.auth.token;

import io.jsonwebtoken.Claims;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Server-side denylist of logged-out JWTs, kept only until each token would have expired. */
@Service
public class TokenRevocationService {

    private static final Logger log = LoggerFactory.getLogger(TokenRevocationService.class);

    private final RevokedTokenRepository repository;

    public TokenRevocationService(RevokedTokenRepository repository) {
        this.repository = repository;
    }

    /** Revokes the token described by these (already verified) claims. Idempotent. */
    @Transactional
    public void revoke(Claims claims) {
        String jti = claims.getId();
        if (jti == null || repository.existsByJti(jti)) {
            return;
        }
        LocalDateTime expiresAt =
                LocalDateTime.ofInstant(claims.getExpiration().toInstant(), ZoneOffset.UTC);
        repository.save(new RevokedToken(jti, expiresAt));
    }

    @Transactional(readOnly = true)
    public boolean isRevoked(String jti) {
        return jti != null && repository.existsByJti(jti);
    }

    /** Hourly purge of denylist rows whose token has expired anyway. */
    @Scheduled(fixedDelayString = "${app.jwt.revocation-purge-interval-ms:3600000}")
    @Transactional
    public void purgeExpired() {
        int removed = repository.deleteExpired(LocalDateTime.now(ZoneOffset.UTC));
        if (removed > 0) {
            log.debug("Purged {} expired revoked tokens", removed);
        }
    }
}
