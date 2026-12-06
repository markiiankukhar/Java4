package org.example.repository;

import org.example.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("Тестування JPA Репозиторію")
class RepairOrderRepositoryTest {

    @Autowired
    private RepairOrderRepository repository;

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

    private Car car;
    private String uniqueId;

    @BeforeEach
    void setUp() {
        // Генеруємо унікальний суфікс на основі поточного часу, щоб уникнути дублікатів у БД
        uniqueId = String.valueOf(System.currentTimeMillis());

        Client client = new Client("C-" + uniqueId, "Петро", "+380991112233");
        car = new Car("VIN-" + uniqueId, "Audi", "A6", 2019, client);

        entityManager.persist(client);
        entityManager.persist(car);
        entityManager.flush();
    }

    @Test
    @DisplayName("Given нове замовлення When save() Then замовлення знаходиться за ID")
    void shouldSaveAndFindOrder() {
        // Given
        RepairOrder order = new RepairOrder("ORD-" + uniqueId, car);

        // When
        repository.save(order);
        Optional<RepairOrder> found = repository.findById("ORD-" + uniqueId);

        // Then
        assertTrue(found.isPresent());
        assertEquals("ORD-" + uniqueId, found.get().getId());
    }
}