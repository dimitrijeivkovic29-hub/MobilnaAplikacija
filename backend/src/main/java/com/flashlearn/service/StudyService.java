package com.flashlearn.service;

import com.flashlearn.dto.ReviewRequest;
import com.flashlearn.entity.ReviewDifficulty;
import com.flashlearn.entity.User;
import com.flashlearn.entity.UserWordProgress;
import com.flashlearn.entity.Word;
import com.flashlearn.exception.ResourceNotFoundException;
import com.flashlearn.repository.UserWordProgressRepository;
import com.flashlearn.repository.WordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudyService {

    private final UserWordProgressRepository progressRepository;
    private final WordRepository wordRepository;
    private final UserService userService;
    private final Sm2Service sm2Service;

    public StudyService(UserWordProgressRepository progressRepository,
                        WordRepository wordRepository,
                        UserService userService,
                        Sm2Service sm2Service) {
        this.progressRepository = progressRepository;
        this.wordRepository = wordRepository;
        this.userService = userService;
        this.sm2Service = sm2Service;
    }

    @Transactional
    public void recordReview(ReviewRequest request) {
        User user = userService.getAuthenticatedUser();
        Word word = wordRepository.findById(request.getWordId())
                .orElseThrow(() -> new ResourceNotFoundException("Word not found"));

        UserWordProgress progress = progressRepository.findByUserIdAndWordId(user.getId(), word.getId())
                .orElseGet(() -> {
                    UserWordProgress p = new UserWordProgress();
                    p.setUser(user);
                    p.setWord(word);
                    return p;
                });

        int quality = toSm2Quality(request.getDifficulty());
        sm2Service.applyReview(progress, quality);
        progress.setLastDifficulty(request.getDifficulty());
        progressRepository.save(progress);
    }

    private int toSm2Quality(ReviewDifficulty difficulty) {
        return switch (difficulty) {
            case HARD -> 2;
            case GOOD -> 4;
            case EASY -> 5;
        };
    }
}
