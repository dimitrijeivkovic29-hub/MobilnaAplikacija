package com.flashlearn.service;

import com.flashlearn.dto.FavoriteWordDTO;
import com.flashlearn.entity.Language;
import com.flashlearn.entity.ReviewDifficulty;
import com.flashlearn.entity.User;
import com.flashlearn.entity.UserWordProgress;
import com.flashlearn.repository.UserWordProgressRepository;
import com.flashlearn.repository.WordTranslationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarkedWordService {

    private final UserWordProgressRepository progressRepository;
    private final WordTranslationRepository wordTranslationRepository;
    private final UserService userService;

    public MarkedWordService(UserWordProgressRepository progressRepository,
                             WordTranslationRepository wordTranslationRepository,
                             UserService userService) {
        this.progressRepository = progressRepository;
        this.wordTranslationRepository = wordTranslationRepository;
        this.userService = userService;
    }

    public List<FavoriteWordDTO> getMarkedWords(ReviewDifficulty difficulty, Language language) {
        User user = userService.getAuthenticatedUser();
        List<UserWordProgress> progressList = progressRepository.findByUserIdAndLastDifficulty(
                user.getId(), difficulty);
        if (progressList.isEmpty()) {
            return List.of();
        }

        List<Long> wordIds = progressList.stream()
                .map(p -> p.getWord().getId())
                .toList();

        return BilingualWordAssembler.buildOrdered(
                wordIds,
                language,
                wordId -> progressList.stream()
                        .filter(p -> p.getWord().getId().equals(wordId))
                        .findFirst()
                        .map(p -> p.getWord().getCategory())
                        .orElseThrow(),
                wordTranslationRepository);
    }

    public long countMarked(ReviewDifficulty difficulty) {
        User user = userService.getAuthenticatedUser();
        return progressRepository.countByUserIdAndLastDifficulty(user.getId(), difficulty);
    }
}
