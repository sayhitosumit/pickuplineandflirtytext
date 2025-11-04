package com.example.pickuplinesandflirtytext.model;

public class Category {
    private String name;
    private int colorResId;
    private int imageResId;
    private String fileName;

    public Category(String name, int colorResId, int imageResId, String fileName) {
        this.name = name;
        this.colorResId = colorResId;
        this.imageResId = imageResId;
        this.fileName = fileName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getColorResId() {
        return colorResId;
    }

    public void setColorResId(int colorResId) {
        this.colorResId = colorResId;
    }

    public int getImageResId() {
        return imageResId;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}

