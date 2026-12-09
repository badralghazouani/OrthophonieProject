package com.ortho.platform.auth.reset;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Development notifier: writes the reset link to the application log instead of e-mailing it.
 * Replace this bean with a real mail sender before going to production.
 */
@Component
public class LoggingPasswordResetNotifier implements PasswordResetNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingPasswordResetNotifier.class);

    @Override
    public void sendResetLink(String email, String firstName, String resetLink) {
        log.info("Password reset requested for {}: {}", email, resetLink);
    }
}
