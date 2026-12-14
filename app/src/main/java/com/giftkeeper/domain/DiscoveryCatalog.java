package com.giftkeeper.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 离线礼物与手工教程目录。详情页根据联系人资料匹配推荐收礼人。
 */
public final class DiscoveryCatalog {
    public static final List<Post> POSTS = Collections.unmodifiableList(Arrays.asList(
            new Post("mug", 1, false,
                    "釉面陶瓷马克杯",
                    "陶瓷杯身覆以暖色釉面，圆润杯口搭配宽柄，适合盛放咖啡、茶和热牛奶。",
                    25, 60, "生日、日常、搬家", ProductCategory.HOUSEHOLD,
                    new String[]{"杯子", "办公室", "平价"},
                    new String[]{"同事", "同学", "朋友", "咖啡", "茶", "办公室", "上班", "办公"},
                    UseTag.OFFICE_AND_STUDY),
            new Post("bookmark", 2, true,
                    "金属压花书签",
                    "在黄铜薄片上压出枝叶纹样，配上棉线流苏。细长书签可夹在书页间，适合作为毕业纪念礼物。",
                    10, 25, "毕业、答谢、日常", ProductCategory.STATIONERY,
                    new String[]{"书签", "金属", "压花", "手工", "读书"},
                    new String[]{"同学", "老师", "朋友", "读书", "书", "文艺", "安静", "独处"},
                    UseTag.OFFICE_AND_STUDY),
            new Post("lamp", 3, false,
                    "暖光触控小夜灯",
                    "圆弧灯罩搭配三档暖光，轻触即可调节亮度。小巧底座适合摆放在床头和书桌上。",
                    39, 89, "生日、入冬、搬家", ProductCategory.ELECTRONICS,
                    new String[]{"夜灯", "台灯", "暖光", "卧室", "礼物"},
                    new String[]{"室友", "朋友", "妹妹", "弟弟", "怕黑", "宿舍", "晚上", "失眠"},
                    UseTag.BEDTIME),
            new Post("card", 4, true,
                    "手写折页贺卡",
                    "将米白卡纸对折，在封面绘上花枝，内页留出书写空间。搭配同色信封，适合写下生日祝福、感谢或表白。",
                    5, 15, "生日、答谢、表白", ProductCategory.STATIONERY,
                    new String[]{"贺卡", "手写", "卡纸", "手工", "表白"},
                    new String[]{"朋友", "家人", "恋人", "闺蜜", "感恩", "道歉", "心意"},
                    UseTag.KEEPSAKES),
            new Post("tea", 5, false,
                    "桂花乌龙茶",
                    "桂花与乌龙茶拼配，冲泡后带有桂花香和乌龙茶香。小罐便于存放，适合办公和居家饮用。",
                    30, 70, "日常、答谢、节日", ProductCategory.FOOD_AND_DRINK,
                    new String[]{"乌龙茶", "桂花", "茶叶", "小罐装"},
                    new String[]{"同事", "长辈", "老师", "朋友", "茶", "养生", "上班", "办公室"},
                    UseTag.OFFICE_AND_STUDY, UseTag.HOME_LEISURE),
            new Post("bracelet", 6, true,
                    "手工编绳手链",
                    "用双色玉线编出平结，中央穿入一颗玉珠，收尾打成可调节的滑结。",
                    8, 20, "生日、纪念日、节日", ProductCategory.FASHION_ACCESSORIES,
                    new String[]{"手链", "手工", "饰品"},
                    new String[]{"闺蜜", "朋友", "恋人", "姐妹", "手工", "首饰", "少女"},
                    UseTag.EVERYDAY_WEAR),
            new Post("candle", 7, false,
                    "大豆蜡香薰蜡烛",
                    "琥珀色玻璃杯盛装大豆蜡，可选柑橘香或木质香。小杯装适合摆在客厅和卧室。",
                    29, 69, "生日、搬家、入冬", ProductCategory.DECOR,
                    new String[]{"香薰", "蜡烛", "大豆蜡", "玻璃杯"},
                    new String[]{"朋友", "室友", "恋人", "独居", "文艺", "氛围", "放松", "温柔", "细腻"},
                    UseTag.HOME_DECOR, UseTag.HOME_LEISURE),
            new Post("journal", 8, false,
                    "便携方格手账本",
                    "方格纸适合记录日程、整理笔记和绘制表格。线装内页可平摊，轻便易携带。",
                    20, 55, "开学、生日、日常", ProductCategory.STATIONERY,
                    new String[]{"手账", "笔记本", "规划", "记录", "文具"},
                    new String[]{"同学", "同事", "朋友", "学生", "文具", "计划", "记录", "手账", "理性", "规划"},
                    UseTag.OFFICE_AND_STUDY, UseTag.PORTABLE),
            new Post("coaster", 9, true,
                    "圆形钩织杯垫",
                    "用粗毛线沿圆心钩织，同心配色勾出清晰纹样。圆形杯垫适合搭配马克杯和玻璃杯。",
                    10, 20, "日常、搬家、节日", ProductCategory.HOUSEHOLD,
                    new String[]{"钩针", "杯垫", "毛线", "手工", "编织"},
                    new String[]{"闺蜜", "朋友", "室友", "手工", "编织", "生活", "居家"},
                    UseTag.OFFICE_AND_STUDY),
            new Post("frame", 10, true,
                    "木质干花相框",
                    "将压干的花朵和枝叶拼成图案，装入原木色相框。成品可立在书桌上，适合作为纪念日或毕业礼物。",
                    15, 35, "纪念日、毕业、送别", ProductCategory.DECOR,
                    new String[]{"干花", "相框", "拼贴", "手工", "纪念"},
                    new String[]{"朋友", "恋人", "同学", "闺蜜", "纪念", "毕业", "文艺", "回忆", "艺术", "细腻"},
                    UseTag.HOME_DECOR, UseTag.KEEPSAKES),
            new Post("plant", 11, false,
                    "桌面多肉盆栽",
                    "莲座形多肉搭配陶盆和彩色铺面石，适合摆放在光线充足的书桌或窗台。",
                    15, 45, "生日、开学、搬家", ProductCategory.DECOR,
                    new String[]{"多肉", "盆栽", "陶盆", "桌面", "窗台"},
                    new String[]{"同学", "同事", "朋友", "室友", "喜欢植物", "治愈", "桌面", "养花"},
                    UseTag.HOME_DECOR, UseTag.OFFICE_AND_STUDY),
            new Post("headphone", 12, false,
                    "折叠式头戴耳机",
                    "软垫耳罩贴合耳部，折叠结构方便收纳。适合听音乐、看视频和上网课。",
                    79, 159, "生日、开学、答谢", ProductCategory.ELECTRONICS,
                    new String[]{"耳机", "折叠", "音乐", "头戴式"},
                    new String[]{"同学", "朋友", "室友", "学生", "音乐", "网课", "追剧", "游戏", "数码", "安静", "独处"},
                    UseTag.OFFICE_AND_STUDY, UseTag.PORTABLE),
            new Post("tote", 13, false,
                    "植物印花帆布包",
                    "厚帆布包身印有植物线条图案，宽提带便于肩背。包内可放课本、水杯和折叠伞。",
                    35, 79, "开学、生日、日常", ProductCategory.FASHION_ACCESSORIES,
                    new String[]{"帆布包", "印花", "通勤", "单肩包"},
                    new String[]{"同学", "同事", "朋友", "学生", "通勤", "上课", "环保", "文艺", "上班"},
                    UseTag.EVERYDAY_WEAR, UseTag.PORTABLE),
            new Post("puzzle", 14, false,
                    "森林插画拼图",
                    "森林与远山绘成插画，提供三百片至五百片规格。拼好的图案可装框陈列。",
                    39, 99, "纪念日、周末、节日", ProductCategory.LEISURE,
                    new String[]{"拼图", "插画", "森林", "装饰画"},
                    new String[]{"恋人", "朋友", "闺蜜", "宅家", "陪伴", "拼图", "周末", "慢生活", "安静", "独处"},
                    UseTag.HOME_LEISURE),
            new Post("perfume", 15, false,
                    "五款香水试香套装",
                    "一盒含五支试香喷雾，每支两毫升，涵盖柑橘香、花香和木质香。小瓶便于随身携带。",
                    49, 129, "生日、节日、纪念日", ProductCategory.PERSONAL_CARE,
                    new String[]{"香水", "试香", "喷雾", "套装"},
                    new String[]{"闺蜜", "恋人", "朋友", "女生", "精致", "香氛", "爱美", "约会", "细腻", "审美"},
                    UseTag.PORTABLE),
            new Post("keychain", 16, true,
                    "手绘热缩钥匙扣",
                    "在热缩片上绘制图案，剪裁后加热定型，再配上金属钥匙环。成品可挂在钥匙或背包上。",
                    10, 25, "生日、纪念日、节日", ProductCategory.FASHION_ACCESSORIES,
                    new String[]{"热缩片", "钥匙扣", "挂件", "手绘", "手工"},
                    new String[]{"闺蜜", "朋友", "恋人", "姐妹", "手绘", "挂件", "可爱", "手工"},
                    UseTag.PORTABLE),
            new Post("felt", 17, true,
                    "羊毛毡柴犬摆件",
                    "用戳针将橙白双色羊毛塑成柴犬，再补上耳朵、眼睛和鼻尖。成品适合摆放在书架或书桌上。",
                    12, 30, "生日、周末、节日", ProductCategory.DECOR,
                    new String[]{"羊毛毡", "柴犬", "摆件", "手工"},
                    new String[]{"闺蜜", "朋友", "喜欢动物", "解压", "可爱", "手作", "宅家", "治愈", "艺术", "创意", "动手"},
                    UseTag.HOME_DECOR),
            new Post("dipcandle", 18, true,
                    "手工双色蜡烛",
                    "在透明玻璃杯中依次浇入奶白色和杏色蜡液，等两层凝固后即可成型。玻璃杯可展示分层颜色。",
                    12, 28, "生日、纪念日、入冬", ProductCategory.DECOR,
                    new String[]{"蜡烛", "双色", "手工", "玻璃杯"},
                    new String[]{"恋人", "闺蜜", "朋友", "氛围", "手作", "浪漫", "入冬", "治愈"},
                    UseTag.HOME_DECOR, UseTag.HOME_LEISURE),
            new Post("scarf", 19, false,
                    "罗纹针织围巾",
                    "罗纹织法配以流苏，触感柔软，可选米白、燕麦和焦糖色。适合秋冬通勤与日常穿搭。",
                    49, 119, "生日、入冬、纪念日", ProductCategory.FASHION_ACCESSORIES,
                    new String[]{"围巾", "针织", "保暖", "秋冬", "礼物"},
                    new String[]{"恋人", "朋友", "闺蜜", "长辈", "怕冷", "秋冬", "保暖", "入冬", "体贴", "传统"},
                    UseTag.EVERYDAY_WEAR),
            new Post("starlight", 20, false,
                    "星空投影灯",
                    "将星点和星云投射到墙面或天花板，可切换旋转与渐暗模式。小巧机身适合摆放在床头。",
                    35, 89, "生日、入冬、搬家", ProductCategory.ELECTRONICS,
                    new String[]{"星空灯", "投影", "夜灯", "卧室"},
                    new String[]{"恋人", "朋友", "妹妹", "怕黑", "浪漫", "失眠", "卧室", "少女", "睡前", "感性", "细腻"},
                    UseTag.BEDTIME, UseTag.HOME_DECOR)));

