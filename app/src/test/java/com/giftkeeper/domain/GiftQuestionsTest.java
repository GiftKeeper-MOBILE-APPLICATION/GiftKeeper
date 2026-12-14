package com.giftkeeper.domain;

import org.junit.Test;
import static org.junit.Assert.*;

public class GiftQuestionsTest {
    @Test public void answersMothersDayWithoutAContactOrCatalogSelection() {
        String answer = GiftQuestions.answer("有没有什么礼物适合在母亲节送给母亲？");
        assertTrue(answer.contains("妈妈"));
        assertTrue(answer.contains("护手霜"));
        assertTrue(answer.contains("照片书"));
        assertTrue(answer.contains("手写卡片"));
    }

    @Test public void offersDifferentOptionsForASmallBudget() {
        String answer = GiftQuestions.answer("母亲节预算30元送妈妈什么？");
        assertTrue(answer.contains("手写卡片"));
        assertFalse(answer.contains("保温杯"));
    }

    @Test public void asksForDetailsWhenNoKnownContextMatches() {
        String answer = GiftQuestions.answer("想买一件礼物");
        assertTrue(answer.contains("收礼人"));
        assertTrue(answer.contains("预算"));
    }
}
