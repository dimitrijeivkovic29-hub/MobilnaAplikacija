package com.flashlearn.service;

import com.flashlearn.dto.CategoryProgressDTO;
import com.flashlearn.dto.DailyActivityDTO;
import com.flashlearn.dto.StudySessionRequest;
import com.flashlearn.dto.UserStatsDTO;
import com.flashlearn.entity.Category;
import com.flashlearn.entity.StudyActivityLog;
import com.flashlearn.entity.User;
import com.flashlearn.entity.UserStats;
import com.flashlearn.entity.UserWordProgress;
import com.flashlearn.entity.ReviewDifficulty;
import com.flashlearn.repository.FavoriteRepository;
import com.flashlearn.repository.StudyActivityLogRepository;
import com.flashlearn.repository.UserStatsRepository;
import com.flashlearn.repository.UserWordProgressRepository;
import com.flashlearn.repository.WordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class StudyStatsService {

    private final UserStatsRepository userStatsRepository;
    private final StudyActivityLogRepository activityLogRepository;
    private final UserService userService;
    private final FavoriteRepository favoriteRepository;
    private final UserWordProgressRepository progressRepository;
    private final WordRepository wordRepository;

    public StudyStatsService(UserStatsRepository userStatsRepository,
                             StudyActivityLogRepository activityLogRepository,
                             UserService userService,
                             FavoriteRepository favoriteRepository,
                             UserWordProgressRepository progressRepository,
                             WordRepository wordRepository) {
        this.userStatsRepository = userStatsRepository;
        this.activityLogRepository = activityLogRepository;
        this.userService = userService;
        this.favoriteRepository = favoriteRepository;
        this.progressRepository = progressRepository;
        this.wordRepository = wordRepository;
    }

    @Transactional
    public UserStatsDTO recordSession(StudySessionRequest request) {
        User user = userService.getAuthenticatedUser();
        UserStats stats = getOrCreateStats(user);
        LocalDate today = LocalDate.now();

        resetTodayCountIfNeeded(stats, today);

        stats.setWordsStudiedToday(stats.getWordsStudiedToday() + request.getCardsReviewed());
        stats.setTotalCardsReviewed(stats.getTotalCardsReviewed() + request.getCardsReviewed());
        updateStreak(stats, today);
        userStatsRepository.save(stats);

        StudyActivityLog log = activityLogRepository.findByUserIdAndStudyDate(user.getId(), today)
                .orElseGet(() -> {
                    StudyActivityLog entry = new StudyActivityLog();
                    entry.setUser(user);
                    entry.setStudyDate(today);
                    return entry;
                });
        log.setCardsReviewed(log.getCardsReviewed() + request.getCardsReviewed());
        activityLogRepository.save(log);

        return buildStatsDto(user, stats);
    }

    public UserStatsDTO getStats() {
        User user = userService.getAuthenticatedUser();
        UserStats stats = getOrCreateStats(user);
        resetTodayCountIfNeeded(stats, today());
        return buildStatsDto(user, stats);
    }

    @Transactional
    public UserStatsDTO updateDailyGoal(int dailyGoal) {
        User user = userService.getAuthenticatedUser();
        UserStats stats = getOrCreateStats(user);
        stats.setDailyGoal(dailyGoal);
        userStatsRepository.save(stats);
        return buildStatsDto(user, stats);
    }

    public UserStats getOrCreateStats(User user) {
        return userStatsRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserStats stats = new UserStats();
                    stats.setUser(user);
                    stats.setDailyGoal(10);
                    return userStatsRepository.save(stats);
                });
    }

    private void resetTodayCountIfNeeded(UserStats stats, LocalDate today) {
        if (stats.getTodayCountDate() == null || !stats.getTodayCountDate().equals(today)) {
            stats.setWordsStudiedToday(0);
            stats.setTodayCountDate(today);
        }
    }

    private void updateStreak(UserStats stats, LocalDate today) {
        LocalDate last = stats.getLastStudyDate();
        if (last == null) {
            stats.setCurrentStreak(1);
        } else if (last.equals(today)) {
            // same day, no streak change
        } else if (last.plusDays(1).equals(today)) {
            stats.setCurrentStreak(stats.getCurrentStreak() + 1);
        } else {
            stats.setCurrentStreak(1);
        }
        stats.setLastStudyDate(today);
        if (stats.getCurrentStreak() > stats.getLongestStreak()) {
            stats.setLongestStreak(stats.getCurrentStreak());
        }
    }

    private UserStatsDTO buildStatsDto(User user, UserStats stats) {
        LocalDate today = LocalDate.now();
        UserStatsDTO dto = new UserStatsDTO();
        dto.setCurrentStreak(stats.getCurrentStreak());
        dto.setLongestStreak(stats.getLongestStreak());
        dto.setWordsStudiedToday(stats.getWordsStudiedToday());
        dto.setDailyGoal(stats.getDailyGoal());
        dto.setTotalCardsReviewed(stats.getTotalCardsReviewed());
        dto.setFavoriteCount(favoriteRepository.countByUserId(user.getId()));

        long hardMarked = progressRepository.countByUserIdAndLastDifficulty(user.getId(), ReviewDifficulty.HARD);
        long goodMarked = progressRepository.countByUserIdAndLastDifficulty(user.getId(), ReviewDifficulty.GOOD);
        long easyMarked = progressRepository.countByUserIdAndLastDifficulty(user.getId(), ReviewDifficulty.EASY);
        dto.setWordsMastered(easyMarked);
        dto.setWordsLearning(hardMarked + goodMarked);
        dto.setHardMarkedCount(hardMarked);
        dto.setGoodMarkedCount(goodMarked);
        dto.setEasyMarkedCount(easyMarked);

        int dueCount = 0;
        for (Category cat : Category.values()) {
            dueCount += progressRepository.findDueByUserAndCategory(user.getId(), cat, today).size();
        }
        dto.setDueCardsToday(dueCount);

        dto.setLast7Days(buildLast7Days(user.getId(), today));
        dto.setCategoryProgress(buildCategoryProgress(user.getId()));
        return dto;
    }

    private List<DailyActivityDTO> buildLast7Days(Long userId, LocalDate today) {
        LocalDate from = today.minusDays(6);
        List<StudyActivityLog> logs = activityLogRepository.findByUserIdSince(userId, from);
        Map<LocalDate, Integer> byDate = new java.util.HashMap<>();
        for (StudyActivityLog log : logs) {
            byDate.put(log.getStudyDate(), log.getCardsReviewed());
        }
        List<DailyActivityDTO> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = from.plusDays(i);
            result.add(new DailyActivityDTO(d, byDate.getOrDefault(d, 0)));
        }
        return result;
    }

    private Map<Category, CategoryProgressDTO> buildCategoryProgress(Long userId) {
        Map<Category, CategoryProgressDTO> map = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            int total = wordRepository.findByCategory(category).size();
            int mastered = (int) progressRepository.countByUserIdAndCategoryAndLastDifficulty(
                    userId, category, ReviewDifficulty.EASY);
            int learning = (int) (
                    progressRepository.countByUserIdAndCategoryAndLastDifficulty(
                            userId, category, ReviewDifficulty.HARD)
                    + progressRepository.countByUserIdAndCategoryAndLastDifficulty(
                            userId, category, ReviewDifficulty.GOOD));
            map.put(category, new CategoryProgressDTO(total, mastered, learning));
        }
        return map;
    }

    private LocalDate today() {
        return LocalDate.now();
    }
}
