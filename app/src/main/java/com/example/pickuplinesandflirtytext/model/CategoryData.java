package com.example.pickuplinesandflirtytext.model;

import java.util.List;

public class CategoryData {
    private String category;
    private List<PickupLine> lines;

    public CategoryData() {
    }

    public CategoryData(String category, List<PickupLine> lines) {
        this.category = category;
        this.lines = lines;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<PickupLine> getLines() {
        return lines;
    }

    public void setLines(List<PickupLine> lines) {
        this.lines = lines;
    }
}

