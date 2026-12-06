package org.example.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record RepairOrderResponse(
        String id,
        String status,
        String carVin,
        String mechanicId,
        BigDecimal commercialPrice,
        LocalDateTime completedAt,
        List<WorkItemResponse> works
) {}