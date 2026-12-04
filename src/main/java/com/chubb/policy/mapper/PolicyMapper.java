package com.chubb.policy.mapper;

import java.time.ZoneOffset;

import org.springframework.stereotype.Component;

import com.chubb.policy.entity.PolicyEntity;
import com.chubb.policy.api.generated.model.Policy;
import com.chubb.policy.api.generated.model.PolicyStatus;
import com.chubb.policy.api.generated.model.LineOfBusiness;

@Component
public class PolicyMapper {

    public Policy toResponse(PolicyEntity entity) {

        Policy policy = new Policy();

        policy.setId(entity.getId());
        policy.setPolicyNumber(entity.getPolicyNumber());
        policy.setPolicyholderName(entity.getPolicyholderName());

        policy.setLineOfBusiness(
                LineOfBusiness.fromValue(entity.getLineOfBusiness()));

        policy.setPremiumAmount(entity.getPremiumAmount().doubleValue());
        policy.setCurrency(entity.getCurrency());

        policy.setStatus(
                PolicyStatus.fromValue(entity.getStatus()));

        policy.setEffectiveDate(entity.getEffectiveDate());
        policy.setExpiryDate(entity.getExpiryDate());
        policy.setRegion(entity.getRegion());
        policy.setUnderwriter(entity.getUnderwriter());
        policy.setFlaggedForReview(entity.isFlaggedForReview());

        policy.setCreatedAt(
                entity.getCreatedAt().atOffset(ZoneOffset.UTC));

        policy.setUpdatedAt(
                entity.getUpdatedAt().atOffset(ZoneOffset.UTC));

        return policy;
    }
}