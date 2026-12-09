package com.ortho.platform.auth.reset;

/**
 * Delivers a password reset link to a user. The default implementation only logs the link; plug
 * an e-mail sender in here when an SMTP / transactional mail provider is chosen.
 */
public interface PasswordResetNotifier {

    void sendResetLink(String email, String firstName, String resetLink);
}
