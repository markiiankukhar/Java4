package org.example.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateMechanicRequest(
        @NotBlank(message = "ID механіка не може бути порожнім") String id,
        @NotBlank(message = "Ім'я механіка не може бути порожнім") String name,
        @NotBlank(message = "Спеціалізація не може бути порожньою") String specialization
) {}

