package com.ortho.platform.auth.reset;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ortho.platform.common.exception.BadRequestException;
import com.ortho.platform.config.PasswordResetProperties;
import com.ortho.platform.user.User;
import com.ortho.platform.user.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordResetServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private final PasswordResetTokenRepository tokens = mock(PasswordResetTokenRepository.class);
    private final PasswordResetService service =
            new PasswordResetService(
                    mock(UserRepository.class),
                    tokens,
                    mock(PasswordEncoder.class),
                    mock(PasswordResetNotifier.class),
                    new PasswordResetProperties("http://localhost/reset", 30),
                    Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void expired_token_is_rejected() {
        LocalDateTime now = LocalDateTime.ofInstant(NOW, ZoneOffset.UTC);
        PasswordResetToken expired =
                new PasswordResetToken(
                        new User(),
                        PasswordResetService.hash("raw"),
                        now.minusMinutes(31),
                        now.minusMinutes(1));
        when(tokens.findByTokenHash(PasswordResetService.hash("raw")))
                .thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> service.resetPassword("raw", "newPassword1"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(PasswordResetService.INVALID_TOKEN_MESSAGE);
    }
}
