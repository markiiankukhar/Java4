package org.example.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarValidationTest {

    @ParameterizedTest
    @ValueSource(ints = { 1800, 1885, 2030, 2100 })
    void shouldThrowExceptionForInvalidProductionYear(int invalidYear) {
        Client client = new Client("C1", "Test", "050");

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            new Car("VIN1", "Audi", "A6", invalidYear, client);
        });

        assertTrue(exception.getMessage().contains("Некоректний рік випуску"));
    }
}