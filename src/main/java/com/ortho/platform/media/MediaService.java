package com.ortho.platform.media;

/**
 * Abstraction over the secure video host. Both Courses and Formations go through this single
 * interface, satisfying the shared secure media-service requirement.
 *
 * <p>The concrete provider (AWS S3 + CloudFront signed URLs, Mux, Cloudflare Stream, ...) is chosen
 * in a later phase; only this contract and the stub exist today. Implementations must return
 * short-lived signed grants and must never expose downloadable raw files.
 */
public interface MediaService {

    /**
     * Issues a signed, time-limited playback grant for the given provider asset reference.
     *
     * @param videoReferenceId opaque asset id stored on the content entity
     * @return a signed token plus the manifest URL the player should load
     */
    SignedPlaybackToken issuePlaybackToken(String videoReferenceId);
}
