package com.project.Insurance.Dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateClaimRequest(

        @NotNull(message = "Policy ID is required")
        Long policyId,

        @NotNull(message = "Claim amount is required")
        @DecimalMin(
                value = "0.01",
                message = "Claim amount must be greater than zero"
        )
        BigDecimal claimAmount,

        @NotBlank(message = "Claim reason is required")
        String reason
) {
}