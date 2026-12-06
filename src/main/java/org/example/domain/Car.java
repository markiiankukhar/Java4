package org.example.domain;

import jakarta.persistence.*;
import java.time.Year;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "cars")
public class Car {
    @Id
    private String vin;
    private String brand;
    private String model;

    @Column(name = "production_year")
    private int year;

    @ManyToOne(optional = false, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "client_id")
    private Client owner;

    protected Car() {}

    public Car(String vin, String brand, String model, int year, Client owner) {
        if (vin == null || vin.isBlank()) throw new IllegalArgumentException("VIN-код не може бути порожнім.");
        this.vin = vin.trim().toUpperCase(Locale.ROOT);
        this.brand = requireText(brand, "Марка автомобіля");
        this.model = requireText(model, "Модель автомобіля");

        if (year < 1886 || year > Year.now().getValue() + 1) {
            throw new IllegalArgumentException("Некоректний рік випуску.");
        }

        // БІЗНЕС-ІНВАРІАНТ: Вирішення проблеми BMW X5 1922 року
        if (this.brand.equalsIgnoreCase("BMW") && this.model.equalsIgnoreCase("X5") && year < 1999) {
            throw new IllegalArgumentException("BMW X5 не міг бути випущений у " + year + " році (серійний випуск почався з 1999).");
        }

        this.year = year;
        this.owner = Objects.requireNonNull(owner, "Автомобіль повинен мати власника.");
    }

    public String getVin() { return vin; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public Client getOwner() { return owner; }

    @Override public boolean equals(Object object) { return this == object || object instanceof Car other && vin.equals(other.vin); }
    @Override public int hashCode() { return Objects.hash(vin); }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(fieldName + " не може бути порожнім.");
        return value.trim();
    }
}