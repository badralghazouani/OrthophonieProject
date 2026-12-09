package com.ortho.platform.progress;

import com.ortho.platform.common.BaseEntity;
import com.ortho.platform.content.CourseContent;
import com.ortho.platform.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/** One user's progress on one lesson (content item): watched/completed flag and resume position. */
@Entity
@Table(
        name = "content_progress",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uq_progress_user_content",
                        columnNames = {"user_id", "content_id"}))
@Getter
@Setter
public class ContentProgress extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "content_id", nullable = false)
    private CourseContent content;

    @Column(nullable = false)
    private boolean completed = false;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "last_position_seconds")
    private Integer lastPositionSeconds;
}
