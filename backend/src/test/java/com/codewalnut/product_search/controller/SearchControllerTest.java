package com.codewalnut.product_search.controller;

import com.codewalnut.product_search.model.Category;
import com.codewalnut.product_search.model.Product;
import com.codewalnut.product_search.service.SearchResult;
import com.codewalnut.product_search.service.SearchService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SearchControllerTest {

    private SearchService searchService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        searchService = mock(SearchService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new SearchController(searchService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @AfterEach
    void resetMocks() {
        reset(searchService);
    }

    @Test
    void returnsSuccessfulSearchWithPublicFieldsOnly() throws Exception {
        Product product = new Product("FIX-001", "Alpha Drill", "alpha drill",
                Category.TOOLS, 10000, true);
        when(searchService.search("alpha", "", 0, 2))
                .thenReturn(new SearchResult(List.of(product), 0, 2, 1, 1));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[0].name").value("Alpha Drill"))
                .andExpect(jsonPath("$.items[0].category").value("TOOLS"))
                .andExpect(jsonPath("$.items[0].priceCents").value(10000))
                .andExpect(jsonPath("$.items[0].nameKey").doesNotExist())
                .andExpect(jsonPath("$.items[0].active").doesNotExist())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void passesDefaultQueryParametersToService() throws Exception {
        when(searchService.search("", "", 0, 20))
                .thenReturn(new SearchResult(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/products/search"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));

        verify(searchService).search("", "", 0, 20);
    }

    @Test
    void passesCategoryFilterToService() throws Exception {
        when(searchService.search("", "TOOLS", 0, 20))
                .thenReturn(new SearchResult(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/products/search").param("category", "TOOLS"))
                .andExpect(status().isOk());

        verify(searchService).search("", "TOOLS", 0, 20);
    }

    @Test
    void invalidCategoryReturnsBadRequest() throws Exception {
        when(searchService.search("", "tools", 0, 20))
                .thenThrow(new IllegalArgumentException("Invalid category: tools"));

        mockMvc.perform(get("/api/products/search").param("category", "tools"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid category: tools"));
    }

    @Test
    void negativePageReturnsBadRequest() throws Exception {
        when(searchService.search("", "", -1, 20))
                .thenThrow(new IllegalArgumentException("page must be between 0 and 1000"));

        mockMvc.perform(get("/api/products/search").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void invalidSizeReturnsBadRequest() throws Exception {
        when(searchService.search("", "", 0, 101))
                .thenThrow(new IllegalArgumentException("size must be between 1 and 100"));

        mockMvc.perform(get("/api/products/search").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("size must be between 1 and 100"));
    }

    @Test
    void nonnumericPageReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/products/search").param("page", "first"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Query parameter 'page' has an invalid value"));
    }

    @Test
    void queryLongerThan80CharactersReturnsBadRequest() throws Exception {
        String tooLong = "a".repeat(81);
        when(searchService.search(tooLong, "", 0, 20))
                .thenThrow(new IllegalArgumentException("q must not exceed 80 characters"));

        mockMvc.perform(get("/api/products/search").param("q", tooLong))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("q must not exceed 80 characters"));
    }

    @Test
    void returnsValidMetadataForEmptyResult() throws Exception {
        when(searchService.search("absent", "", 0, 20))
                .thenReturn(new SearchResult(List.of(), 0, 20, 0, 0));

        mockMvc.perform(get("/api/products/search").param("q", "absent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }
}
