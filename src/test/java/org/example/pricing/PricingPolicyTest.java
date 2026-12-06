package org.example.pricing;

import org.example.domain.Car;
import org.example.domain.Client;
import org.example.domain.RepairOrder;
import org.example.domain.WorkItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Тестування обчислень PricingPolicy")
class PricingPolicyTest {

    private Car car;

    @BeforeEach
    void setUp() {
        Client client = new Client("C-1", "Петро", "+380991112233");
        car = new Car("VIN123", "Audi", "A6", 2019, client);
    }

    @ParameterizedTest(name = "Базова вартість: {0}, Знижка: {1}%, Мін. ціна: {2} -> Комерційна ціна: {3}")
    @CsvSource({
            "2000.00, 10.0, 500.00, 1800.00",
            "1000.00, 50.0, 600.00, 600.00",
            "0.00,    10.0, 500.00, 0.00"
    })
    void testCommercialPriceCalculation(String baseCost, String discount, String minPrice, String expectedPrice) {
        // Given
        PricingPolicy policy = new DefaultPricingPolicy(new BigDecimal(discount), new BigDecimal(minPrice));
        RepairOrder order = new RepairOrder("ORD-1", car);
        if (new BigDecimal(baseCost).compareTo(BigDecimal.ZERO) > 0) {
            order.addWork(new WorkItem("Ремонт", BigDecimal.ZERO, new BigDecimal(baseCost)));
        }

        // When
        BigDecimal result = policy.calculateCommercialPrice(order);

        // Then
        assertEquals(new BigDecimal(expectedPrice), result);
    }
}