    private DiscoveryCatalog() {}

    public static Post find(String id) {
        for (Post post : POSTS) if (post.id.equals(id)) return post;
        return null;
    }

    public static String[] keywords(String text) {
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[\\s,，、；;]+"))
                .filter(term -> !term.isEmpty()).distinct().toArray(String[]::new);
    }

    private static final Map<String, String[]> MBTI_TRAITS = new HashMap<>();
    static {
        MBTI_TRAITS.put("INTJ", new String[]{"理性", "规划", "独处", "安静", "独立"});
        MBTI_TRAITS.put("INTP", new String[]{"理性", "思考", "独处", "好奇", "技术"});
        MBTI_TRAITS.put("ENTJ", new String[]{"果断", "目标", "领导", "理性"});
        MBTI_TRAITS.put("ENTP", new String[]{"创意", "好奇", "表达", "社交"});
        MBTI_TRAITS.put("INFJ", new String[]{"细腻", "理想", "安静", "共情"});
        MBTI_TRAITS.put("INFP", new String[]{"感性", "细腻", "理想", "文艺", "独处"});
        MBTI_TRAITS.put("ENFJ", new String[]{"共情", "热情", "照顾人", "社交"});
        MBTI_TRAITS.put("ENFP", new String[]{"活泼", "热情", "创意", "社交", "表达"});
        MBTI_TRAITS.put("ISTJ", new String[]{"踏实", "细心", "传统", "有条理"});
        MBTI_TRAITS.put("ISFJ", new String[]{"体贴", "细心", "顾家", "传统", "照顾人"});
        MBTI_TRAITS.put("ESTJ", new String[]{"务实", "果断", "有条理", "理性"});
        MBTI_TRAITS.put("ESFJ", new String[]{"热心", "体贴", "照顾人", "传统"});
        MBTI_TRAITS.put("ISTP", new String[]{"动手", "冷静", "实用", "独立"});
        MBTI_TRAITS.put("ISFP", new String[]{"审美", "细腻", "温柔", "艺术"});
        MBTI_TRAITS.put("ESTP", new String[]{"行动派", "活力", "大胆"});
        MBTI_TRAITS.put("ESFP", new String[]{"活泼", "表演", "热情", "热闹"});
    }

