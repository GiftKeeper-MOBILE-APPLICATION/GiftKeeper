package com.giftkeeper.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 发现页静态内容库。礼物与手作教程混排，离线展示，不联网。
 * audience 用于和联系人画像（关系、兴趣、星座、备注）做本地匹配，
 * 命中后在卡片与详情页提示“某某可能会喜欢”。
 */
public final class DiscoveryCatalog {
    public static final List<Post> POSTS = Collections.unmodifiableList(Arrays.asList(
            new Post("mug", 1, false,
                    "釉色马克杯（手作感款）",
                    "选一只釉色温润的陶瓷杯，杯口微瑕反而有手作感。适合天天泡茶、喝咖啡的人，不贵又天天用得到。",
                    "¥25-60", "生日、日常、搬家",
                    "☕",
                    new String[]{"杯子", "办公室", "平价", "喝水", "咖啡", "茶"},
                    new String[]{"同事", "同学", "朋友", "咖啡", "茶", "办公室", "上班", "办公"}),
            new Post("bookmark", 2, true,
                    "金属压花书签",
                    "用黄铜或不锈钢薄片压上干花纹理，背面刻一行小字。二十分钟能做完，适合送给爱看书的人。",
                    "材料 ¥10-25", "毕业、道谢、读书",
                    "🌿",
                    new String[]{"书签", "金属", "压花", "手工", "读书"},
                    new String[]{"同学", "老师", "朋友", "读书", "书", "文艺", "安静"}),
            new Post("lamp", 3, false,
                    "暖光触控小夜灯",
                    "三档暖光、拍拍就亮，放床头或书桌都合适。送给怕黑、作息晚的人，比大台灯更温柔。",
                    "¥39-89", "生日、入冬、搬宿舍",
                    "🕯️",
                    new String[]{"夜灯", "台灯", "暖光", "卧室", "礼物"},
                    new String[]{"室友", "朋友", "妹妹", "弟弟", "怕黑", "宿舍", "晚上", "失眠"}),
            new Post("card", 4, true,
                    "手写心意卡",
                    "卡纸对折，正面只写一句称呼，内页讲一件具体的小事。留白比写满好看，认真比漂亮重要。",
                    "材料 ¥5-15", "生日、道谢、道歉",
                    "✉️",
                    new String[]{"贺卡", "手写", "心意卡", "手工", "表白"},
                    new String[]{"朋友", "家人", "恋人", "闺蜜", "感恩", "道歉", "心意"}),
            new Post("tea", 5, false,
                    "桂花乌龙小罐装",
                    "办公室喝腻了奶茶可以换花香。小罐装不占地方，泡开满屋桂花香，适合老茶客也适合新手。",
                    "¥30-70", "日常、道谢、同事",
                    "🍵",
                    new String[]{"茶", "乌龙", "桂花", "礼盒", "养生"},
                    new String[]{"同事", "长辈", "老师", "朋友", "茶", "养生", "上班", "办公室"}),
            new Post("bracelet", 6, true,
                    "编绳小手链",
                    "选两三种配色的玉线，平结或金刚结编一段，收尾加一颗小珠。不用基础，跟着视频两小时能成。",
                    "材料 ¥8-20", "生日、纪念日、闺蜜",
                    "🧶",
                    new String[]{"编绳", "手链", "手工", "饰品", "闺蜜"},
                    new String[]{"闺蜜", "朋友", "恋人", "姐妹", "手工", "首饰", "少女"}),
            new Post("candle", 7, false,
                    "大豆蜡香薰小杯蜡",
                    "柑橘调或木质调都不容易踩雷，小杯装烧完还能当收纳。点上一支，晚上的房间立刻安静下来。",
                    "¥29-69", "生日、新居、过冬",
                    "🕯️",
                    new String[]{"香薰", "蜡烛", "氛围", "卧室", "礼物"},
                    new String[]{"朋友", "室友", "恋人", "独居", "文艺", "氛围", "放松"}),
            new Post("journal", 8, false,
                    "随身手账本",
                    "方格内页、能平摊的那种。送给习惯记录、喜欢规划的人，比精装笔记本轻便，带去上课上班都行。",
                    "¥20-55", "开学、生日、日常",
                    "📓",
                    new String[]{"手账", "笔记本", "规划", "记录", "文具"},
                    new String[]{"同学", "同事", "朋友", "学生", "文具", "计划", "记录", "手账"}),
            new Post("coaster", 9, true,
                    "毛线钩织杯垫",
                    "短针绕圈钩一片圆杯垫，配色随心情。新手练手正好，成品垫杯子垫花瓶都可爱，一下午能做三片。",
                    "材料 ¥10-20", "日常、搬家、闺蜜",
                    "🧶",
                    new String[]{"钩针", "杯垫", "毛线", "手工", "编织"},
                    new String[]{"闺蜜", "朋友", "室友", "手工", "编织", "生活", "居家"}),
            new Post("frame", 10, true,
                    "干花拼贴相框",
                    "收集压好的干花，在小相框里随意排布，背面写日期。把一起去过的季节留住，成本低、心意重。",
                    "材料 ¥15-35", "纪念日、毕业、送别",
                    "🖼️",
                    new String[]{"干花", "相框", "拼贴", "手工", "纪念"},
                    new String[]{"朋友", "恋人", "同学", "闺蜜", "纪念", "毕业", "文艺", "回忆"})));

    private DiscoveryCatalog() {}

    public static Post find(String id) {
        for (Post post : POSTS) if (post.id.equals(id)) return post;
        return null;
    }

    public static String[] keywords(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[\\s,，、；;]+"))
                .filter(term -> !term.isEmpty()).distinct().toArray(String[]::new);
    }

    public static final class Post {
        public final String id, title, details, priceHint, occasion, emoji;
        public final boolean tutorial;
        public final int number;
        public final String[] tags;
        public final String[] audience;

        Post(String id, int number, boolean tutorial, String title, String details,
             String priceHint, String occasion, String emoji, String[] tags, String[] audience) {
            this.id = id;
            this.number = number;
            this.tutorial = tutorial;
            this.title = title;
            this.details = details;
            this.priceHint = priceHint;
            this.occasion = occasion;
            this.emoji = emoji;
            this.tags = tags;
            this.audience = audience;
        }

        public boolean matches(String[] terms) {
            StringBuilder haystack = new StringBuilder(title).append(' ').append(details).append(' ').append(occasion);
            for (String tag : tags) haystack.append(' ').append(tag);
            String searchText = haystack.toString().toLowerCase(Locale.ROOT);
            for (String term : terms) if (!searchText.contains(term)) return false;
            return true;
        }
    }
}
