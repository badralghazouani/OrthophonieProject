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
import lombok.Getter;
import lombok.Setter;

/**
 * The shared media unit for both content models. It is owned by exactly one of a {@link Course}
 * (fixed sequence) or a {@link FormationSession} (drip) — enforced by a DB check constraint.
 *
 * <p>Per the no-download policy it stores only {@code videoReferenceId}, the opaque reference to the
 * asset at the hosting provider — never a raw file or a direct URL.
 */
@Entity
@Table(name = "course_contents")
@Getter
@Setter
public class CourseContent extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(length = 4000)
    private String description;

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
}
