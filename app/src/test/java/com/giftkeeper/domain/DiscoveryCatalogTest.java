package com.giftkeeper.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class DiscoveryCatalogTest {
    @Test public void searchMatchesPlaceholderTitlesAndNormalizesMixedDelimiters() {
        String[] terms = DiscoveryCatalog.keywords(" ，标题、01，标题 ");
        assertArrayEquals(new String[]{"标题", "01"}, terms);
        assertTrue(DiscoveryCatalog.find("mug").matches(terms));
        assertFalse(DiscoveryCatalog.find("tea").matches(terms));
        assertEquals(0, DiscoveryCatalog.keywords("  、， ").length);
    }

    @Test public void existingSavedIdsResolveToPlaceholderContent() {
        DiscoveryCatalog.Post post = DiscoveryCatalog.find("bookmark");
        assertEquals("标题 02", post.title);
        assertEquals("介绍文字 xxxxx", post.details);
        assertTrue(post.tutorial);
        assertFalse(post.matches(DiscoveryCatalog.keywords("干花书签")));
    }
}
