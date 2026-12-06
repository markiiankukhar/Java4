package org.example.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "clients")
public class Client {
    @Id
    private String id;
    private String name;
    private String phone;

    protected Client() {} // Вимога JPA

    public Client(String id, String name, String phone) {
        this.id = requireText(id, "ID клієнта");
        this.name = requireText(name, "Ім'я клієнта");
        this.phone = requireText(phone, "Телефон клієнта");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    @Override
    public boolean equals(Object object) {
        return this == object || object instanceof Client other && id.equals(other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(fieldName + " не може бути порожнім.");
        return value.trim();
    }
}