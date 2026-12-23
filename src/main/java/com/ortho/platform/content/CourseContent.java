package com.ortho.platform.content;

import com.ortho.platform.common.BaseEntity;
import com.ortho.platform.common.enums.AccessType;
import com.ortho.platform.common.enums.ContentType;
import com.ortho.platform.course.Course;
import com.ortho.platform.formation.FormationSession;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * The shared media unit for both content models. It is owned by exactly one of a {@link Course}
 * (fixed sequence) or a {@link FormationSession} (drip) — enforced by a DB check constraint.
 *
 * <p>Per the no-download policy it stores only {@code videoReferenceId}, the opaque reference to the
 * asset at the hosting provider — never a raw file or a direct URL.
 */
@Entity
@Table(name = "course_contents")
public class CourseContent extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", nullable = false, length = 16)
    private ContentType contentType;

    @Column(name = "sequence_order", nullable = false)
    private int sequenceOrder;

    /** Opaque asset reference at the video provider. The backend never serves raw bytes. */
    @Column(name = "video_reference_id")
    private String videoReferenceId;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_type", nullable = false, length = 16)
    private AccessType accessType = AccessType.PRIVATE;

    /** Drip release timestamp; null means available immediately to enrolled users. */
    @Column(name = "publish_at")
    private LocalDateTime publishAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private FormationSession session;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ContentType getContentType() {
        return contentType;
    }

    public void setContentType(ContentType contentType) {
        this.contentType = contentType;
    }

    public int getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(int sequenceOrder) {
        this.sequenceOrder = sequenceOrder;
    }

    public String getVideoReferenceId() {
        return videoReferenceId;
    }

    public void setVideoReferenceId(String videoReferenceId) {
        this.videoReferenceId = videoReferenceId;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public AccessType getAccessType() {
        return accessType;
    }

    public void setAccessType(AccessType accessType) {
        this.accessType = accessType;
    }

    public LocalDateTime getPublishAt() {
        return publishAt;
    }

    public void setPublishAt(LocalDateTime publishAt) {
        this.publishAt = publishAt;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public FormationSession getSession() {
        return session;
    }

    public void setSession(FormationSession session) {
        this.session = session;
    }
}
