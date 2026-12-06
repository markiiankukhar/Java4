package org.example.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mechanics")
public class Mechanic {
    @Id
    private String id;
    private String name;
    private String specialization;

    // Зв'язок із замовленнями для обчислення зайнятості
    @OneToMany(mappedBy = "mechanic", fetch = FetchType.EAGER)
    private List<RepairOrder> orders = new ArrayList<>();

    protected Mechanic() {}

    public Mechanic(String id, String name, String specialization) {
        this.id = requireText(id, "ID механіка");
        this.name = requireText(name, "Ім'я механіка");
        this.specialization = requireText(specialization, "Спеціалізація механіка");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public List<RepairOrder> getOrders() { return orders; }

    // ОБЧИСЛЮВАЛЬНИЙ ПРАПОРЕЦЬ (не зберігається як окреме поле в БД)
    @Transient
    public boolean isBusy() {
        if (orders == null || orders.isEmpty()) return false;
        // Механік зайнятий, якщо має хоча б одне не завершене і не скасоване замовлення
        return orders.stream().anyMatch(order ->
                order.getStatus() == OrderStatus.APPROVED ||
                        order.getStatus() == OrderStatus.IN_PROGRESS);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(fieldName + " не може бути порожнім.");
        return value.trim();
    }
}