package com.codewalnut.product_search.service;

import com.codewalnut.product_search.model.Category;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SearchServiceTest {

    @Test
    void normalizesAndTrimsQuery() {
        assertEquals("alpha drill", SearchService.normalizeQuery("  ALPHA DRILL  "));
        assertEquals("", SearchService.normalizeQuery("   "));
        assertEquals("", SearchService.normalizeQuery(null));
    }

    @Test
    void usesLocaleRootForLowercase() {
        assertEquals("i item", SearchService.normalizeQuery("I ITEM"));
        assertEquals("i", SearchService.normalizeQuery("I"));
    }

    @Test
    void acceptsExactly80Characters() {
        assertEquals("a".repeat(80), SearchService.normalizeQuery("a".repeat(80)));
    }

    @Test
    void rejects81CharactersAfterTrimming() {
        assertThrows(IllegalArgumentException.class,
                () -> SearchService.normalizeQuery("  " + "a".repeat(81) + "  "));
    }

    @Test
    void acceptsValidCategories() {
        assertEquals(Category.TOOLS, SearchService.validateCategory("TOOLS"));
        assertEquals(Category.OFFICE, SearchService.validateCategory(" OFFICE "));
        assertEquals(Category.ELECTRONICS, SearchService.validateCategory("ELECTRONICS"));
        assertNull(SearchService.validateCategory(""));
        assertNull(SearchService.validateCategory("   "));
        assertNull(SearchService.validateCategory(null));
    }

    @Test
    void rejectsInvalidAndLowercaseCategories() {
        assertThrows(IllegalArgumentException.class,
                () -> SearchService.validateCategory("TO"));
        assertThrows(IllegalArgumentException.class,
                () -> SearchService.validateCategory("tools"));
    }

    @Test
    void validatesPageBoundaries() {
        assertEquals(0, SearchService.validatePage(0));
        assertEquals(1000, SearchService.validatePage(1000));
        assertThrows(IllegalArgumentException.class, () -> SearchService.validatePage(-1));
        assertThrows(IllegalArgumentException.class, () -> SearchService.validatePage(1001));
    }

    @Test
    void validatesSizeBoundaries() {
        assertEquals(1, SearchService.validateSize(1));
        assertEquals(100, SearchService.validateSize(100));
        assertThrows(IllegalArgumentException.class, () -> SearchService.validateSize(0));
        assertThrows(IllegalArgumentException.class, () -> SearchService.validateSize(101));
    }

    @Test
    void escapesRegexMetacharactersLiterally() {
        assertEquals("a\\+b", SearchService.escapeLiteralRegex("a+b"));
        assertEquals("\\.\\*", SearchService.escapeLiteralRegex(".*"));
        assertEquals("^a\\+b", SearchService.buildLiteralPrefixRegex("a+b"));
        assertEquals("^\\.\\*", SearchService.buildLiteralPrefixRegex(".*"));
    }
}
