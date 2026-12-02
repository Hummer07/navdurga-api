package com.navdurga.billing.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record RateRequest(@NotNull @PositiveOrZero BigDecimal rate) {
}
