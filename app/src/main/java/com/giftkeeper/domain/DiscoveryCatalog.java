package com.giftkeeper.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class DiscoveryCatalog {
    public static final List<Post> POSTS = Collections.unmodifiableList(Arrays.asList(
            new Post("mug", 1, false),
            new Post("bookmark", 2, true),
            new Post("lamp", 3, false),
            new Post("card", 4, true),
            new Post("tea", 5, false),
            new Post("bracelet", 6, true)));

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
        public final String id, title;
        public final String details = "介绍文字 xxxxx";
        public final boolean tutorial;
        public final int number;

        Post(String id, int number, boolean tutorial) {
            this.id = id;
            this.number = number;
            this.tutorial = tutorial;
            title = String.format(Locale.ROOT, "标题 %02d", number);
        }

        public boolean matches(String[] terms) {
            String searchText = title + " " + details;
            for (String term : terms) if (!searchText.contains(term)) return false;
            return true;
        }
    }
}
