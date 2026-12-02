package com.navdurga.billing.dto;

import com.navdurga.billing.entity.Bill;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Light version of a bill for list screens (no items, so no extra queries per row). */
public record BillSummaryDto(
        Long id,
        String billNo,
        LocalDate date,
        String customerName,
        String mobile,
        String paymentMode,
        BigDecimal grandTotal,
        String status) {

    public static BillSummaryDto from(Bill b) {
        return new BillSummaryDto(
                b.getId(),
                b.getBillNo(),
                b.getBillDate(),
                b.getCustomerName(),
                b.getMobile(),
                b.getPaymentMode(),
                b.getGrandTotal(),
                b.getStatus().name());
    }
}
