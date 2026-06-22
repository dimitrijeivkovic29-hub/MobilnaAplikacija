package com.flashlearn.dto;

import com.flashlearn.entity.Category;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class StudySessionRequest {

    @NotNull
    @Min(1)
    private Integer cardsReviewed;

    private Category category;

    private Integer durationSeconds;

    public Integer getCardsReviewed() {
        return cardsReviewed;
    }

    public void setCardsReviewed(Integer cardsReviewed) {
        this.cardsReviewed = cardsReviewed;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }
}
