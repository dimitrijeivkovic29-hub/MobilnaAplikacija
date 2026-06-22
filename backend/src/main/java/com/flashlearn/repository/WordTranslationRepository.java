package com.flashlearn.repository;

import com.flashlearn.entity.Language;
import com.flashlearn.entity.WordTranslation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface WordTranslationRepository extends JpaRepository<WordTranslation, Long> {

    List<WordTranslation> findByWordIdInAndLanguageIn(Collection<Long> wordIds, Collection<Language> languages);

    @Query("SELECT wt FROM WordTranslation wt WHERE wt.word.id IN :wordIds AND wt.language = :language")
    List<WordTranslation> findByWordIdsAndLanguage(@Param("wordIds") Collection<Long> wordIds,
                                                   @Param("language") Language language);

    @Query("""
            SELECT wt FROM WordTranslation wt JOIN FETCH wt.word w
            WHERE wt.language = :language AND LOWER(wt.text) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY wt.text
            """)
    List<WordTranslation> searchByLanguageAndText(@Param("language") Language language, @Param("query") String query);

    @Query("""
            SELECT wt FROM WordTranslation wt JOIN FETCH wt.word w
            WHERE wt.language IN :languages AND LOWER(wt.text) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY wt.text
            """)
    List<WordTranslation> searchByLanguagesAndText(@Param("languages") Collection<Language> languages,
                                                   @Param("query") String query);
}
