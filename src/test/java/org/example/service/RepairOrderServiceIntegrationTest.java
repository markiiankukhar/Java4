package org.example.service;

import org.example.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional // Автоматично відкочує всі зміни в БД після кожного тесту (БД залишається чистою)
class RepairOrderServiceIntegrationTest {

    @Autowired
    private RepairOrderService orderService;

    private String testOrderId;

    @BeforeEach
    void setUp() {
        testOrderId = "TEST-ORD-" + System.currentTimeMillis();
        Client client = new Client("TEST-C1", "Іван", "123456789");
        Car car = new Car("VIN-TEST", "BMW", "X5", 2020, client);
        orderService.createOrder(testOrderId, car);
    }

    @Test
    void testBatchAddWorks_Success() {
        // Arrange
        WorkItem work1 = new WorkItem("Діагностика", new BigDecimal("100"), new BigDecimal("200"));
        WorkItem work2 = new WorkItem("Заміна фільтрів", new BigDecimal("300"), new BigDecimal("150"));

        // Act
        orderService.addWorksToOrderBatch(testOrderId, List.of(work1, work2));
        RepairOrder savedOrder = orderService.getOrderOrThrow(testOrderId);

        // Assert
        assertEquals(2, savedOrder.getWorks().size(), "Всі роботи повинні зберегтися в БД");
    }

    @Test
    void testTransactionRollback_WhenExceptionOccurs() {
        // Arrange
        WorkItem validWork = new WorkItem("Дозволена робота", new BigDecimal("100"), new BigDecimal("100"));
        // Додаємо роботу, щоб змінити статус
        orderService.addWorksToOrderBatch(testOrderId, List.of(validWork));
        orderService.diagnoseOrder(testOrderId);
        orderService.approveOrder(testOrderId);

        Mechanic mechanic = new Mechanic("TEST-M1", "Петро", "Слюсар");
        orderService.assignMechanic(testOrderId, mechanic);
        orderService.startProgress(testOrderId);

        // Act & Assert
        // Спроба додати роботи до замовлення, яке вже IN_PROGRESS, має викликати помилку
        WorkItem invalidWork = new WorkItem("Заборонена робота", new BigDecimal("50"), new BigDecimal("50"));

        assertThrows(IllegalStateException.class, () -> {
            orderService.addWorksToOrderBatch(testOrderId, List.of(invalidWork));
        }, "Має викинутися виняток через заборонений статус");

        // Перевіряємо, що транзакція відкотилася і нова робота не збереглася
        RepairOrder orderAfterRollback = orderService.getOrderOrThrow(testOrderId);
        assertEquals(1, orderAfterRollback.getWorks().size(), "Часткові зміни не повинні зберегтися в БД");
    }

    @Test
    void testCompleteOrder_CalculatesPriceAndSetsTime() {
        // Arrange
        WorkItem work = new WorkItem("Ремонт", new BigDecimal("500"), new BigDecimal("500"));
        orderService.addWorksToOrderBatch(testOrderId, List.of(work));
        orderService.diagnoseOrder(testOrderId);
        orderService.approveOrder(testOrderId);
        orderService.assignMechanic(testOrderId, new Mechanic("TEST-M2", "Олег", "Електрик"));
        orderService.startProgress(testOrderId);

        // Виконуємо роботи
        orderService.getOrderOrThrow(testOrderId).getWorks().forEach(w -> orderService.completeWork(testOrderId, w));

        // Act
        RepairOrder completedOrder = orderService.completeOrder(testOrderId);

        // Assert
        assertEquals(OrderStatus.COMPLETED, completedOrder.getStatus());
        assertNotNull(completedOrder.getCommercialPrice(), "Комерційна ціна має бути розрахована");
        assertNotNull(completedOrder.getCompletedAt(), "Час завершення має бути зафіксовано");
    }
}