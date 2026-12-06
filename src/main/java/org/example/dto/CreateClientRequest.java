package org.example.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateClientRequest(
        @NotBlank(message = "ID клієнта не може бути порожнім") String id,
        @NotBlank(message = "Ім'я клієнта не може бути порожнім") String name,
        @NotBlank(message = "Телефон не може бути порожнім") String phone
) {}

