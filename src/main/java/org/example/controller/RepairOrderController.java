package org.example.controller;

import jakarta.validation.Valid;
import org.example.domain.Car;
import org.example.domain.Mechanic;
import org.example.domain.OrderStatus;
import org.example.domain.WorkItem;
import org.example.dto.CreateOrderRequest;
import org.example.dto.CreateWorkItemRequest;
import org.example.dto.RepairOrderResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.mapper.OrderMapper;
import org.example.repository.CarRepository;
import org.example.repository.MechanicRepository;
import org.example.service.RepairOrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class RepairOrderController {

    private final RepairOrderService orderService;
    private final OrderMapper mapper;
    private final CarRepository carRepository;
    private final MechanicRepository mechanicRepository;

    public RepairOrderController(
            RepairOrderService orderService,
            OrderMapper mapper,
            CarRepository carRepository,
            MechanicRepository mechanicRepository) {
        this.orderService = orderService;
        this.mapper = mapper;
        this.carRepository = carRepository;
        this.mechanicRepository = mechanicRepository;
    }

    @PostMapping
    public ResponseEntity<RepairOrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Car car = carRepository.findById(request.carVin())
                .orElseThrow(() -> new ResourceNotFoundException("Автомобіль з VIN " + request.carVin() + " не знайдено"));

        var order = orderService.createOrder(request.id(), car);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(order));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepairOrderResponse> getOrder(@PathVariable String id) {
        var order = orderService.getOrderOrThrow(id);
        return ResponseEntity.ok(mapper.toResponse(order));
    }

    @GetMapping
    public ResponseEntity<List<RepairOrderResponse>> getOrdersByStatus(@RequestParam OrderStatus status) {
        var orders = orderService.getOrdersByStatus(status);
        var response = orders.stream().map(mapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/diagnose")
    public ResponseEntity<Void> diagnoseOrder(@PathVariable String id) {
        orderService.diagnoseOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/works")
    public ResponseEntity<RepairOrderResponse> addWorksBatch(
            @PathVariable String id,
            @Valid @RequestBody List<CreateWorkItemRequest> requests) {

        List<WorkItem> workItems = requests.stream().map(mapper::toEntity).collect(Collectors.toList());
        var updatedOrder = orderService.addWorksToOrderBatch(id, workItems);
        return ResponseEntity.ok(mapper.toResponse(updatedOrder));
    }

    @PostMapping("/{orderId}/works/{workId}/complete")
    public ResponseEntity<Void> markWorkCompleted(@PathVariable String orderId, @PathVariable Long workId) {
        var order = orderService.getOrderOrThrow(orderId);
        WorkItem workToComplete = order.getWorks().stream()
                .filter(w -> w.getId().equals(workId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Роботу з ID " + workId + " не знайдено в замовленні"));

        orderService.completeWork(orderId, workToComplete);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approveOrder(@PathVariable String id) {
        orderService.approveOrder(id);
        return ResponseEntity.noContent().build();
    }

    //ДЛЯ ПРИЗНАЧЕННЯ МЕХАНІКА
    @PostMapping("/{id}/assign-mechanic")
    public ResponseEntity<Void> assignMechanic(@PathVariable String id, @RequestParam String mechanicId) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Механіка з ID " + mechanicId + " не знайдено"));

        orderService.assignMechanic(id, mechanic);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Void> startOrder(@PathVariable String id) {
        orderService.startProgress(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> completeOrder(@PathVariable String id) {
        orderService.completeOrder(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable String id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }
}