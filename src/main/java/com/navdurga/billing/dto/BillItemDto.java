package com.navdurga.billing.dto;

import com.navdurga.billing.entity.BillItem;
import java.math.BigDecimal;

public record BillItemDto(
        Long productId,
        String category,
        String description,
        BigDecimal qty,
        BigDecimal rate,
        BigDecimal amount) {

    public static BillItemDto from(BillItem i) {
        return new BillItemDto(i.getProductId(), i.getCategory(), i.getDescription(), i.getQty(), i.getRate(),
                i.getAmount());
    }
}
