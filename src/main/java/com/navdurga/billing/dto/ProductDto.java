package com.navdurga.billing.dto;

import com.navdurga.billing.entity.Product;
import java.math.BigDecimal;

public record ProductDto(
        Long id,
        String name,
        Long categoryId,
        String category,
        BigDecimal rate,
        BigDecimal stockQty,
        BigDecimal minStock,
        boolean lowStock) {

    public static ProductDto from(Product p) {
        return new ProductDto(
                p.getId(),
                p.getName(),
                p.getCategory().getId(),
                p.getCategory().getName(),
                p.getRate(),
                p.getStockQty(),
                p.getMinStock(),
                p.isLowStock());
    }
}
