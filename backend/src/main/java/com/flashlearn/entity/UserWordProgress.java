package com.flashlearn.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "user_word_progress", indexes = {
        @Index(name = "idx_progress_user_next", columnList = "user_id, next_review_date")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_word_progress", columnNames = {"user_id", "word_id"})
})
public class UserWordProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "word_id", nullable = false)
    private Word word;

    @Column(name = "ease_factor", nullable = false)
    private float easeFactor = 2.5f;

    @Column(name = "interval_days", nullable = false)
    private int intervalDays = 0;

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Column(nullable = false)
    private int repetitions = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_difficulty", length = 10)
    private ReviewDifficulty lastDifficulty;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Word getWord() {
        return word;
    }

    public void setWord(Word word) {
        this.word = word;
    }

    public float getEaseFactor() {
        return easeFactor;
    }

    public void setEaseFactor(float easeFactor) {
        this.easeFactor = easeFactor;
    }

    public int getIntervalDays() {
        return intervalDays;
    }

    public void setIntervalDays(int intervalDays) {
        this.intervalDays = intervalDays;
    }

    public LocalDate getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(LocalDate nextReviewDate) {
        this.nextReviewDate = nextReviewDate;
    }

    public int getRepetitions() {
        return repetitions;
    }

    public void setRepetitions(int repetitions) {
        this.repetitions = repetitions;
    }

    public ReviewDifficulty getLastDifficulty() {
        return lastDifficulty;
    }

    public void setLastDifficulty(ReviewDifficulty lastDifficulty) {
        this.lastDifficulty = lastDifficulty;
    }
}
