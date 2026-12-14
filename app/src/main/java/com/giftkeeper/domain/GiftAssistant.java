package com.giftkeeper.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 按联系人的关系、兴趣标签和近期场合，为本地礼物目录中的内容打分并生成推荐理由。
 */
public final class GiftAssistant {

    /** 预算档位，用于界面筛选。 */
    public static final int BUDGET_ANY = 0, BUDGET_LOW = 1, BUDGET_MID = 2, BUDGET_HIGH = 3;

    public static final List<Gift> GIFTS = Collections.unmodifiableList(Arrays.asList(
            gift("mug-cat", "猫咪主题马克杯", "杯子上趴着一只猫，接水的时候心情会变好。",
                    "日用", BUDGET_LOW, tags("猫", "咖啡"), rel(), occ("生日", "道谢")),
            gift("coffee-pour", "手冲咖啡壶", "一套手冲壶加滤纸，让 TA 早上的第一杯咖啡有点仪式感。",
                    "零食茶饮", BUDGET_MID, tags("咖啡", "手冲"), rel("同学", "同事", "家人"), occ("生日", "道谢")),
            gift("cookie-box", "手工曲奇礼盒", "现烤曲奇装进小铁盒，甜而不腻，适合分给大家。",
                    "零食茶饮", BUDGET_LOW, tags("甜点", "烘焙"), rel(), occ("节日", "道谢")),
            gift("candle", "香薰蜡烛", "点燃是淡淡的柑橘香，适合窝在沙发里的晚上。",
                    "日用", BUDGET_LOW, tags("香", "放松"), rel("恋人", "挚友", "家人"), occ("纪念日", "道歉")),
            gift("speaker", "蓝牙小音箱", "小小一只声音却很饱满，放在桌上当个氛围担当。",
                    "数码周边", BUDGET_MID, tags("音乐", "蓝牙"), rel("同学", "同事"), occ("生日")),
            gift("succulent", "多肉植物盆栽", "好养活的绿植，不占地方，摆在桌上很治愈。",
                    "日用", BUDGET_LOW, tags("植物", "绿植"), rel(), occ("生日", "道谢")),
            gift("bracelet", "手工编织手绳", "几根棉线慢慢编成，颜色挑 TA 喜欢的就好。",
                    "饰品", BUDGET_LOW, tags("手工"), rel("恋人", "挚友"), occ("纪念日", "道歉")),
            gift("bookmark", "干花压花书签", "把小花封进透明书签，翻书的时候会想起你。",
                    "书籍", BUDGET_LOW, tags("书", "花"), rel(), occ("道谢", "毕业")),
            gift("journal", "手账本套装", "厚实的纸配几支笔，适合爱记录生活的人。",
                    "书籍", BUDGET_MID, tags("手账", "写"), rel("同学", "同事"), occ("生日", "毕业")),
            gift("camera-strap", "相机背带", "给爱拍照的 TA 换一条好看的背带，实用又特别。",
                    "数码周边", BUDGET_MID, tags("摄影", "相机"), rel("挚友", "同学"), occ("生日")),
            gift("scarf", "羊绒围巾", "冬天裹着很暖，颜色选低调耐看的准没错。",
                    "其他", BUDGET_HIGH, tags("冬天", "暖"), rel("家人", "恋人"), occ("生日", "节日")),
            gift("boardgame", "桌游卡牌", "适合几个人一起玩的桌游，聚会氛围一下就上来了。",
                    "其他", BUDGET_MID, tags("游戏", "桌游"), rel("同学", "挚友"), occ("生日", "节日")),
            gift("photobook", "相册照片书", "把散落的照片印成一本小书，翻起来都是回忆。",
                    "其他", BUDGET_MID, tags("照片", "回忆"), rel("恋人", "家人", "挚友"), occ("纪念日", "生日")),
            gift("nightlamp", "桌面小夜灯", "暖黄的光不刺眼，起夜或者加夜班时很安心。",
                    "日用", BUDGET_LOW, tags("灯", "房间"), rel(), occ("生日")),
            gift("juicer", "便携榨汁杯", "水果丢进去一按就出汁，早起党会很爱。",
                    "数码周边", BUDGET_MID, tags("健身", "水果"), rel("家人", "同事"), occ("生日")),
            gift("tea-box", "茶叶礼盒", "几种口味的小袋茶，下午茶换着喝不重样。",
                    "零食茶饮", BUDGET_MID, tags("茶", "茶饮"), rel("同事", "家人"), occ("道谢", "节日")),
            gift("keyboard", "机械键盘", "手感清脆的机械键盘，码字和打游戏都更带劲。",
                    "数码周边", BUDGET_HIGH, tags("键盘", "数码", "游戏"), rel("同学", "同事"), occ("生日"))
    ));

