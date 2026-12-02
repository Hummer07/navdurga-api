package com.navdurga.billing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BillRequest(
        LocalDate date,
        @Size(max = 150) String customerName,
        @Pattern(regexp = "^$|^\\d{10}$", message = "must be 10 digits") String mobile,
        @Size(max = 300) String address,
        @Size(max = 30) String paymentMode,
        @NotEmpty @Valid List<BillItemRequest> items,
        @PositiveOrZero BigDecimal discount) {
}
