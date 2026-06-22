package com.flashlearn.repository;

import com.flashlearn.entity.Category;
import com.flashlearn.entity.ReviewDifficulty;
import com.flashlearn.entity.UserWordProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface UserWordProgressRepository extends JpaRepository<UserWordProgress, Long> {

    Optional<UserWordProgress> findByUserIdAndWordId(Long userId, Long wordId);

    List<UserWordProgress> findByUserIdAndWordIdIn(Long userId, List<Long> wordIds);

    @Query("""
            SELECT p FROM UserWordProgress p
            JOIN p.word w
            WHERE p.user.id = :userId AND w.category = :category
            AND (p.nextReviewDate IS NULL OR p.nextReviewDate <= :today)
            """)
    List<UserWordProgress> findDueByUserAndCategory(
            @Param("userId") Long userId,
            @Param("category") Category category,
            @Param("today") LocalDate today);

    long countByUserId(Long userId);

    long countByUserIdAndLastDifficulty(Long userId, ReviewDifficulty difficulty);

    @Query("""
            SELECT p FROM UserWordProgress p
            JOIN FETCH p.word w
            WHERE p.user.id = :userId AND p.lastDifficulty = :difficulty
            ORDER BY p.id DESC
            """)
    List<UserWordProgress> findByUserIdAndLastDifficulty(
            @Param("userId") Long userId,
            @Param("difficulty") ReviewDifficulty difficulty);

    @Query("""
            SELECT COUNT(p) FROM UserWordProgress p
            JOIN p.word w
            WHERE p.user.id = :userId AND w.category = :category AND p.lastDifficulty = :difficulty
            """)
    long countByUserIdAndCategoryAndLastDifficulty(
            @Param("userId") Long userId,
            @Param("category") Category category,
            @Param("difficulty") ReviewDifficulty difficulty);
}
