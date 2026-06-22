package com.flashlearn.dto;

public class CategoryProgressDTO {

    private int totalWords;
    private int mastered;
    private int learning;

    public CategoryProgressDTO() {
    }

    public CategoryProgressDTO(int totalWords, int mastered, int learning) {
        this.totalWords = totalWords;
        this.mastered = mastered;
        this.learning = learning;
    }

    public int getTotalWords() {
        return totalWords;
    }

    public void setTotalWords(int totalWords) {
        this.totalWords = totalWords;
    }

    public int getMastered() {
        return mastered;
    }

    public void setMastered(int mastered) {
        this.mastered = mastered;
    }

    public int getLearning() {
        return learning;
    }

    public void setLearning(int learning) {
        this.learning = learning;
    }
}
