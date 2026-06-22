package com.flashlearn.dto;

import com.flashlearn.entity.Category;

import java.util.List;
import java.util.Map;

public class UserStatsDTO {

    private int currentStreak;
    private int longestStreak;
    private int wordsStudiedToday;
    private int dailyGoal;
    private long totalCardsReviewed;
    private long favoriteCount;
    private long wordsMastered;
    private long wordsLearning;
    private int dueCardsToday;
    private long hardMarkedCount;
    private long goodMarkedCount;
    private long easyMarkedCount;
    private List<DailyActivityDTO> last7Days;
    private Map<Category, CategoryProgressDTO> categoryProgress;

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

    public int getWordsStudiedToday() {
        return wordsStudiedToday;
    }

    public void setWordsStudiedToday(int wordsStudiedToday) {
        this.wordsStudiedToday = wordsStudiedToday;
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

    public long getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(long favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public long getWordsMastered() {
        return wordsMastered;
    }

    public void setWordsMastered(long wordsMastered) {
        this.wordsMastered = wordsMastered;
    }

    public long getWordsLearning() {
        return wordsLearning;
    }

    public void setWordsLearning(long wordsLearning) {
        this.wordsLearning = wordsLearning;
    }

    public int getDueCardsToday() {
        return dueCardsToday;
    }

    public void setDueCardsToday(int dueCardsToday) {
        this.dueCardsToday = dueCardsToday;
    }

    public long getHardMarkedCount() {
        return hardMarkedCount;
    }

    public void setHardMarkedCount(long hardMarkedCount) {
        this.hardMarkedCount = hardMarkedCount;
    }

    public long getGoodMarkedCount() {
        return goodMarkedCount;
    }

    public void setGoodMarkedCount(long goodMarkedCount) {
        this.goodMarkedCount = goodMarkedCount;
    }

    public long getEasyMarkedCount() {
        return easyMarkedCount;
    }

    public void setEasyMarkedCount(long easyMarkedCount) {
        this.easyMarkedCount = easyMarkedCount;
    }

    public List<DailyActivityDTO> getLast7Days() {
        return last7Days;
    }

    public void setLast7Days(List<DailyActivityDTO> last7Days) {
        this.last7Days = last7Days;
    }

    public Map<Category, CategoryProgressDTO> getCategoryProgress() {
        return categoryProgress;
    }

    public void setCategoryProgress(Map<Category, CategoryProgressDTO> categoryProgress) {
        this.categoryProgress = categoryProgress;
    }
}
