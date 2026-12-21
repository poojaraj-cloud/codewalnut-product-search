package com.codewalnut.product_search.dto;

import com.codewalnut.product_search.model.Category;

public record ProductResponse(String id, String name, Category category, int priceCents) {
}
