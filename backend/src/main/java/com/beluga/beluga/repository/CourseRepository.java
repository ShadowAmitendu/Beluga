package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.Course;
import com.beluga.beluga.domain.enums.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByProviderUserId(Long providerId);

    List<Course> findByProviderUserIdAndStatus(Long providerId, CourseStatus status);

    Optional<Course> findByIdAndProviderUserId(Long courseId, Long providerId);

    long countByStatus(CourseStatus status);

    @Query("""
            SELECT DISTINCT c FROM Course c
            LEFT JOIN c.skills s
            WHERE (:status IS NULL OR c.status = :status)
              AND (:providerId IS NULL OR c.provider.userId = :providerId)
              AND (:skill IS NULL OR LOWER(s.name) = LOWER(:skill))
              AND (:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Course> searchCourses(
            @Param("status") CourseStatus status,
            @Param("providerId") Long providerId,
            @Param("skill") String skill,
            @Param("search") String search,
            Pageable pageable
    );
}
