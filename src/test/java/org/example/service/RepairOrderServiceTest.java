package org.example.service;

import org.example.domain.Car;
import org.example.domain.Client;
import org.example.domain.RepairOrder;
import org.example.pricing.PricingPolicy;
import org.example.repository.RepairOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Тестування Сервісного Рівня з Mockito")
class RepairOrderServiceTest {

    @Mock
    private RepairOrderRepository repository;

    @Mock
    private PricingPolicy pricingPolicy;

    private RepairOrderService service;
    private Car car;

    @BeforeEach
    void setUp() {
        service = new RepairOrderService(repository, pricingPolicy);
        Client client = new Client("C-1", "Петро", "+380991112233");
        car = new Car("VIN123", "Audi", "A6", 2019, client);
    }

    @Test
    @DisplayName("Given валідне замовлення When calculateCommercialPrice Then викликається політика і повертається ціна")
    void shouldCalculatePriceViaPolicy() {
        // Given
        RepairOrder order = new RepairOrder("ORD-1", car);
        when(repository.findById("ORD-1")).thenReturn(Optional.of(order));
        when(pricingPolicy.calculateCommercialPrice(order)).thenReturn(new BigDecimal("1500.00"));

        // When
        BigDecimal price = service.calculateCommercialPrice("ORD-1");

        // Then
        assertEquals(new BigDecimal("1500.00"), price);
        verify(repository, times(1)).findById("ORD-1");
        verify(pricingPolicy, times(1)).calculateCommercialPrice(order);
    }
}