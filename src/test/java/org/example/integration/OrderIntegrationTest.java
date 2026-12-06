package org.example.integration;

import org.example.domain.Car;
import org.example.domain.Client;
import org.example.domain.RepairOrder;
import org.example.domain.WorkItem;
import org.example.repository.CarRepository;
import org.example.repository.ClientRepository;
import org.example.service.RepairOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
@Transactional // Повертаємо @Transactional, як вимагається архітектурно для тестів репозиторіїв/сервісів
class OrderIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired private RepairOrderService orderService;
    @Autowired private ClientRepository clientRepository;
    @Autowired private CarRepository carRepository;

    @BeforeEach
    void setup() {
        // Використовуємо стабільні дані для кожного тестового прогону всередині транзакції
        Client client = new Client("INT-C1", "Клієнт", "123");
        clientRepository.save(client);
        Car car = new Car("INT-VIN1", "Mazda", "3", 2020, client);
        carRepository.save(car);
    }

    @Test
    void shouldRollbackTransactionOnBatchAddFailure() {
        // Arrange
        Car car = carRepository.findById("INT-VIN1").orElseThrow();
        orderService.createOrder("INT-ORD1", car);

        WorkItem validWork = new WorkItem("Діагностика", BigDecimal.ZERO, new BigDecimal("500"));

        // Act & Assert: перевіряємо, що пакетне додавання з невалідним елементом
        // викидає виключення і запускає механізм відкату транзакції
        assertThrows(Exception.class, () -> {
            // Невалідна робота (наприклад, з порожнім описом або нульовою/некоректною ціною,
            // залежно від того, що валідує твій сервіс пакетного додавання)
            WorkItem invalidWork = new WorkItem("", BigDecimal.ZERO, BigDecimal.ZERO);
            orderService.addWorksToOrderBatch("INT-ORD1", List.of(validWork, invalidWork));
        });

        // Перевіряємо через метод сервісу або репозиторій, що замовлення порожнє (транзакція відкотилась)
        RepairOrder fetchedOrder = orderService.getOrderOrThrow("INT-ORD1");
        assertTrue(fetchedOrder.getWorks().isEmpty(), "Роботи не повинні бути збережені через відкат транзакції");
    }
}