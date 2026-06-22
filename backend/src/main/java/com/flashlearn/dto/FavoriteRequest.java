package com.flashlearn.dto;

import jakarta.validation.constraints.NotNull;

public class FavoriteRequest {

    @NotNull
    private Long wordId;

    public Long getWordId() {
        return wordId;
    }

    public void setWordId(Long wordId) {
        this.wordId = wordId;
    }
}
