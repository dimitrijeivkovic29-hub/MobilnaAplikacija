package com.flashlearn.service;

import com.flashlearn.entity.UserWordProgress;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class Sm2Service {

    public void applyReview(UserWordProgress progress, int quality) {
        int q = Math.max(0, Math.min(5, quality));
        float ease = progress.getEaseFactor();

        if (q < 3) {
            progress.setRepetitions(0);
            progress.setIntervalDays(1);
        } else {
            int repetitions = progress.getRepetitions();
            if (repetitions == 0) {
                progress.setIntervalDays(1);
            } else if (repetitions == 1) {
                progress.setIntervalDays(6);
            } else {
                progress.setIntervalDays(Math.max(1, Math.round(progress.getIntervalDays() * ease)));
            }
            progress.setRepetitions(repetitions + 1);
            ease = ease + (0.1f - (5 - q) * (0.08f + (5 - q) * 0.02f));
            if (ease < 1.3f) {
                ease = 1.3f;
            }
            progress.setEaseFactor(ease);
        }

        progress.setNextReviewDate(LocalDate.now().plusDays(progress.getIntervalDays()));
    }

    public static String masteryLevel(UserWordProgress progress) {
        if (progress.getRepetitions() >= 3 && progress.getIntervalDays() >= 6) {
            return "MASTERED";
        }
        if (progress.getRepetitions() > 0) {
            return "LEARNING";
        }
        return "NEW";
    }
}