    /** MBTI 四字母码对应的性格特质词，大小写不敏感；未知类型返回空数组。 */
    public static String[] mbtiTraits(String mbti) {
        if (mbti == null) return new String[0];
        String key = mbti.trim().toUpperCase(Locale.ROOT);
        String[] traits = MBTI_TRAITS.get(key);
        return traits == null ? new String[0] : traits;
    }

    public enum ProductCategory {
        STATIONERY("文具"),
        HOUSEHOLD("生活用品"),
        DECOR("装饰品"),
        FASHION_ACCESSORIES("服饰配件"),
        ELECTRONICS("电子产品"),
        FOOD_AND_DRINK("食品饮料"),
        PERSONAL_CARE("美容护理"),
        LEISURE("休闲娱乐");

        public final String label;

        ProductCategory(String label) {
            this.label = label;
        }
    }

    private enum UseTag {
        OFFICE_AND_STUDY("办公学习"),
        EVERYDAY_WEAR("日常穿搭"),
        HOME_DECOR("居家布置"),
        KEEPSAKES("纪念留存"),
        HOME_LEISURE("居家休闲"),
        PORTABLE("随身携带"),
        BEDTIME("床头使用");

        final String label;

        UseTag(String label) {
            this.label = label;
        }
    }

    public static final class Post {
        public final String id, title, details, occasion;
        public final boolean tutorial;
        public final int number, minimumPrice, maximumPrice;
        public final ProductCategory productCategory;
        public final String[] audience;
        private final String[] searchKeywords;
        private final UseTag[] useTags;

