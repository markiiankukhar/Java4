package org.example.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCarRequest(
        @NotBlank(message = "VIN-код не може бути порожнім") String vin,
        @NotBlank(message = "Марка не може бути порожньою") String brand,
        @NotBlank(message = "Модель не може бути порожньою") String model,
        @NotNull(message = "Рік випуску обов'язковий")
        @Min(value = 1886, message = "Некоректний рік випуску (менше 1886)")
        Integer year,
        @NotBlank(message = "ID власника обов'язковий") String clientId
) {}

