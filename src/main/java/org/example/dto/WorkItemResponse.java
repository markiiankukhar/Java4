package org.example.dto;

import java.math.BigDecimal;

public record WorkItemResponse(
        Long id,
        String description,
        BigDecimal partsCost,
        BigDecimal laborCost,
        boolean completed
) {}