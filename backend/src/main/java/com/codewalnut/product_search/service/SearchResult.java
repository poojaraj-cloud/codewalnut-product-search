package com.codewalnut.product_search.service;

import com.codewalnut.product_search.model.Product;

import java.util.List;

public class SearchResult {

    private final List<Product> items;
    private final int page;
    private final int size;
    private final long total;
    private final long totalPages;

    public SearchResult(List<Product> items, int page, int size, long total, long totalPages) {
        this.items = List.copyOf(items);
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = totalPages;
    }

    public List<Product> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotal() {
        return total;
    }

    public long getTotalPages() {
        return totalPages;
    }
}
