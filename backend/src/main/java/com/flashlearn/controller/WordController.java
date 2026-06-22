package com.flashlearn.controller;

import com.flashlearn.dto.WordSearchResultDTO;
import com.flashlearn.entity.Language;
import com.flashlearn.service.WordSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/words")
public class WordController {

    private final WordSearchService wordSearchService;

    public WordController(WordSearchService wordSearchService) {
        this.wordSearchService = wordSearchService;
    }

    @GetMapping("/search")
    public List<WordSearchResultDTO> search(
            @RequestParam String q,
            @RequestParam Language language) {
        return wordSearchService.search(q, language);
    }
}
