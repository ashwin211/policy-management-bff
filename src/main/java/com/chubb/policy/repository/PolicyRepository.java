
package com.chubb.policy.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.chubb.policy.entity.PolicyEntity;

@Repository
public interface PolicyRepository extends
        JpaRepository<PolicyEntity, UUID>,
        JpaSpecificationExecutor<PolicyEntity> {

    // Count policies by status
    long countByStatus(String status);

    // Find policies by line of business
    List<PolicyEntity> findByLineOfBusiness(String lineOfBusiness);

    // Count policies expiring within a date range
    long countByExpiryDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    // Calculate premium totals directly in PostgreSQL
    @Query("""
            SELECT p.lineOfBusiness, SUM(p.premiumAmount)
            FROM PolicyEntity p
            GROUP BY p.lineOfBusiness
            """)
    List<Object[]> getPremiumTotalsByLineOfBusiness();
}
