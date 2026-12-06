package org.example.service;

import org.example.domain.*;
import org.example.pricing.PricingPolicy;
import org.example.repository.RepairOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.exception.ResourceNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class RepairOrderService {
    private final RepairOrderRepository repository;
    private final PricingPolicy pricingPolicy;

    public RepairOrderService(RepairOrderRepository repository, PricingPolicy pricingPolicy) {
        this.repository = Objects.requireNonNull(repository, "Repository не може бути null.");
        this.pricingPolicy = Objects.requireNonNull(pricingPolicy, "PricingPolicy не може бути null.");
    }

    @Transactional
    public RepairOrder createOrder(String orderId, Car car) {
        if (repository.findById(orderId).isPresent()) {
            throw new IllegalArgumentException("Замовлення з ID " + orderId + " вже існує.");
        }
        RepairOrder order = new RepairOrder(orderId, car);
        return repository.save(order);
    }

    @Transactional
    public RepairOrder addWorkToOrder(String orderId, WorkItem workItem) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.addWork(workItem);
        return repository.save(order);
    }

    @Transactional
    public RepairOrder addWorksToOrderBatch(String orderId, List<WorkItem> workItems) {
        RepairOrder order = getOrderOrThrow(orderId);
        Objects.requireNonNull(workItems, "Список робіт не може бути null.");

        workItems.stream().forEach(order::addWork);

        return repository.save(order);
    }

    @Transactional
    public RepairOrder diagnoseOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.diagnose();
        return repository.save(order);
    }

    @Transactional
    public RepairOrder approveOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.approve();
        return repository.save(order);
    }

    @Transactional
    public RepairOrder assignMechanic(String orderId, Mechanic mechanic) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.assignMechanic(mechanic);
        return repository.save(order);
    }

    @Transactional
    public RepairOrder startProgress(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.startProgress();
        return repository.save(order);
    }

    @Transactional
    public RepairOrder completeWork(String orderId, WorkItem workItem) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.completeWork(workItem);
        return repository.save(order);
    }

    @Transactional
    public RepairOrder completeOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        BigDecimal finalPrice = pricingPolicy.calculateCommercialPrice(order);
        order.complete(finalPrice);
        return repository.save(order);
    }

    @Transactional
    public RepairOrder cancelOrder(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        order.cancel();
        return repository.save(order);
    }

    public BigDecimal calculateCommercialPrice(String orderId) {
        RepairOrder order = getOrderOrThrow(orderId);
        return pricingPolicy.calculateCommercialPrice(order);
    }

    public RepairOrder getOrderOrThrow(String orderId) {
        return repository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Замовлення з ID " + orderId + " не знайдено."));
    }

    public List<RepairOrder> getOrdersByStatus(OrderStatus status) {
        return repository.findByStatus(status);
    }
}