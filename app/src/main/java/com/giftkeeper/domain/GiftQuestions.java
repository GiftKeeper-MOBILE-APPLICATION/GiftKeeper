package com.giftkeeper.domain;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Common gift questions that can be answered on the device. */
public final class GiftQuestions {
    public static final int MAX_QUESTION_LENGTH = 300;
    private static final Pattern BUDGET =
            Pattern.compile("(?:预算[^0-9]{0,6})?([0-9]{1,6})\\s*(?:元|块钱?|以内|左右)");

    private GiftQuestions() {}

    public static String answer(String question) {
        if (hasAny(question, "母亲节", "妈妈", "母亲", "我妈", "送妈")) {
            return forMother(question);
        }
        if (hasAny(question, "父亲节", "爸爸", "父亲", "我爸", "送爸")) {
            return "给父亲送礼，可以从他平时的习惯选起。\n\n"
                    + "经常出门，可以选防漏保温杯。喜欢阅读，可以送一本他感兴趣的书。"
                    + "想安排一份体验，可以约他吃顿饭，或一起去他想去的地方。";
        }
        if (hasAny(question, "老师", "毕业", "教师节")) {
            return "毕业答谢可以选手写卡片、一本有纪念意义的书，或全班合写的留言册。"
                    + "写下老师曾经给过你的具体帮助，比一句通用的祝福更贴心。";
        }
        if (hasAny(question, "咖啡", "手冲")) {
            return "喜欢咖啡的人，可以送一盒不同风味的挂耳咖啡。"
                    + "如果对方已经有手冲器具，可以补充他常用的滤纸，或选一包适合手冲的咖啡豆。"
                    + "选豆前可以先问问他喜欢浅烘还是深烘。";
        }
        if (hasAny(question, "阅读", "喜欢看书", "爱看书")) {
            return "送给爱读书的人，可以选同类题材的新书、带阅读灯的书签，或书店礼券。"
                    + "如果你知道他最近在读什么，挑一本同主题的书，再在卡片里写下推荐它的理由。";
        }
        if (hasAny(question, "生日")) {
            return "生日礼物可以从一件经常用得上的物品和一项可以共同体验的活动里选。"
                    + "通勤的人可以考虑轻便水杯，喜欢记录的人可以选便携手账本，"
                    + "关系亲近的人可以约一顿饭，再附一张写有共同回忆的卡片。";
        }
        if (hasAny(question, "纪念日", "恋人", "对象")) {
            return "纪念日可以送照片书、约一次对方想去的体验，或准备一张写有共同回忆的卡片。"
                    + "如果想送实物，先从对方最近常用或想换的东西选起。";
        }
        if (hasAny(question, "搬家", "乔迁", "新居")) {
            return "乔迁可以送容易摆放的小盆栽、杯垫套装或暖光夜灯。"
                    + "选购前可以问问新家的布置风格，或确认对方已经添置了哪些用品。";
        }
        return "告诉我收礼人是谁、送礼场合和预算，我可以据此给出更具体的建议。"
                + "例如「给喜欢阅读的朋友送生日礼物，预算 100 元」。";
    }

    private static String forMother(String question) {
        Matcher amount = BUDGET.matcher(question);
        int budget = amount.find() ? Integer.parseInt(amount.group(1)) : -1;
        String opening = "母亲节可以从妈妈平时喜欢的东西和你们能一起做的事选起。";
        if (budget >= 0 && budget <= 50) {
            return opening + "\n\n"
                    + "这个预算可以选一张手写卡片配一小束她喜欢的花，"
                    + "或亲手准备她爱吃的早餐。可以在卡片里写下一件你想感谢她的具体小事。";
        }
        return opening + "\n\n"
                + "• 想送实用礼物，可以选她习惯使用的护手霜，或轻便的保温杯。\n"
                + "• 想留作纪念，可以做一本家庭照片书，在每张照片旁写一句你记得的事。\n"
                + "• 想多陪陪她，可以约她吃一顿喜欢的饭，再附上一张手写卡片。\n\n"
                + "如果还没确定她想要什么，一顿饭加一张手写卡片就很合适。";
    }

    private static boolean hasAny(String question, String... terms) {
        for (String term : terms) {
            if (question.contains(term)) return true;
        }
        return false;
    }
}
