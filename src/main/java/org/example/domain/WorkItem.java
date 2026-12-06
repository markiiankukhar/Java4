package org.example.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "work_items")
public class WorkItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Додали ID для бази даних

    private String description;
    private BigDecimal partsCost;
    private BigDecimal laborCost;
    private boolean completed;

    @ManyToOne
    @JoinColumn(name = "repair_order_id")
    private RepairOrder order;

    protected WorkItem() {}

    public WorkItem(String description, BigDecimal partsCost, BigDecimal laborCost) {
        if (description == null || description.isBlank()) throw new IllegalArgumentException("Опис роботи не може бути порожнім.");
        this.description = description.trim();
        this.partsCost = requireNonNegative(partsCost, "Вартість запчастин");
        this.laborCost = requireNonNegative(laborCost, "Вартість робіт");
    }

    public void markAsCompleted() {
        if (order == null) throw new IllegalStateException("Роботу не додано до замовлення.");
        order.completeWork(this);
    }
    public Long getId() { return id; }
    public String getDescription() { return description; }
    public BigDecimal getPartsCost() { return partsCost; }
    public BigDecimal getLaborCost() { return laborCost; }
    public boolean isCompleted() { return completed; }
    public BigDecimal getTotalCost() { return partsCost.add(laborCost); }

    void attachTo(RepairOrder newOrder) {
        if (order != null) throw new IllegalStateException("Цю роботу вже додано до іншого замовлення.");
        order = newOrder;
    }

    void markAsCompletedInternal() { completed = true; }

    private static BigDecimal requireNonNegative(BigDecimal value, String fieldName) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(fieldName + " має бути числом не меншим за нуль.");
        }
        return value;
    }
}