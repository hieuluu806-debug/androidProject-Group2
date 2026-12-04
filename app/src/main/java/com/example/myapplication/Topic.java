package com.example.myapplication;

public class Topic {
    private String name;
    private String wordCount;
    private int iconResId;
    private String bgColorHex;
    private String borderColorHex;

    public Topic(String name, String wordCount, int iconResId, String bgColorHex, String borderColorHex) {
        this.name = name;
        this.wordCount = wordCount;
        this.iconResId = iconResId;
        this.bgColorHex = bgColorHex;
        this.borderColorHex = borderColorHex;
    }

    public String getName() { return name; }
    public String getWordCount() { return wordCount; }
    public int getIconResId() { return iconResId; }
    public String getBgColorHex() { return bgColorHex; }
    public String getBorderColorHex() { return borderColorHex; }
}