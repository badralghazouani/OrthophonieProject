package com.ortho.platform.auth.reset;

import com.ortho.platform.common.exception.BadRequestException;
import com.ortho.platform.config.PasswordResetProperties;
import com.ortho.platform.user.User;
import com.ortho.platform.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

/** "Forgot password" flow: issue a single-use, short-lived link, then accept a new password. */
@Service
public class PasswordResetService {

    static final String INVALID_TOKEN_MESSAGE = "Invalid or expired reset token";

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetNotifier notifier;
    private final PasswordResetProperties properties;
    private final Clock clock;

    @Autowired
    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetNotifier notifier,
            PasswordResetProperties properties) {
        this(userRepository, tokenRepository, passwordEncoder, notifier, properties, Clock.systemUTC());
    }

    PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetNotifier notifier,
            PasswordResetProperties properties,
            Clock clock) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.notifier = notifier;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * Sends a reset link if the e-mail belongs to an active account. Unknown e-mails are silently
     * ignored so the endpoint cannot be used to discover which addresses are registered.
     */
    @Transactional
    public void requestReset(String email) {
        userRepository
                .findByEmailIgnoreCase(email.trim())
                .filter(User::isEnabled)
                .ifPresent(this::issueToken);
    }

    /** Sets a new password from a valid link and signs the user out of every device. */
    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        LocalDateTime now = now();
        PasswordResetToken token =
                tokenRepository
                        .findByTokenHash(hash(rawToken))
                        .filter(t -> t.isUsable(now))
                        .orElseThrow(() -> new BadRequestException(INVALID_TOKEN_MESSAGE));

        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.incrementTokenVersion();
        token.markUsed(now);
        tokenRepository.invalidateOpenTokens(user, now);
    }

    private void issueToken(User user) {
        LocalDateTime now = now();
        tokenRepository.invalidateOpenTokens(user, now);

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokenRepository.save(
                new PasswordResetToken(
                        user, hash(rawToken), now, now.plusMinutes(properties.tokenTtlMinutes())));

        String link =
                UriComponentsBuilder.fromUriString(properties.resetUrl())
                        .queryParam("token", rawToken)
                        .build()
                        .toUriString();
        notifier.sendResetLink(user.getEmail(), user.getFirstName(), link);
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    static String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
