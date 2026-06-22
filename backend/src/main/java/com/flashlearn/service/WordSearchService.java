package com.flashlearn.service;

import com.flashlearn.dto.WordSearchResultDTO;
import com.flashlearn.entity.Language;
import com.flashlearn.entity.WordTranslation;
import com.flashlearn.repository.WordTranslationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class WordSearchService {

    private final WordTranslationRepository wordTranslationRepository;

    public WordSearchService(WordTranslationRepository wordTranslationRepository) {
        this.wordTranslationRepository = wordTranslationRepository;
    }

    public List<WordSearchResultDTO> search(String query, Language learningLanguage) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String trimmed = query.trim();
        List<WordTranslation> matches = wordTranslationRepository.searchByLanguagesAndText(
                BilingualWordAssembler.searchLanguagesFor(learningLanguage), trimmed);

        List<Long> wordIds = BilingualWordAssembler.distinctWordIdsFromSearch(matches);
        Map<Long, com.flashlearn.entity.Category> categoryByWordId = matches.stream()
                .collect(Collectors.toMap(
                        m -> m.getWord().getId(),
                        m -> m.getWord().getCategory(),
                        (a, b) -> a));
        return BilingualWordAssembler.buildOrdered(
                wordIds,
                learningLanguage,
                categoryByWordId::get,
                wordTranslationRepository
        ).stream()
                .map(dto -> new WordSearchResultDTO(
                        dto.getWordId(),
                        dto.getText(),
                        dto.getEnglishText(),
                        dto.getCategory()))
                .toList();
    }
}
