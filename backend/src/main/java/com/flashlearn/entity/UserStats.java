package com.flashlearn.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "user_stats")
public class UserStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "current_streak", nullable = false)
    private int currentStreak = 0;

    @Column(name = "longest_streak", nullable = false)
    private int longestStreak = 0;

    @Column(name = "last_study_date")
    private LocalDate lastStudyDate;

    @Column(name = "words_studied_today", nullable = false)
    private int wordsStudiedToday = 0;

    @Column(name = "today_count_date")
    private LocalDate todayCountDate;

    @Column(name = "daily_goal", nullable = false)
    private int dailyGoal = 10;

    @Column(name = "total_cards_reviewed", nullable = false)
    private long totalCardsReviewed = 0;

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

    public int getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(int currentStreak) {
        this.currentStreak = currentStreak;
    }

    public int getLongestStreak() {
        return longestStreak;
    }

    public void setLongestStreak(int longestStreak) {
        this.longestStreak = longestStreak;
    }

    public LocalDate getLastStudyDate() {
        return lastStudyDate;
    }

    public void setLastStudyDate(LocalDate lastStudyDate) {
        this.lastStudyDate = lastStudyDate;
    }

    public int getWordsStudiedToday() {
        return wordsStudiedToday;
    }

    public void setWordsStudiedToday(int wordsStudiedToday) {
        this.wordsStudiedToday = wordsStudiedToday;
    }

    public LocalDate getTodayCountDate() {
        return todayCountDate;
    }

    public void setTodayCountDate(LocalDate todayCountDate) {
        this.todayCountDate = todayCountDate;
    }

    public int getDailyGoal() {
        return dailyGoal;
    }

    public void setDailyGoal(int dailyGoal) {
        this.dailyGoal = dailyGoal;
    }

    public long getTotalCardsReviewed() {
        return totalCardsReviewed;
    }

    public void setTotalCardsReviewed(long totalCardsReviewed) {
        this.totalCardsReviewed = totalCardsReviewed;
    }
}
