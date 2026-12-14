package com.giftkeeper.domain;

import java.util.Set;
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
        assertEquals(DiscoveryCatalog.ProductCategory.STATIONERY, bookmark.productCategory);
        assertTrue(bookmark.audience.length > 0);

        DiscoveryCatalog.Post mug = DiscoveryCatalog.find("mug");
        assertFalse(mug.tutorial);
        assertTrue(mug.matches(DiscoveryCatalog.keywords("马克杯")));
        assertTrue(bookmark.matches(DiscoveryCatalog.keywords("书签")));
        assertTrue(DiscoveryCatalog.find("frame").matches(DiscoveryCatalog.keywords("干花")));

        for (DiscoveryCatalog.Post post : DiscoveryCatalog.POSTS) {
            assertFalse(post.title.isEmpty());
            assertFalse(post.details.isEmpty());
            assertNotNull(post.productCategory);
            assertTrue(post.audience.length > 0);
            assertTrue(post.minimumPrice > 0);
            assertTrue(post.maximumPrice >= post.minimumPrice);
        }
    }

    @Test public void filterMatchesSelectedOccasionsAndProductTags() {
        DiscoveryCatalog.Post mug = DiscoveryCatalog.find("mug");
        assertTrue(mug.hasAnyTag(Set.of()));
        assertTrue(mug.hasAnyTag(Set.of("生日")));
        assertTrue(mug.hasAnyTag(Set.of("生活用品", "毕业")));
        assertFalse(mug.hasAnyTag(Set.of("杯子", "毕业")));
        assertTrue(mug.matches(DiscoveryCatalog.keywords("杯子")));
        assertTrue(mug.matches(DiscoveryCatalog.keywords("生活用品")));
        assertTrue(DiscoveryCatalog.find("bookmark").hasAnyTag(Set.of("文具")));
        assertTrue(DiscoveryCatalog.find("journal").hasAnyTag(Set.of("文具")));
    }

    @Test public void detailsShowOnlyTheCategoryAndUsefulUsageTags() {
        assertArrayEquals(new String[]{"生活用品", "办公学习"},
                DiscoveryCatalog.find("mug").detailTags());
        assertArrayEquals(new String[]{"服饰配件", "日常穿搭"},
                DiscoveryCatalog.find("bracelet").detailTags());
        assertArrayEquals(new String[]{"文具", "办公学习", "随身携带"},
                DiscoveryCatalog.find("journal").detailTags());
        assertTrue(DiscoveryCatalog.find("mug").matches(DiscoveryCatalog.keywords("办公学习")));
        assertTrue(DiscoveryCatalog.find("bracelet").matches(DiscoveryCatalog.keywords("日常穿搭")));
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
