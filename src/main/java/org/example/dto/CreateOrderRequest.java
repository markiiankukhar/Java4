package org.example.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
        @NotBlank(message = "ID замовлення обов'язковий") String id,
        @NotBlank(message = "VIN-код автомобіля обов'язковий") String carVin
) {}