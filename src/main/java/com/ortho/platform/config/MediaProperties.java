package com.ortho.platform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.media")
public record MediaProperties(String signingSecret, String playbackBaseUrl, long tokenTtlSeconds) {}
