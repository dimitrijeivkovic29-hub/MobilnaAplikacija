package com.flashlearn.service;

import com.flashlearn.dto.FlashcardDTO;
import com.flashlearn.entity.Category;
import com.flashlearn.entity.Language;
import com.flashlearn.entity.User;
import com.flashlearn.entity.UserWordProgress;
import com.flashlearn.entity.Word;
import com.flashlearn.entity.WordTranslation;
import com.flashlearn.repository.UserWordProgressRepository;
import com.flashlearn.repository.WordRepository;
import com.flashlearn.repository.WordTranslationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FlashcardService {

    private final WordRepository wordRepository;
    private final WordTranslationRepository wordTranslationRepository;
    private final UserWordProgressRepository progressRepository;
    private final UserService userService;

    public FlashcardService(WordRepository wordRepository,
                            WordTranslationRepository wordTranslationRepository,
                            UserWordProgressRepository progressRepository,
                            UserService userService) {
        this.wordRepository = wordRepository;
        this.wordTranslationRepository = wordTranslationRepository;
        this.progressRepository = progressRepository;
        this.userService = userService;
    }

    public List<FlashcardDTO> getFlashcards(Language from, Language to, Category category) {
        return buildFlashcards(from, to, wordRepository.findByCategory(category), false, null);
    }

    public List<FlashcardDTO> getDueFlashcards(Language from, Language to, Category category) {
        User user = userService.getAuthenticatedUser();
        LocalDate today = LocalDate.now();
        List<Word> allInCategory = wordRepository.findByCategory(category);

        List<UserWordProgress> dueProgress = progressRepository.findDueByUserAndCategory(
                user.getId(), category, today);

        Set<Long> dueWordIds = new LinkedHashSet<>();
        dueProgress.stream()
                .sorted(Comparator.comparing(UserWordProgress::getNextReviewDate, Comparator.nullsFirst(Comparator.naturalOrder())))
                .forEach(p -> dueWordIds.add(p.getWord().getId()));

        for (Word word : allInCategory) {
            if (!dueWordIds.contains(word.getId())) {
                boolean hasProgress = progressRepository.findByUserIdAndWordId(user.getId(), word.getId()).isPresent();
                if (!hasProgress) {
                    dueWordIds.add(word.getId());
                }
            }
        }

        List<Word> orderedWords = dueWordIds.stream()
                .map(id -> allInCategory.stream().filter(w -> w.getId().equals(id)).findFirst().orElse(null))
                .filter(w -> w != null)
                .toList();

        List<FlashcardDTO> due = buildFlashcards(from, to, orderedWords, true, user.getId());
        if (!due.isEmpty()) {
            return due;
        }
        return getFlashcards(from, to, category);
    }

    private List<FlashcardDTO> buildFlashcards(Language from, Language to, List<Word> words, boolean includeMastery, Long userId) {
        if (words.isEmpty()) {
            return List.of();
        }

        List<Long> wordIds = words.stream().map(Word::getId).toList();
        List<WordTranslation> translations = wordTranslationRepository.findByWordIdInAndLanguageIn(
                wordIds, EnumSet.of(from, to));

        Map<Long, Map<Language, String>> translationMap = translations.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getWord().getId(),
                        Collectors.toMap(WordTranslation::getLanguage, WordTranslation::getText, (a, b) -> a)));

        Map<Long, UserWordProgress> progressMap = Map.of();
        if (includeMastery && userId != null) {
            progressMap = progressRepository.findByUserIdAndWordIdIn(userId, wordIds).stream()
                    .collect(Collectors.toMap(p -> p.getWord().getId(), p -> p));
        }

        List<FlashcardDTO> flashcards = new ArrayList<>();
        for (Word word : words) {
            Map<Language, String> langs = translationMap.get(word.getId());
            if (langs == null) {
                continue;
            }
            String front = langs.get(from);
            String back = langs.get(to);
            if (front != null && back != null) {
                FlashcardDTO dto = new FlashcardDTO(word.getId(), front, back, word.getCategory());
                UserWordProgress progress = progressMap.get(word.getId());
                if (progress != null) {
                    dto.setMasteryLevel(Sm2Service.masteryLevel(progress));
                } else {
                    dto.setMasteryLevel("NEW");
                }
                flashcards.add(dto);
            }
        }
        return flashcards;
    }
}
