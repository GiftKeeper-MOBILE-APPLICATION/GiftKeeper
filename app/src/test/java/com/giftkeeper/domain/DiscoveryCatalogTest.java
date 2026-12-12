package com.giftkeeper.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class DiscoveryCatalogTest {
    @Test public void searchMatchesTitlesTagsAndNormalizesMixedDelimiters() {
        String[] terms = DiscoveryCatalog.keywords(" 杯子、办公室，平价 ");
        assertEquals(3, terms.length);
        assertTrue(DiscoveryCatalog.find("mug").matches(terms));
        assertFalse(DiscoveryCatalog.find("bookmark").matches(terms));
        assertEquals(0, DiscoveryCatalog.keywords("  、， ").length);
    }

    @Test public void catalogPostsCarryRealContentAndFlags() {
        DiscoveryCatalog.Post bookmark = DiscoveryCatalog.find("bookmark");
        assertEquals("金属压花书签", bookmark.title);
        assertTrue(bookmark.tutorial);
        assertTrue(bookmark.tags.length > 0);
        assertTrue(bookmark.audience.length > 0);

        DiscoveryCatalog.Post mug = DiscoveryCatalog.find("mug");
        assertFalse(mug.tutorial);
        assertTrue(mug.matches(DiscoveryCatalog.keywords("马克杯")));
        assertTrue(bookmark.matches(DiscoveryCatalog.keywords("书签")));
        assertTrue(DiscoveryCatalog.find("frame").matches(DiscoveryCatalog.keywords("干花")));

        for (DiscoveryCatalog.Post post : DiscoveryCatalog.POSTS) {
            assertFalse(post.title.isEmpty());
            assertFalse(post.details.isEmpty());
            assertTrue(post.tags.length > 0);
            assertTrue(post.audience.length > 0);
        }
    }

    @Test public void mbtiTraitsMapKnownTypesAndIgnoresUnknown() {
        String[] enfp = DiscoveryCatalog.mbtiTraits("enfp");
        assertTrue(enfp.length > 0);
        boolean hasLively = false;
        for (String t : enfp) if (t.equals("活泼")) hasLively = true;
        assertTrue(hasLively);
        String[] upper = DiscoveryCatalog.mbtiTraits("INTJ");
        boolean hasQuiet = false;
        for (String t : upper) if (t.equals("安静")) hasQuiet = true;
        assertTrue(hasQuiet);
        assertEquals(0, DiscoveryCatalog.mbtiTraits("XXXX").length);
        assertEquals(0, DiscoveryCatalog.mbtiTraits(null).length);
    }
}
