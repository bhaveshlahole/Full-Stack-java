package com.project.Insurance.Dto;

import java.util.List;

public record CustomerHistoryResponse(
        Long customerId,
        String customerName,
        List<String> history
) {
}