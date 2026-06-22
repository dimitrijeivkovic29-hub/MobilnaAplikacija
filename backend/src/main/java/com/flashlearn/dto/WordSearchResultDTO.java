package com.flashlearn.dto;

import com.flashlearn.entity.Category;

public class WordSearchResultDTO {

    private Long wordId;
    private String text;
    private String englishText;
    private Category category;

    public WordSearchResultDTO() {
    }

    public WordSearchResultDTO(Long wordId, String text, Category category) {
        this(wordId, text, null, category);
    }

    public WordSearchResultDTO(Long wordId, String text, String englishText, Category category) {
        this.wordId = wordId;
        this.text = text;
        this.englishText = englishText;
        this.category = category;
    }

    public Long getWordId() {
        return wordId;
    }

    public void setWordId(Long wordId) {
        this.wordId = wordId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getEnglishText() {
        return englishText;
    }

    public void setEnglishText(String englishText) {
        this.englishText = englishText;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
