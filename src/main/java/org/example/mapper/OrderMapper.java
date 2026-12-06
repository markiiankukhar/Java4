package org.example.mapper;

import org.example.domain.RepairOrder;
import org.example.domain.WorkItem;
import org.example.dto.CreateWorkItemRequest;
import org.example.dto.RepairOrderResponse;
import org.example.dto.WorkItemResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public RepairOrderResponse toResponse(RepairOrder order) {
        String carVin = order.getCar() != null ? order.getCar().getVin() : null; // Припускаємо, що у Car є getVin()
        String mechanicId = order.getMechanic() != null ? order.getMechanic().getId() : null; // Припускаємо, що у Mechanic є getId()

        List<WorkItemResponse> workResponses = order.getWorks().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new RepairOrderResponse(
                order.getId(),
                order.getStatus().name(),
                carVin,
                mechanicId,
                order.getCommercialPrice(),
                order.getCompletedAt(),
                workResponses
        );
    }

    public WorkItemResponse toResponse(WorkItem work) {
        return new WorkItemResponse(
                work.getId(), // ID буде доступний після збереження в БД
                work.getDescription(),
                work.getPartsCost(),
                work.getLaborCost(),
                work.isCompleted()
        );
    }

    public WorkItem toEntity(CreateWorkItemRequest request) {
        return new WorkItem(request.description(), request.partsCost(), request.laborCost());
    }
}