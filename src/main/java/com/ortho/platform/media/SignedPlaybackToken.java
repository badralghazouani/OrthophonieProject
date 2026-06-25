package com.ortho.platform.media;

import java.time.Instant;

/**
 * A time-limited, signed grant for streaming one content item. Returned to the client so its player
 * can fetch the (provider-hosted, HLS-encrypted) manifest. Carries no raw media and no reusable
 * provider credentials.
 */
public record SignedPlaybackToken(
        String manifestUrl, String token, Instant expiresAt, String contentType) {}
