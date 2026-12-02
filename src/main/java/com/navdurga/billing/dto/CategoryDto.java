package com.navdurga.billing.dto;

import com.navdurga.billing.entity.Category;

public record CategoryDto(Long id, String name) {

    public static CategoryDto from(Category c) {
        return new CategoryDto(c.getId(), c.getName());
    }
}
