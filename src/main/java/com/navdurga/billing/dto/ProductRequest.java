package com.navdurga.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull Long categoryId,
        @NotNull @PositiveOrZero BigDecimal rate,
        @PositiveOrZero BigDecimal openingStock,
        @PositiveOrZero BigDecimal minStock) {
}
