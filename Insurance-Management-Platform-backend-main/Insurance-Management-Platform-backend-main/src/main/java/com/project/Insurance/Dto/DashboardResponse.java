package com.project.Insurance.Dto;

import java.math.BigDecimal;

public record  DashboardResponse(
        long totalCustomers,
        long activePolicies,
        long expiredPolicies,
        long submittedClaims,
        long approvedClaims,
        long rejectedClaims,
        long overduePayments,
        BigDecimal premiumCollected
) {

}
