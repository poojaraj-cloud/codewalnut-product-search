package com.codewalnut.product_search.controller;

import com.codewalnut.product_search.dto.ProductResponse;
import com.codewalnut.product_search.dto.ProductSearchResponse;
import com.codewalnut.product_search.service.SearchResult;
import com.codewalnut.product_search.service.SearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search")
    public ProductSearchResponse search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        SearchResult result = searchService.search(q, category, page, size);
        return new ProductSearchResponse(
                result.getItems().stream()
                        .map(product -> new ProductResponse(
                                product.getId(),
                                product.getName(),
                                product.getCategory(),
                                product.getPriceCents()
                        ))
                        .toList(),
                result.getPage(),
                result.getSize(),
                result.getTotal(),
                result.getTotalPages()
        );
    }
}
