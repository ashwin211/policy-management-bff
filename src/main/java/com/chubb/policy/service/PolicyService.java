
package com.chubb.policy.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.chubb.policy.entity.PolicyEntity;
import com.chubb.policy.repository.PolicyRepository;
import com.chubb.policy.specification.PolicySpecification;
import com.chubb.policy.api.generated.model.PolicySummary;
import com.chubb.policy.exception.PolicyNotFoundException;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    // Get policy by ID
    public PolicyEntity getPolicyById(UUID id) {
        return policyRepository.findById(id)
                .orElseThrow(() ->
                        new PolicyNotFoundException(
                                "Policy not found with ID: " + id
                        ));
    }

    // Get policies with pagination and filters
    public Page<PolicyEntity> getPolicies(
            int page, int size, String sort, String status,
            String lineOfBusiness, String region,
            LocalDate effectiveDateFrom, LocalDate effectiveDateTo,
            String search) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be 0 or greater");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        String[] sortParams = sort.split(",");
        String sortField = sortParams[0];

        Sort.Direction direction = sortParams.length > 1
                && sortParams[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(direction, sortField));

        Specification<PolicyEntity> specification =
                Specification.where(PolicySpecification.hasStatus(status))
                        .and(PolicySpecification.hasLineOfBusiness(lineOfBusiness))
                        .and(PolicySpecification.hasRegion(region))
                        .and(PolicySpecification.effectiveDateAfter(effectiveDateFrom))
                        .and(PolicySpecification.effectiveDateBefore(effectiveDateTo))
                        .and(PolicySpecification.search(search));

        return policyRepository.findAll(specification, pageable);
    }

    // Bulk flag policies for review
    public int flagPolicies(Set<UUID> policyIds) {

        if (policyIds == null || policyIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Policy IDs must not be empty");
        }

        List<PolicyEntity> policies =
                policyRepository.findAllById(policyIds);

        for (PolicyEntity policy : policies) {
            policy.setFlaggedForReview(true);
        }

        policyRepository.saveAll(policies);

        return policies.size();
    }

    // Get policy summary
    public PolicySummary getPolicySummary() {

        PolicySummary summary = new PolicySummary();

        // Total policy count
        summary.setTotalPolicies(policyRepository.count());

        // Count policies by status
        Map<String, Long> countsByStatus = new LinkedHashMap<>();

        countsByStatus.put("Active",
                policyRepository.countByStatus("Active"));

        countsByStatus.put("Expired",
                policyRepository.countByStatus("Expired"));

        countsByStatus.put("Pending",
                policyRepository.countByStatus("Pending"));

        countsByStatus.put("Cancelled",
                policyRepository.countByStatus("Cancelled"));

        summary.setCountsByStatus(countsByStatus);

        // Calculate premium totals in PostgreSQL
        Map<String, Double> premiumByLineOfBusiness =
                new LinkedHashMap<>();

        List<Object[]> premiumResults =
                policyRepository.getPremiumTotalsByLineOfBusiness();

        for (Object[] result : premiumResults) {

            String lineOfBusiness = (String) result[0];

            BigDecimal totalPremium = (BigDecimal) result[1];

            premiumByLineOfBusiness.put(
                    lineOfBusiness,
                    totalPremium.doubleValue()
            );
        }

        summary.setPremiumByLineOfBusiness(
                premiumByLineOfBusiness);

        // Count policies expiring in the next 30 days
        LocalDate today = LocalDate.now();
        LocalDate next30Days = today.plusDays(30);

        long expiringSoonCount =
                policyRepository.countByExpiryDateBetween(
                        today, next30Days);

        summary.setExpiringSoonCount(expiringSoonCount);

        return summary;
    }
}
