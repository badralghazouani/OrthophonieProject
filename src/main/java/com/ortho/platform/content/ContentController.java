package com.ortho.platform.content;

import com.ortho.platform.content.dto.ContentDto;
import com.ortho.platform.content.dto.CreateContentRequest;
import com.ortho.platform.media.MediaService;
import com.ortho.platform.media.SignedPlaybackToken;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    private final ContentService contentService;
    private final MediaService mediaService;

    public ContentController(ContentService contentService, MediaService mediaService) {
        this.contentService = contentService;
        this.mediaService = mediaService;
    }

    @PostMapping("/courses/{courseId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ContentDto> addToCourse(
            @PathVariable("courseId") UUID courseId, @Valid @RequestBody CreateContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contentService.addToCourse(courseId, request));
    }

    @PostMapping("/sessions/{sessionId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ContentDto> addToSession(
            @PathVariable("sessionId") UUID sessionId,
            @Valid @RequestBody CreateContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contentService.addToSession(sessionId, request));
    }

    @GetMapping("/courses/{courseId}")
    public List<ContentDto> listForCourse(@PathVariable("courseId") UUID courseId) {
        return contentService.listForCourse(courseId);
    }

    @GetMapping("/sessions/{sessionId}")
    public List<ContentDto> listForSession(@PathVariable("sessionId") UUID sessionId) {
        return contentService.listForSession(sessionId);
    }

    /**
     * Issues a short-lived signed playback token. Access is gated by {@code AccessEvaluator}: the
     * content must be public, or the caller must hold an active enrollment for its owning course or
     * session (respecting drip), or be an admin/the owning instructor.
     */
    @GetMapping("/{contentId}/playback")
    @PreAuthorize("@access.canViewContent(#contentId, authentication)")
    public SignedPlaybackToken playback(@PathVariable("contentId") UUID contentId) {
        return contentService.issuePlayback(contentId, mediaService);
    }
}
