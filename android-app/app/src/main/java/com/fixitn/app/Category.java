package com.fixitn.app;

public class Category {
    private final int id;
    private final String name;
    private final String emoji;

    public Category(int id, String name, String emoji) {
        this.id = id;
        this.name = name;
        this.emoji = emoji;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmoji() { return emoji; }
}