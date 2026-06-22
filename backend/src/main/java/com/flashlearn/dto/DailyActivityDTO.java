package com.flashlearn.dto;

import java.time.LocalDate;

public class DailyActivityDTO {

    private LocalDate date;
    private int cardsReviewed;

    public DailyActivityDTO() {
    }

    public DailyActivityDTO(LocalDate date, int cardsReviewed) {
        this.date = date;
        this.cardsReviewed = cardsReviewed;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getCardsReviewed() {
        return cardsReviewed;
    }

    public void setCardsReviewed(int cardsReviewed) {
        this.cardsReviewed = cardsReviewed;
    }
}
