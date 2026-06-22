package com.flashlearn.service;

import com.flashlearn.dto.FavoriteWordDTO;
import com.flashlearn.entity.Category;
import com.flashlearn.entity.Language;
import com.flashlearn.entity.WordTranslation;
import com.flashlearn.repository.WordTranslationRepository;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class BilingualWordAssembler {

    private BilingualWordAssembler() {
    }

    public static List<FavoriteWordDTO> buildOrdered(
            List<Long> wordIdsInOrder,
            Language learningLanguage,
            Function<Long, Category> categoryForWordId,
            WordTranslationRepository translationRepository) {
        if (wordIdsInOrder.isEmpty()) {
            return List.of();
        }

        Set<Language> languages = languagesFor(learningLanguage);
        List<WordTranslation> translations = translationRepository.findByWordIdInAndLanguageIn(
                wordIdsInOrder, languages);

        Map<Long, Map<Language, String>> textByWordAndLang = translations.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getWord().getId(),
                        Collectors.toMap(WordTranslation::getLanguage, WordTranslation::getText, (a, b) -> a)));

        List<FavoriteWordDTO> result = new ArrayList<>();
        for (Long wordId : wordIdsInOrder) {
            Map<Language, String> texts = textByWordAndLang.get(wordId);
            if (texts == null) {
                continue;
            }
            String learningText = texts.get(learningLanguage);
            if (learningText == null) {
                continue;
            }
            String englishText = learningLanguage == Language.EN
                    ? null
                    : texts.get(Language.EN);
            result.add(new FavoriteWordDTO(
                    wordId,
                    learningText,
                    englishText,
                    categoryForWordId.apply(wordId)));
        }
        return result;
    }

    public static List<Long> distinctWordIdsFromSearch(List<WordTranslation> matches) {
        Set<Long> ids = new LinkedHashSet<>();
        for (WordTranslation match : matches) {
            ids.add(match.getWord().getId());
        }
        return List.copyOf(ids);
    }

    public static Set<Language> languagesFor(Language learningLanguage) {
        if (learningLanguage == Language.EN) {
            return Set.of(Language.EN);
        }
        return Set.of(learningLanguage, Language.EN);
    }

    public static Set<Language> searchLanguagesFor(Language learningLanguage) {
        return languagesFor(learningLanguage);
    }
}
