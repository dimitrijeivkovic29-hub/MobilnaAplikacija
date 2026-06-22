package com.flashlearn.dto;

import com.flashlearn.entity.Language;
import jakarta.validation.constraints.NotNull;

public class LanguageUpdateRequest {

    @NotNull
    private Language language;

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }
}
