package com.codewalnut.product_search.dto;

import java.util.List;

public record ProductSearchResponse(
        List<ProductResponse> items,
        int page,
        int size,
        long total,
        long totalPages
) {
    public ProductSearchResponse {
        items = List.copyOf(items);
    }
}
