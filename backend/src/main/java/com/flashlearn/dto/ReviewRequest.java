package com.flashlearn.dto;

import com.flashlearn.entity.ReviewDifficulty;
import jakarta.validation.constraints.NotNull;

public class ReviewRequest {

    @NotNull
    private Long wordId;

    @NotNull
    private ReviewDifficulty difficulty;

    public Long getWordId() {
        return wordId;
    }

    public void setWordId(Long wordId) {
        this.wordId = wordId;
    }

    public ReviewDifficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(ReviewDifficulty difficulty) {
        this.difficulty = difficulty;
    }
}
