package com.navdurga.billing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StockSetRequest(@NotNull @PositiveOrZero BigDecimal stockQty, @Size(max = 200) String note) {
}
