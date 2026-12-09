package com.ortho.platform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param resetUrl front-end page that receives the token as {@code ?token=...}
 * @param tokenTtlMinutes how long a reset link stays valid
 */
@ConfigurationProperties(prefix = "app.password-reset")
public record PasswordResetProperties(String resetUrl, long tokenTtlMinutes) {}
