package com.chubb.policy.specification;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.chubb.policy.entity.PolicyEntity;

public class PolicySpecification {

    public static Specification<PolicyEntity> hasStatus(String status) {
        return (root, query, criteriaBuilder) ->
                status == null ? null :
                criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<PolicyEntity> hasLineOfBusiness(String lineOfBusiness) {
        return (root, query, criteriaBuilder) ->
                lineOfBusiness == null ? null :
                criteriaBuilder.equal(root.get("lineOfBusiness"), lineOfBusiness);
    }

    public static Specification<PolicyEntity> hasRegion(String region) {
        return (root, query, criteriaBuilder) ->
                region == null ? null :
                criteriaBuilder.equal(root.get("region"), region);
    }

    public static Specification<PolicyEntity> effectiveDateAfter(LocalDate fromDate) {
        return (root, query, criteriaBuilder) ->
                fromDate == null ? null :
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("effectiveDate"), fromDate);
    }

    public static Specification<PolicyEntity> effectiveDateBefore(LocalDate toDate) {
        return (root, query, criteriaBuilder) ->
                toDate == null ? null :
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("effectiveDate"), toDate);
    }

    public static Specification<PolicyEntity> search(String search) {
        return (root, query, criteriaBuilder) -> {

            if (search == null || search.trim().isEmpty()) {
                return null;
            }

            String searchValue = "%" + search.toLowerCase() + "%";

            return criteriaBuilder.or(
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("policyNumber")), searchValue),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("policyholderName")), searchValue),
                    criteriaBuilder.like(
                            criteriaBuilder.lower(root.get("underwriter")), searchValue)
            );
        };
    }
}