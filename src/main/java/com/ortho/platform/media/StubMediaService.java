package com.ortho.platform.media;

import com.ortho.platform.config.MediaProperties;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

/**
 * Placeholder {@link MediaService} that issues HMAC-signed playback tokens without a real provider,
 * so the end-to-end access flow is testable. The signature binds the asset reference and expiry,
 * mirroring how a real signed-URL/CDN integration will behave.
 */
@Service
public class StubMediaService implements MediaService {

    private static final String HLS_CONTENT_TYPE = "application/vnd.apple.mpegurl";
    private static final String HMAC_ALGO = "HmacSHA256";

    private final MediaProperties properties;

    public StubMediaService(MediaProperties properties) {
        this.properties = properties;
    }

    @Override
    public SignedPlaybackToken issuePlaybackToken(String videoReferenceId) {
        Instant expiresAt = Instant.now().plusSeconds(properties.tokenTtlSeconds());
        String payload = videoReferenceId + ":" + expiresAt.getEpochSecond();
        String signature = sign(payload);
        String manifestUrl =
                properties.playbackBaseUrl() + "/" + videoReferenceId + "/index.m3u8";
        return new SignedPlaybackToken(manifestUrl, signature, expiresAt, HLS_CONTENT_TYPE);
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            byte[] keyBytes = decodeSecret(properties.signingSecret());
            mac.init(new SecretKeySpec(keyBytes, HMAC_ALGO));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to sign playback token", ex);
        }
    }

    private static byte[] decodeSecret(String secret) {
        try {
            return Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException ex) {
            return secret.getBytes(StandardCharsets.UTF_8);
        }
    }
}
