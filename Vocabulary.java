package com.example.myapplication;

import java.io.Serializable;

public class Vocabulary implements Serializable {
    private int id;
    private String topic;
    private String word;
    private String phonetic;
    private String partOfSpeech;
    private String meaning;
    private int iconResId;
    private boolean isLearned;
    private boolean isFavorite;

    public Vocabulary(int id, String topic, String word, String phonetic, String partOfSpeech, String meaning, int iconResId, boolean isLearned, boolean isFavorite) {
        this.id = id;
        this.topic = topic;
        this.word = word;
        this.phonetic = phonetic;
        this.partOfSpeech = partOfSpeech;
        this.meaning = meaning;
        this.iconResId = iconResId;
        this.isLearned = isLearned;
        this.isFavorite = isFavorite;
    }

    public int getId() { return id; }
    public String getTopic() { return topic; }
    public String getWord() { return word; }
    public String getPhonetic() { return phonetic; }
    public String getPartOfSpeech() { return partOfSpeech; }
    public String getMeaning() { return meaning; }
    public int getIconResId() { return iconResId; }
    public boolean isLearned() { return isLearned; }
    public void setLearned(boolean learned) { isLearned = learned; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}