        Post(String id, int number, boolean tutorial, String title, String details,
             int minimumPrice, int maximumPrice, String occasion, ProductCategory productCategory,
             String[] searchKeywords, String[] audience, UseTag... useTags) {
            this.id = id;
            this.number = number;
            this.tutorial = tutorial;
            this.title = title;
            this.details = details;
            this.minimumPrice = minimumPrice;
            this.maximumPrice = maximumPrice;
            this.occasion = occasion;
            this.productCategory = productCategory;
            this.searchKeywords = searchKeywords;
            this.useTags = useTags;
            this.audience = audience;
        }

        public String[] detailTags() {
            Set<String> tags = new LinkedHashSet<>();
            tags.add(productCategory.label);
            for (UseTag tag : useTags) tags.add(tag.label);
            return tags.toArray(new String[0]);
        }

        public boolean hasAnyTag(Set<String> selectedTags) {
            if (selectedTags.isEmpty() || selectedTags.contains(productCategory.label)) return true;
            for (String occasionTag : occasion.split("、")) {
                if (selectedTags.contains(occasionTag)) return true;
            }
            return false;
        }

        public boolean matches(String[] terms) {
            StringBuilder haystack = new StringBuilder(title).append(' ').append(details)
                    .append(' ').append(occasion).append(' ').append(productCategory.label);
            for (String keyword : searchKeywords) haystack.append(' ').append(keyword);
            for (UseTag tag : useTags) haystack.append(' ').append(tag.label);
            String searchText = haystack.toString().toLowerCase(Locale.ROOT);
            for (String term : terms) if (!searchText.contains(term)) return false;
            return true;
        }
    }
}
