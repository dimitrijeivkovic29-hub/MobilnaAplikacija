package com.flashlearn.repository;

import com.flashlearn.entity.Favorite;
import com.flashlearn.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    Optional<Favorite> findByUserAndWordId(User user, Long wordId);

    boolean existsByUserIdAndWordId(Long userId, Long wordId);

    void deleteByUserIdAndWordId(Long userId, Long wordId);

    @Query("SELECT f FROM Favorite f JOIN FETCH f.word WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Favorite> findByUserIdWithWord(@Param("userId") Long userId);

    long countByUserId(Long userId);
}
