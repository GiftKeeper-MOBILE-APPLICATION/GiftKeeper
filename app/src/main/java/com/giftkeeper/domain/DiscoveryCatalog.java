package com.giftkeeper.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
                    new String[]{"同学", "老师", "朋友", "读书", "书", "文艺", "安静", "独处"}),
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
                    new String[]{"朋友", "室友", "恋人", "独居", "文艺", "氛围", "放松", "温柔", "细腻"}),
            new Post("journal", 8, false,
                    "随身手账本",
                    "方格内页、能平摊的那种。送给习惯记录、喜欢规划的人，比精装笔记本轻便，带去上课上班都行。",
                    "¥20-55", "开学、生日、日常",
                    "📓",
                    new String[]{"手账", "笔记本", "规划", "记录", "文具"},
                    new String[]{"同学", "同事", "朋友", "学生", "文具", "计划", "记录", "手账", "理性", "规划"}),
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
                    new String[]{"朋友", "恋人", "同学", "闺蜜", "纪念", "毕业", "文艺", "回忆", "艺术", "细腻"}),
            new Post("plant", 11, false,
                    "迷你多肉盆栽",
                    "带一颗多肉的小花盆，土面铺一层彩色石子。好养、不用天天浇水，放书桌窗台给房间添点活气。",
                    "¥15-45", "生日、开学、乔迁",
                    "🪴",
                    new String[]{"多肉", "盆栽", "绿植", "治愈", "桌面"},
                    new String[]{"同学", "同事", "朋友", "室友", "喜欢植物", "治愈", "桌面", "养花"}),
            new Post("headphone", 12, false,
                    "平价头戴耳机",
                    "软包耳罩、可折叠，上网课、听歌、剪视频都够用。送给长时间盯屏幕、需要安静的人，颜色选低饱和。",
                    "¥79-159", "生日、开学、感谢",
                    "🎧",
                    new String[]{"耳机", "音乐", "网课", "安静", "数码"},
                    new String[]{"同学", "朋友", "室友", "学生", "音乐", "网课", "追剧", "游戏", "数码", "安静", "独处"}),
            new Post("tote", 13, false,
                    "印花帆布托特包",
                    "厚帆布、能装课本和水杯，印花选简单线条款。通勤上课都能背，比纸袋耐用，比皮包轻松。",
                    "¥35-79", "开学、生日、日常",
                    "👜",
                    new String[]{"帆布包", "托特包", "通勤", "印花", "环保"},
                    new String[]{"同学", "同事", "朋友", "学生", "通勤", "上课", "环保", "文艺", "上班"}),
            new Post("puzzle", 14, false,
                    "治愈系插画拼图",
                    "300到500片的小尺寸，图案是森林或星空插画。两个人拼一个晚上，拼完可以裱起来挂墙上。",
                    "¥39-99", "纪念日、雨天、宅家",
                    "🧩",
                    new String[]{"拼图", "插画", "治愈", "宅家", "陪伴"},
                    new String[]{"恋人", "朋友", "闺蜜", "宅家", "陪伴", "拼图", "周末", "慢生活", "安静", "独处"}),
            new Post("perfume", 15, false,
                    "香水小样套装",
                    "五支2ml小样，柑橘、木质、花香各来一支。先试香再买大瓶不踩雷，适合想换味道又拿不准的人。",
                    "¥49-129", "生日、节日、换季",
                    "🧴",
                    new String[]{"香水", "小样", "试香", "精致", "礼物"},
                    new String[]{"闺蜜", "恋人", "朋友", "女生", "精致", "香氛", "爱美", "约会", "细腻", "审美"}),
            new Post("keychain", 16, true,
                    "热缩片小挂件",
                    "在热缩片上画小图案，热风一吹缩小变硬，封层后挂钥匙或包上。图案画自己或对方的小头像都行。",
                    "材料 ¥10-25", "生日、纪念日、闺蜜",
                    "🔑",
                    new String[]{"热缩片", "钥匙扣", "挂件", "手绘", "手工"},
                    new String[]{"闺蜜", "朋友", "恋人", "姐妹", "手绘", "挂件", "可爱", "手工"}),
            new Post("felt", 17, true,
                    "羊毛毡小动物",
                    "戳针反复戳羊毛塑形，做一只猫或柴犬，慢但解压。成品圆滚滚的，放桌上当小摆件很治愈。",
                    "材料 ¥12-30", "生日、换季、宅家",
                    "🐑",
                    new String[]{"羊毛毡", "戳戳乐", "小动物", "解压", "手工"},
                    new String[]{"闺蜜", "朋友", "喜欢动物", "解压", "可爱", "手作", "宅家", "治愈", "艺术", "创意", "动手"}),
            new Post("dipcandle", 18, true,
                    "手作双色滴蜡蜡烛",
                    "把蜡液一层一层滴进小玻璃杯，两层颜色交替。不求整齐，歪歪扭扭的纹路反而有温度。",
                    "材料 ¥12-28", "生日、纪念日、入冬",
                    "🕯️",
                    new String[]{"蜡烛", "滴蜡", "手工", "氛围", "双色"},
                    new String[]{"恋人", "闺蜜", "朋友", "氛围", "手作", "浪漫", "入冬", "治愈"}),
            new Post("scarf", 19, false,
                    "软糯针织围巾",
                    "选奶白、燕麦或焦糖色，软绒不扎脖子。入冬送一条，比手套更实用，围上就想起你。",
                    "¥49-119", "生日、入冬、纪念日",
                    "🧣",
                    new String[]{"围巾", "针织", "保暖", "秋冬", "礼物"},
                    new String[]{"恋人", "朋友", "闺蜜", "长辈", "怕冷", "秋冬", "保暖", "入冬", "体贴", "传统"}),
            new Post("starlight", 20, false,
                    "星空投影小夜灯",
                    "把满天星和星云投到天花板上，旋转加缓暗模式。适合睡前发呆、怕黑或喜欢浪漫的人。",
                    "¥35-89", "生日、入冬、搬宿舍",
                    "🌌",
                    new String[]{"星空灯", "投影", "浪漫", "夜灯", "卧室"},
                    new String[]{"恋人", "朋友", "妹妹", "怕黑", "浪漫", "失眠", "卧室", "少女", "睡前", "感性", "细腻"})));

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
