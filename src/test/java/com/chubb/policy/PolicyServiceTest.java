package com.chubb.policy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.chubb.policy.api.generated.model.PolicySummary;
import com.chubb.policy.entity.PolicyEntity;
import com.chubb.policy.exception.PolicyNotFoundException;
import com.chubb.policy.repository.PolicyRepository;
import com.chubb.policy.service.PolicyService;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @InjectMocks
    private PolicyService policyService;

    private PolicyEntity policy;

    @BeforeEach
    void setUp() {

        policy = new PolicyEntity();

        policy.setId(UUID.randomUUID());
        policy.setPolicyNumber("POL-1001");
        policy.setPolicyholderName("John Smith");
        policy.setLineOfBusiness("Property");
        policy.setPremiumAmount(new BigDecimal("5000.00"));
        policy.setCurrency("USD");
        policy.setStatus("Active");
        policy.setRegion("APAC");
        policy.setUnderwriter("David");
        policy.setFlaggedForReview(false);
        policy.setEffectiveDate(LocalDate.now());
        policy.setExpiryDate(LocalDate.now().plusDays(365));
    }

    // Test 1: Get policy by ID
    @Test
    void testGetPolicyById() {

        UUID policyId = policy.getId();

        when(policyRepository.findById(policyId))
                .thenReturn(Optional.of(policy));

        PolicyEntity result =
                policyService.getPolicyById(policyId);

        assertEquals(policyId, result.getId());
        assertEquals("POL-1001", result.getPolicyNumber());
    }

    // Test 2: Get policy by ID when policy does not exist
    @Test
    void testGetPolicyByIdNotFound() {

        UUID policyId = UUID.randomUUID();

        when(policyRepository.findById(policyId))
                .thenReturn(Optional.empty());

        assertThrows(
                PolicyNotFoundException.class,
                () -> policyService.getPolicyById(policyId)
        );
    }

    // Test 3: Flag policies for review
    @Test
    void testFlagPolicies() {

        UUID policyId = policy.getId();

        when(policyRepository.findAllById(any()))
                .thenReturn(List.of(policy));

        when(policyRepository.saveAll(any()))
                .thenReturn(List.of(policy));

        int flaggedCount =
                policyService.flagPolicies(java.util.Set.of(policyId));

        assertEquals(1, flaggedCount);
        assertEquals(true, policy.isFlaggedForReview());
    }

    // Test 4: Get policies with pagination and sorting
    @Test
    void testGetPoliciesPaginationAndSorting() {

        List<PolicyEntity> policies = new ArrayList<>();
        policies.add(policy);

        Page<PolicyEntity> policyPage = new PageImpl<>(
                policies,
                PageRequest.of(
                        0,
                        10,
                        Sort.by(Sort.Direction.DESC, "createdAt")
                ),
                1
        );

        when(policyRepository.findAll(
                any(org.springframework.data.jpa.domain.Specification.class),
                any(Pageable.class)
        )).thenReturn(policyPage);

        Page<PolicyEntity> result =
                policyService.getPolicies(
                        0,
                        10,
                        "createdAt,desc",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        assertEquals(1, result.getContent().size());
        assertEquals("POL-1001",
                result.getContent().get(0).getPolicyNumber());
        assertEquals(1L, result.getTotalElements());
    }

    // Test 5: Get policy summary
    @Test
    void testGetPolicySummary() {

        when(policyRepository.count())
                .thenReturn(250L);

        when(policyRepository.countByStatus("Active"))
                .thenReturn(100L);

        when(policyRepository.countByStatus("Expired"))
                .thenReturn(50L);

        when(policyRepository.countByStatus("Pending"))
                .thenReturn(60L);

        when(policyRepository.countByStatus("Cancelled"))
                .thenReturn(40L);

        List<Object[]> premiumResults = new ArrayList<>();

        premiumResults.add(new Object[]{
                "Property", new BigDecimal("500000.00")
        });

        premiumResults.add(new Object[]{
                "Casualty", new BigDecimal("300000.00")
        });

        premiumResults.add(new Object[]{
                "A&H", new BigDecimal("200000.00")
        });

        premiumResults.add(new Object[]{
                "Marine", new BigDecimal("400000.00")
        });

        when(policyRepository.getPremiumTotalsByLineOfBusiness())
                .thenReturn(premiumResults);

        when(policyRepository.countByExpiryDateBetween(
                any(LocalDate.class),
                any(LocalDate.class)
        )).thenReturn(10L);

        PolicySummary summary =
                policyService.getPolicySummary();

        assertEquals(250L, summary.getTotalPolicies());

        assertEquals(
                100L,
                summary.getCountsByStatus().get("Active")
        );

        assertEquals(
                50L,
                summary.getCountsByStatus().get("Expired")
        );

        assertEquals(
                60L,
                summary.getCountsByStatus().get("Pending")
        );

        assertEquals(
                40L,
                summary.getCountsByStatus().get("Cancelled")
        );

        assertEquals(
                500000.0,
                summary.getPremiumByLineOfBusiness().get("Property")
        );

        assertEquals(
                300000.0,
                summary.getPremiumByLineOfBusiness().get("Casualty")
        );

        assertEquals(
                200000.0,
                summary.getPremiumByLineOfBusiness().get("A&H")
        );

        assertEquals(
                400000.0,
                summary.getPremiumByLineOfBusiness().get("Marine")
        );

        assertEquals(10L, summary.getExpiringSoonCount());
    }
}