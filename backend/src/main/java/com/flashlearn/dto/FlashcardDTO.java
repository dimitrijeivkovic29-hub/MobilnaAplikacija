package com.flashlearn.dto;

import com.flashlearn.entity.Category;

public class FlashcardDTO {

    private Long wordId;
    private String frontText;
    private String backText;
    private Category category;
    private String masteryLevel;

    public FlashcardDTO() {
    }

    public FlashcardDTO(Long wordId, String frontText, String backText, Category category) {
        this.wordId = wordId;
        this.frontText = frontText;
        this.backText = backText;
        this.category = category;
    }

    public String getMasteryLevel() {
        return masteryLevel;
    }

    public void setMasteryLevel(String masteryLevel) {
        this.masteryLevel = masteryLevel;
    }

    public Long getWordId() {
        return wordId;
    }

    public void setWordId(Long wordId) {
        this.wordId = wordId;
    }

    public String getFrontText() {
        return frontText;
    }

    public void setFrontText(String frontText) {
        this.frontText = frontText;
    }

    public String getBackText() {
        return backText;
    }

    public void setBackText(String backText) {
        this.backText = backText;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
