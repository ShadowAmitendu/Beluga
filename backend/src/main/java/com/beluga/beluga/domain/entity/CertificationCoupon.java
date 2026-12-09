package com.beluga.beluga.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "certification_coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificationCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_enrollment_id", nullable = false, unique = true)
    private Enrollment sourceEnrollment;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "replacement_enrollment_id", unique = true)
    private Enrollment replacementEnrollment;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Builder.Default
    @Column(nullable = false)
    private short discountPercent = 95;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "redeemed_course_id")
    private Course redeemedCourse;

    @Column(nullable = false, updatable = false)
    private Instant issuedAt;

    private Instant expiresAt;

    private Instant usedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.issuedAt = now;
        if (this.expiresAt == null) {
            this.expiresAt = now.plusSeconds(90L * 24 * 3600);
        }
    }
}
