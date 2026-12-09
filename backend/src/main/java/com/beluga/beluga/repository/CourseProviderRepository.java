package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.CourseProvider;
import com.beluga.beluga.domain.enums.AccountStatus;
import com.beluga.beluga.domain.enums.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseProviderRepository extends JpaRepository<CourseProvider, Long> {

    List<CourseProvider> findByApprovalStatus(ApprovalStatus approvalStatus);

    List<CourseProvider> findByUserStatus(AccountStatus status);

    @Query("""
            SELECT p FROM CourseProvider p
            WHERE (:approvalStatus IS NULL OR p.approvalStatus = :approvalStatus)
              AND (:userStatus IS NULL OR p.user.status = :userStatus)
              AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(p.ownerName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<CourseProvider> searchProviders(
            @Param("approvalStatus") ApprovalStatus approvalStatus,
            @Param("userStatus") AccountStatus userStatus,
            @Param("search") String search,
            Pageable pageable
    );
}
