package com.beluga.beluga.domain.entity;

import com.beluga.beluga.domain.enums.ApprovalStatus;
import com.beluga.beluga.domain.enums.ProviderType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "course_providers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseProvider {

    @Id
    private Long userId;

    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 150)
    private String ownerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    @Builder.Default
    private ProviderType providerType = ProviderType.PRIVATE;

    @Column(nullable = false, length = 20)
    private String primaryPhone;

    @Column(length = 20)
    private String secondaryPhone;

    @Column(length = 255)
    private String websiteUrl;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "addressLine", column = @Column(name = "address_line", nullable = false)),
            @AttributeOverride(name = "city", column = @Column(name = "city", nullable = false, length = 100)),
            @AttributeOverride(name = "district", column = @Column(name = "district", nullable = false, length = 100)),
            @AttributeOverride(name = "state", column = @Column(name = "state", nullable = false, length = 100)),
            @AttributeOverride(name = "pincode", column = @Column(name = "pincode", nullable = false, length = 15))
    })
    private Address address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING_REVIEW;

    private Long approvedBy;
    private Instant approvedAt;
    private Long rejectedBy;
    private Instant rejectedAt;

    @Column(columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
