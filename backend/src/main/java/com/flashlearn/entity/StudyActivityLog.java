package com.flashlearn.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "study_activity_logs", indexes = {
        @Index(name = "idx_activity_user_date", columnList = "user_id, study_date")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_study_date", columnNames = {"user_id", "study_date"})
})
public class StudyActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "study_date", nullable = false)
    private LocalDate studyDate;

    @Column(name = "cards_reviewed", nullable = false)
    private int cardsReviewed = 0;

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

    public LocalDate getStudyDate() {
        return studyDate;
    }

    public void setStudyDate(LocalDate studyDate) {
        this.studyDate = studyDate;
    }

    public int getCardsReviewed() {
        return cardsReviewed;
    }

    public void setCardsReviewed(int cardsReviewed) {
        this.cardsReviewed = cardsReviewed;
    }
}