    private GiftAssistant() {}

    private static Gift gift(String id, String title, String description, String category,
                             int budget, String[] tags, String[] relationships, String[] occasions) {
        return new Gift(id, title, description, category, budget, tags, relationships, occasions);
    }

    private static String[] tags(String... values) { return values; }
    private static String[] rel(String... values) { return values; }
    private static String[] occ(String... values) { return values; }

    public static String budgetLabel(int budget) {
        switch (budget) {
            case BUDGET_LOW: return "低预算";
            case BUDGET_MID: return "中预算";
            case BUDGET_HIGH: return "高预算";
            default: return "";
        }
    }

    /**
     * 依据关系、兴趣与临近场合生成推荐。
     *
     * @param relationship 联系人关系（可为空）
     * @param interests    联系人兴趣原文（可为空）
     * @param occasions    临近的场合集合，如 {"生日", "纪念日"}（可为空）
     */
    public static List<Match> recommend(String relationship, String interests, Set<String> occasions) {
        String relation = relationship == null ? "" : relationship.trim();
        Set<String> upcoming = occasions == null ? Collections.emptySet() : occasions;
        Set<String> tags = new LinkedHashSet<>();
        if (interests != null) Collections.addAll(tags, DiscoveryCatalog.keywords(interests));
        boolean hasProfile = !relation.isEmpty() || !tags.isEmpty() || !upcoming.isEmpty();

        List<Match> matches = new ArrayList<>();
        for (Gift gift : GIFTS) {
            List<String> hit = new ArrayList<>();
            for (String tag : gift.tags) if (tags.contains(tag)) hit.add(tag);

            boolean rel = !relation.isEmpty() && gift.matchesRelationship(relation);
            String occasion = null;
            for (String candidate : upcoming) {
                if (gift.matchesOccasion(candidate)) {
                    occasion = candidate;
                    break;
                }
            }

            boolean universal = gift.relationships.length == 0 && gift.occasions.length == 0;
            int score = hit.size() * 3 + (rel ? 2 : 0) + (occasion != null ? 2 : 0);
            if (!hasProfile || score > 0 || universal) {
                matches.add(new Match(gift, score, reason(hit, relation, rel, occasion)));
            }
        }
        matches.sort((a, b) -> Integer.compare(b.score, a.score));
        return matches;
    }

    private static String reason(List<String> hit, String relationship, boolean rel, String occasion) {
        List<String> parts = new ArrayList<>();
        if (!hit.isEmpty()) parts.add("匹配兴趣「" + String.join("、", hit) + "」");
        if (rel) parts.add("适合送给" + relationship);
        if (occasion != null) parts.add("适合" + occasion + "场合");
        if (parts.isEmpty()) parts.add("通用礼物推荐");
        return String.join("，", parts) + "。";
    }

    public static final class Gift {
        public final String id, title, description, category;
        public final int budget;
        public final String[] tags, relationships, occasions;

        Gift(String id, String title, String description, String category,
             int budget, String[] tags, String[] relationships, String[] occasions) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.category = category;
            this.budget = budget;
            this.tags = tags;
            this.relationships = relationships;
            this.occasions = occasions;
        }

        boolean matchesRelationship(String relationship) {
            for (String value : relationships) if (value.equals(relationship)) return true;
            return false;
        }

        boolean matchesOccasion(String occasion) {
            for (String value : occasions) if (value.equals(occasion)) return true;
            return false;
        }
    }

    public static final class Match {
        public final Gift gift;
        public final int score;
        public final String reason;

        Match(Gift gift, int score, String reason) {
            this.gift = gift;
            this.score = score;
            this.reason = reason;
        }
    }
}
