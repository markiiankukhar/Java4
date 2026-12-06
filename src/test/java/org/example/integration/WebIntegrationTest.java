package org.example.integration;

import org.example.domain.Car;
import org.example.domain.Client;
import org.example.domain.OrderStatus;
import org.example.domain.RepairOrder;
import org.example.repository.CarRepository;
import org.example.repository.ClientRepository;
import org.example.service.RepairOrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional // Додано для відкату транзакцій після кожного тесту
class WebIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private RepairOrderService orderService;
    @Autowired private ClientRepository clientRepository;
    @Autowired private CarRepository carRepository;

    @BeforeEach
    void setup() {
        Client client = new Client("WEB-C1", "Клієнт", "123");
        clientRepository.save(client);
        Car car = new Car("WEB-VIN1", "Mazda", "3", 2020, client);
        carRepository.save(car);
        orderService.createOrder("WEB-ORD1", car);
    }

    @Test
    void shouldFailToApproveEmptyOrderAndKeepStateCreated() throws Exception {
        // Намагаємося погодити порожнє замовлення через веб-шар (очікуємо 422 Unprocessable Content)
        mockMvc.perform(post("/api/orders/WEB-ORD1/approve"))
                .andExpect(status().isUnprocessableEntity());

        // Перевіряємо, що стан бази не змінився (замовлення залишилося в статусі CREATED)
        RepairOrder fetchedOrder = orderService.getOrderOrThrow("WEB-ORD1");
        assertEquals(OrderStatus.CREATED, fetchedOrder.getStatus());
    }
}