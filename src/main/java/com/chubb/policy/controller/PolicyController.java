
package com.chubb.policy.controller;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import com.chubb.policy.api.generated.PoliciesApi;
import com.chubb.policy.api.generated.model.BulkFlagRequest;
import com.chubb.policy.api.generated.model.BulkFlagResponse;
import com.chubb.policy.api.generated.model.LineOfBusiness;
import com.chubb.policy.api.generated.model.Policy;
import com.chubb.policy.api.generated.model.PolicyPage;
import com.chubb.policy.api.generated.model.PolicyStatus;
import com.chubb.policy.api.generated.model.PolicySummary;

import com.chubb.policy.entity.PolicyEntity;
import com.chubb.policy.mapper.PolicyMapper;
import com.chubb.policy.service.PolicyService;

@Validated
@RestController
public class PolicyController implements PoliciesApi {

    private final PolicyService policyService;
    private final PolicyMapper policyMapper;

    public PolicyController(
            PolicyService policyService,
            PolicyMapper policyMapper) {

        this.policyService = policyService;
        this.policyMapper = policyMapper;
    }

    // Get policy by ID
    @Override
    public ResponseEntity<Policy> getPolicyById(UUID id) {

        PolicyEntity entity = policyService.getPolicyById(id);

        Policy response = policyMapper.toResponse(entity);

        return ResponseEntity.ok(response);
    }

    // Get policies with pagination and filters
    @Override
    public ResponseEntity<PolicyPage> getPolicies(
            Integer page,
            Integer size,
            String sort,
            PolicyStatus status,
            LineOfBusiness lineOfBusiness,
            String region,
            LocalDate effectiveDateFrom,
            LocalDate effectiveDateTo,
            String search) {

        Page<PolicyEntity> policyPage =
                policyService.getPolicies(
                        page,
                        size,
                        sort,
                        status == null ? null : status.getValue(),
                        lineOfBusiness == null
                                ? null : lineOfBusiness.getValue(),
                        region,
                        effectiveDateFrom,
                        effectiveDateTo,
                        search
                );

        PolicyPage response = new PolicyPage();

        response.setContent(
                policyPage.getContent()
                        .stream()
                        .map(policyMapper::toResponse)
                        .toList()
        );

        response.setPage(policyPage.getNumber());
        response.setSize(policyPage.getSize());
        response.setTotalElements(policyPage.getTotalElements());
        response.setTotalPages(policyPage.getTotalPages());

        return ResponseEntity.ok(response);
    }

    // Bulk flag policies for review
    @Override
    public ResponseEntity<BulkFlagResponse> flagPolicies(
            BulkFlagRequest bulkFlagRequest) {

        int flaggedCount = policyService.flagPolicies(
                bulkFlagRequest.getPolicyIds()
        );

        BulkFlagResponse response = new BulkFlagResponse();

        response.setFlaggedCount(flaggedCount);
        response.setMessage(
                "Policies flagged for review successfully"
        );

        return ResponseEntity.ok(response);
    }

    // Get policy summary
    @Override
    public ResponseEntity<PolicySummary> getPolicySummary() {

        PolicySummary summary =
                policyService.getPolicySummary();

        return ResponseEntity.ok(summary);
    }
}
