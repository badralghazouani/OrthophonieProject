package com.ortho.platform.content;

import com.ortho.platform.common.enums.ContentType;
import com.ortho.platform.common.exception.BadRequestException;
import com.ortho.platform.common.exception.NotFoundException;
import com.ortho.platform.content.dto.ContentDto;
import com.ortho.platform.content.dto.CreateContentRequest;
import com.ortho.platform.course.Course;
import com.ortho.platform.course.CourseService;
import com.ortho.platform.formation.FormationService;
import com.ortho.platform.formation.FormationSession;
import com.ortho.platform.media.MediaService;
import com.ortho.platform.media.SignedPlaybackToken;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentService {

    private final ContentRepository contentRepository;
    private final CourseService courseService;
    private final FormationService formationService;

    public ContentService(
            ContentRepository contentRepository,
            CourseService courseService,
            FormationService formationService) {
        this.contentRepository = contentRepository;
        this.courseService = courseService;
        this.formationService = formationService;
    }

    @Transactional
    public ContentDto addToCourse(UUID coursePublicId, CreateContentRequest request) {
        Course course = courseService.findByPublicId(coursePublicId);
        CourseContent content = baseContent(request);
        content.setCourse(course);
        return ContentMapper.toDto(contentRepository.save(content));
    }

    @Transactional
    public ContentDto addToSession(UUID sessionPublicId, CreateContentRequest request) {
        FormationSession session = formationService.findSession(sessionPublicId);
        CourseContent content = baseContent(request);
        content.setSession(session);
        return ContentMapper.toDto(contentRepository.save(content));
    }

    @Transactional(readOnly = true)
    public List<ContentDto> listForCourse(UUID coursePublicId) {
        Course course = courseService.findByPublicId(coursePublicId);
        return contentRepository.findAllByCourseIdOrderBySequenceOrderAsc(course.getId()).stream()
                .map(ContentMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ContentDto> listForSession(UUID sessionPublicId) {
        FormationSession session = formationService.findSession(sessionPublicId);
        return contentRepository.findAllBySessionIdOrderBySequenceOrderAsc(session.getId()).stream()
                .map(ContentMapper::toDto)
                .toList();
    }

    /**
     * Issues a signed playback token for the content. Authorization (enrollment/drip/role) is
     * enforced upstream by {@code AccessEvaluator}; here we only require that the item is streamable.
     */
    @Transactional(readOnly = true)
    public SignedPlaybackToken issuePlayback(UUID publicId, MediaService mediaService) {
        CourseContent content = findByPublicId(publicId);
        if (content.getContentType() != ContentType.VIDEO
                || content.getVideoReferenceId() == null
                || content.getVideoReferenceId().isBlank()) {
            throw new BadRequestException("Content has no streamable video");
        }
        return mediaService.issuePlaybackToken(content.getVideoReferenceId());
    }

    public CourseContent findByPublicId(UUID publicId) {
        return contentRepository
                .findByPublicId(publicId)
                .orElseThrow(() -> new NotFoundException("Content not found: " + publicId));
    }

    private CourseContent baseContent(CreateContentRequest request) {
        if (request.contentType() == ContentType.VIDEO
                && (request.videoReferenceId() == null || request.videoReferenceId().isBlank())) {
            throw new BadRequestException("videoReferenceId is required for VIDEO content");
        }
        CourseContent content = new CourseContent();
        content.setTitle(request.title());
        content.setDescription(request.description());
        content.setContentType(request.contentType());
        content.setSequenceOrder(request.sequenceOrder());
        content.setVideoReferenceId(request.videoReferenceId());
        content.setDurationSeconds(request.durationSeconds());
        content.setAccessType(request.accessType());
        content.setPublishAt(request.publishAt());
        return content;
    }
}
