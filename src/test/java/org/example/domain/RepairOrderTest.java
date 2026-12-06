package org.example.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тестування доменної моделі RepairOrder")
class RepairOrderTest {

    private Car car;
    private Mechanic mechanic;

    @BeforeEach
    void setUp() {
        Client client = new Client("C-1", "Петро", "+380991112233");
        car = new Car("VIN123", "Audi", "A6", 2019, client);
        mechanic = new Mechanic("M-1", "Іван", "Моторист");
    }

    @Test
    @DisplayName("Given нове замовлення When проходить повний цикл Then успішно завершується")
    void shouldCompleteOrderSuccessfully() {
        // Given
        RepairOrder order = new RepairOrder("ORD-1", car);
        WorkItem work = new WorkItem("Заміна фільтра", new BigDecimal("100"), new BigDecimal("200"));

        // When
        order.addWork(work);
        order.diagnose();
        order.approve();
        order.assignMechanic(mechanic);
        order.startProgress();
        work.markAsCompleted();

        // Передаємо фінальну ціну, як цього тепер вимагає метод
        order.complete(new BigDecimal("300"));

        // Then
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertFalse(mechanic.isBusy(), "Механік повинен вивільнитися після завершення");
        assertEquals(new BigDecimal("300"), order.getCommercialPrice()); // Перевіряємо збереження ціни
    }

    @Test
    @DisplayName("Given замовлення в статусі CREATED When спроба прямого завершення Then викидається IllegalStateException")
    void shouldThrowExceptionWhenDirectCompletion() {
        // Given
        RepairOrder order = new RepairOrder("ORD-1", car);

        // When & Then (тут також передаємо будь-яку ціну для тесту)
        assertThrows(IllegalStateException.class, () -> order.complete(BigDecimal.ZERO));
    }
}