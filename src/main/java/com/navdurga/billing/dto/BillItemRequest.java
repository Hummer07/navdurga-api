package com.navdurga.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** productId is null for a custom item (stock is not tracked for it). */
public record BillItemRequest(
        Long productId,
        @Size(max = 80) String category,
        @NotBlank @Size(max = 200) String description,
        @NotNull @Positive BigDecimal qty,
        @NotNull @PositiveOrZero BigDecimal rate) {
}
