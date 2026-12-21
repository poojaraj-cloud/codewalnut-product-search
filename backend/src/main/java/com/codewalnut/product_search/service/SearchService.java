package com.codewalnut.product_search.service;

import com.codewalnut.product_search.model.Category;
import com.codewalnut.product_search.model.Product;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class SearchService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 20;

    private final MongoTemplate mongoTemplate;

    public SearchService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public SearchResult search(String q, String category, int page, int size) {
        String normalizedQuery = normalizeQuery(q);
        Category validatedCategory = validateCategory(category);

        int validatedPage = validatePage(page);
        int validatedSize = validateSize(size);

        Criteria criteria = Criteria.where("active").is(true);

        if (!normalizedQuery.isBlank()) {
            criteria.and("nameKey").regex(buildLiteralPrefixRegex(normalizedQuery));
        }

        if (validatedCategory != null) {
            criteria.and("category").is(validatedCategory);
        }

        Query countQuery = new Query(criteria);
        long total = mongoTemplate.count(countQuery, Product.class);

        Query searchQuery = new Query(criteria)
                .with(Sort.by(
                        Sort.Order.asc("nameKey"),
                        Sort.Order.asc("_id")
                ))
                .skip((long) validatedPage * validatedSize)
                .limit(validatedSize);

        List<Product> items = mongoTemplate.find(searchQuery, Product.class);
        long totalPages = total == 0 ? 0 : (total + validatedSize - 1) / validatedSize;

        return new SearchResult(items, validatedPage, validatedSize, total, totalPages);
    }

    public SearchResult search(String q, String category, Integer page, Integer size) {
        int effectivePage = page == null ? DEFAULT_PAGE : page;
        int effectiveSize = size == null ? DEFAULT_SIZE : size;
        return search(q, category, effectivePage, effectiveSize);
    }

    public SearchResult search(String q, String category) {
        return search(q, category, DEFAULT_PAGE, DEFAULT_SIZE);
    }

    public SearchResult search(String q) {
        return search(q, null, DEFAULT_PAGE, DEFAULT_SIZE);
    }

    public static String normalizeQuery(String q) {
        if (q == null) {
            return "";
        }

        String normalized = q.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 80) {
            throw new IllegalArgumentException("q must not exceed 80 characters");
        }
        return normalized;
    }

    public static Category validateCategory(String category) {
        if (category == null) {
            return null;
        }

        String trimmedCategory = category.trim();
        if (trimmedCategory.isEmpty()) {
            return null;
        }

        try {
            return Category.valueOf(trimmedCategory);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid category: " + trimmedCategory);
        }
    }

    public static int validatePage(int page) {
        if (page < 0 || page > 1000) {
            throw new IllegalArgumentException("page must be between 0 and 1000");
        }
        return page;
    }

    public static int validateSize(int size) {
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("size must be between 1 and 100");
        }
        return size;
    }

    public static String escapeLiteralRegex(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if ("\\.^$|?*+()[]{}".indexOf(character) >= 0) {
                escaped.append('\\');
            }
            escaped.append(character);
        }
        return escaped.toString();
    }

    public static String buildLiteralPrefixRegex(String normalizedQuery) {
        return "^" + escapeLiteralRegex(normalizedQuery);
    }
}
