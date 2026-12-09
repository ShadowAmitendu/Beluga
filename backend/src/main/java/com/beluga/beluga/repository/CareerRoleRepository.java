package com.beluga.beluga.repository;

import com.beluga.beluga.domain.entity.CareerRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface CareerRoleRepository extends JpaRepository<CareerRole, Long> {

    @Query("""
            SELECT DISTINCT r FROM CareerRole r
            LEFT JOIN FETCH r.skills
            WHERE (:minPayLpa IS NULL OR r.maxPayLpa >= :minPayLpa)
              AND (:maxPayLpa IS NULL OR r.minPayLpa <= :maxPayLpa)
              AND (:minExp IS NULL OR r.experienceYearsRequired >= :minExp)
              AND (:maxExp IS NULL OR r.experienceYearsRequired <= :maxExp)
              AND (:search IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY r.id ASC
            """)
    List<CareerRole> searchRoles(
            @Param("minPayLpa") BigDecimal minPayLpa,
            @Param("maxPayLpa") BigDecimal maxPayLpa,
            @Param("minExp") BigDecimal minExp,
            @Param("maxExp") BigDecimal maxExp,
            @Param("search") String search
    );
}
