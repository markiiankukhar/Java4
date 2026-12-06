package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CreateWorkItemRequest(
        @NotBlank(message = "Опис роботи не може бути порожнім")
        String description,

        @NotNull(message = "Вартість запчастин обов'язкова")
        @PositiveOrZero(message = "Вартість запчастин не може бути від'ємною")
        BigDecimal partsCost,

        @NotNull(message = "Вартість робіт обов'язкова")
        @PositiveOrZero(message = "Вартість робіт не може бути від'ємною")
        BigDecimal laborCost
) {}