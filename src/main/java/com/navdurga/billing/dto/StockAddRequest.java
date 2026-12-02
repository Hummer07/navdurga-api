package com.navdurga.billing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record StockAddRequest(@NotNull @Positive BigDecimal qty, @Size(max = 200) String note) {
}
