package com.navdurga.billing.dto;

import com.navdurga.billing.entity.StockMovement;
import java.math.BigDecimal;
import java.time.Instant;

public record MovementDto(
        Long id,
        Long productId,
        String productName,
        String type,
        BigDecimal qtyChange,
        String refBillNo,
        String note,
        Instant createdAt) {

    public static MovementDto from(StockMovement m) {
        return new MovementDto(
                m.getId(),
                m.getProductId(),
                m.getProductName(),
                m.getType().name(),
                m.getQtyChange(),
                m.getRefBillNo(),
                m.getNote(),
                m.getCreatedAt());
    }
}
