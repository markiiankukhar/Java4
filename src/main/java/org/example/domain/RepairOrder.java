package org.example.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "repair_orders")
public class RepairOrder {

    @Id
    private String id;

    @ManyToOne(optional = false, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "car_vin")
    private Car car;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<WorkItem> works = new ArrayList<>();

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "mechanic_id")
    private Mechanic mechanic;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.CREATED;

    @Column(name = "commercial_price")
    private BigDecimal commercialPrice;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected RepairOrder() {}

    public RepairOrder(String id, Car car) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID замовлення не може бути порожнім.");
        this.id = id.trim();
        this.car = Objects.requireNonNull(car, "Замовлення повинно містити автомобіль.");
    }

    public List<WorkItem> getWorks() { return Collections.unmodifiableList(works); }

    public void addWork(WorkItem work) {
        ensureModifiable();
        requireStatus(OrderStatus.CREATED, OrderStatus.DIAGNOSED);
        WorkItem nonNullWork = Objects.requireNonNull(work, "Робота не може бути null.");
        nonNullWork.attachTo(this);
        works.add(nonNullWork);
    }

    public void diagnose() {
        ensureModifiable();
        requireStatus(OrderStatus.CREATED);
        status = OrderStatus.DIAGNOSED;
    }

    public void approve() {
        ensureModifiable();
        requireStatus(OrderStatus.DIAGNOSED);
        if (works.isEmpty()) throw new IllegalStateException("Неможливо погодити замовлення без жодної роботи.");
        status = OrderStatus.APPROVED;
    }

    public void assignMechanic(Mechanic newMechanic) {
        ensureModifiable();
        requireStatus(OrderStatus.APPROVED);
        if (mechanic != null) throw new IllegalStateException("Механіка вже призначено.");
        if (newMechanic == null) throw new IllegalArgumentException("Механік не вказаний.");

        // Перевіряємо обчислювальний прапорець зайнятості
        if (newMechanic.isBusy()) {
            throw new IllegalStateException("Механік " + newMechanic.getName() + " уже зайнятий іншим замовленням.");
        }

        this.mechanic = newMechanic;
        newMechanic.getOrders().add(this); // Синхронізуємо зв'язок у пам'яті
    }

    public void startProgress() {
        ensureModifiable();
        requireStatus(OrderStatus.APPROVED);
        if (mechanic == null) throw new IllegalStateException("Неможливо розпочати виконання.");
        status = OrderStatus.IN_PROGRESS;
    }

    public void completeWork(WorkItem work) {
        ensureModifiable();
        requireStatus(OrderStatus.IN_PROGRESS);
        if (work == null || !works.contains(work)) throw new IllegalArgumentException("Вказана робота не належить цьому замовленню.");
        if (work.isCompleted()) throw new IllegalStateException("Роботу '" + work.getDescription() + "' уже позначено виконаною.");
        work.markAsCompletedInternal();
    }

    public void complete(BigDecimal calculatedCommercialPrice) {
        ensureModifiable();
        requireStatus(OrderStatus.IN_PROGRESS);
        if (works.stream().anyMatch(work -> !work.isCompleted())) {
            throw new IllegalStateException("Неможливо завершити замовлення: виконано не всі роботи.");
        }
        this.status = OrderStatus.COMPLETED;
        this.commercialPrice = calculatedCommercialPrice;
        this.completedAt = LocalDateTime.now();
    }

    public void cancel() {
        ensureModifiable();
        requireStatus(OrderStatus.CREATED, OrderStatus.DIAGNOSED, OrderStatus.APPROVED);
        this.status = OrderStatus.CANCELLED;
    }

    public BigDecimal calculateBaseTotalCost() {
        return works.stream()
                .map(WorkItem::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getId() { return id; }
    public Car getCar() { return car; }
    public Mechanic getMechanic() { return mechanic; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getCommercialPrice() { return commercialPrice; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    private void ensureModifiable() {
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Завершене або скасоване замовлення є незмінним.");
        }
    }

    private void requireStatus(OrderStatus... permitted) {
        for (OrderStatus permittedStatus : permitted) {
            if (status == permittedStatus) return;
        }
        throw new IllegalStateException("Операція недоступна у статусі " + status + ".");
    }
}