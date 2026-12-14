package com.giftkeeper.domain;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import static org.junit.Assert.*;

public class GiftAssistantTest {

    @Test public void catalogIsCompleteAndWellFormed() {
        assertFalse(GiftAssistant.GIFTS.isEmpty());
        for (GiftAssistant.Gift gift : GiftAssistant.GIFTS) {
            assertFalse(gift.title.isEmpty());
            assertFalse(gift.description.isEmpty());
            assertFalse(gift.category.isEmpty());
            assertTrue(gift.budget >= GiftAssistant.BUDGET_LOW && gift.budget <= GiftAssistant.BUDGET_HIGH);
        }
    }

    @Test public void interestTagsDriveRecommendationsToTheTop() {
        List<GiftAssistant.Match> result = GiftAssistant.recommend("", "咖啡", Collections.emptySet());
        assertEquals(2, result.size());
        for (GiftAssistant.Match match : result) {
            assertTrue(Arrays.asList(match.gift.tags).contains("咖啡"));
        }
        assertEquals("猫咪主题马克杯", result.get(0).gift.title);
    }

    @Test public void relationshipFiltersToTheRecipient() {
        List<GiftAssistant.Match> result = GiftAssistant.recommend("恋人", "", Collections.emptySet());
        assertFalse(result.isEmpty());
        for (GiftAssistant.Match match : result) {
            assertTrue(Arrays.asList(match.gift.relationships).contains("恋人"));
        }
        assertTrue(result.get(0).reason.contains("恋人"));
    }

    @Test public void occasionMatchesUpcomingEvents() {
        List<GiftAssistant.Match> result = GiftAssistant.recommend("", "", Set.of("毕业"));
        assertFalse(result.isEmpty());
        for (GiftAssistant.Match match : result) {
            assertTrue(Arrays.asList(match.gift.occasions).contains("毕业"));
        }
    }

    @Test public void emptyProfileFallsBackToTheFullCatalog() {
        List<GiftAssistant.Match> result = GiftAssistant.recommend("", "", Collections.emptySet());
        assertEquals(GiftAssistant.GIFTS.size(), result.size());
        assertEquals(GiftAssistant.GIFTS.size(), GiftAssistant.recommend(null, null, null).size());
    }
}
