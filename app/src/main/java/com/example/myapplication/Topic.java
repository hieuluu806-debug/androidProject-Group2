package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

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

    static List<Topic> createCatalog() {
        List<Topic> topicList = new ArrayList<>();
        topicList.add(new Topic("Học tập", "45 từ", R.drawable.hoctap, "#FFF6EA", "#F2D5A7"));
        topicList.add(new Topic("Công nghệ", "45 từ", R.drawable.congnghe, "#F2F3F9", "#C5CBE1"));
        topicList.add(new Topic("Du lịch", "45 từ", R.drawable.dulich, "#EBF8FC", "#B2E0F0"));
        topicList.add(new Topic("Môi trường", "45 từ", R.drawable.moitruong, "#EDF8EE", "#B5DFB8"));
        topicList.add(new Topic("Kinh doanh", "35 từ", R.drawable.kinhdoanh, "#F6EFEA", "#D8C0AE"));
        topicList.add(new Topic("Giải trí", "40 từ", R.drawable.giaitri, "#F4EFFA", "#D3C2E8"));
        topicList.add(new Topic("Giao tiếp", "50 từ", R.drawable.icogniaotiep, "#FAF1F2", "#A3D9CE"));
        topicList.add(new Topic("Sức khỏe", "40 từ", R.drawable.suckhoe, "#F0F5FA", "#B2E0F0"));
        topicList.add(new Topic("Ẩm thực", "55 từ", R.drawable.amthuc, "#FFF4E6", "#F7CCA0"));
        topicList.add(new Topic("Cảm xúc", "30 từ", R.drawable.dangcapcaonhat, "#FAD6C8", "#F7CCA0"));
        return topicList;
    }
}
