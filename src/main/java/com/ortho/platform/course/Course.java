package com.ortho.platform.course;

import com.ortho.platform.common.BaseEntity;
import com.ortho.platform.common.enums.AccessType;
import com.ortho.platform.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

/** A fixed, Udemy-style course: a static sequence of content owned directly by the course. */
@Entity
@Table(name = "courses")
@Getter
@Setter
public class Course extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(length = 4000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_type", nullable = false, length = 16)
    private AccessType accessType = AccessType.PUBLIC;

    @Column(precision = 19, scale = 2)
    private BigDecimal price;

    @Column(length = 3)
    private String currency;

    /** Cover image shown on catalog cards and the course page (external URL). */
    @Column(name = "thumbnail_url", length = 1024)
    private String thumbnailUrl;

    @Column(nullable = false)
    private boolean published = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private User instructor;
}
