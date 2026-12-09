package com.project.Insurance.Dto;

import java.math.BigDecimal;

public record MonthlyReportEntry(
        String month,
        long newCustomers,
        long newPolicies,
        long claimsSubmitted,
        BigDecimal premiumCollected
) {
}