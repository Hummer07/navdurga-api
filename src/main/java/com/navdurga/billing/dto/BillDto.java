package com.navdurga.billing.dto;

import com.navdurga.billing.entity.Bill;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record BillDto(
        Long id,
        String billNo,
        LocalDate date,
        String customerName,
        String mobile,
        String address,
        String paymentMode,
        List<BillItemDto> items,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal grandTotal,
        String status,
        Instant createdAt) {

    public static BillDto from(Bill b) {
        return new BillDto(
                b.getId(),
                b.getBillNo(),
                b.getBillDate(),
                b.getCustomerName(),
                b.getMobile(),
                b.getAddress(),
                b.getPaymentMode(),
                b.getItems().stream().map(BillItemDto::from).toList(),
                b.getSubtotal(),
                b.getDiscount(),
                b.getGrandTotal(),
                b.getStatus().name(),
                b.getCreatedAt());
    }
}
