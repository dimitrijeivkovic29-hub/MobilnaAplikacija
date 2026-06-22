package com.flashlearn.repository;

import com.flashlearn.entity.StudyActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyActivityLogRepository extends JpaRepository<StudyActivityLog, Long> {

    Optional<StudyActivityLog> findByUserIdAndStudyDate(Long userId, LocalDate studyDate);

    @Query("SELECT s FROM StudyActivityLog s WHERE s.user.id = :userId AND s.studyDate >= :fromDate ORDER BY s.studyDate ASC")
    List<StudyActivityLog> findByUserIdSince(@Param("userId") Long userId, @Param("fromDate") LocalDate fromDate);
}
