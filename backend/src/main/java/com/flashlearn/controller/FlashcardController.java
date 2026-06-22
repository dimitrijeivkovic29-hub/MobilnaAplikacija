package com.flashlearn.controller;

import com.flashlearn.dto.FlashcardDTO;
import com.flashlearn.entity.Category;
import com.flashlearn.entity.Language;
import com.flashlearn.service.FlashcardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/flashcards")
public class FlashcardController {

    private final FlashcardService flashcardService;

    public FlashcardController(FlashcardService flashcardService) {
        this.flashcardService = flashcardService;
    }

    @GetMapping
    public List<FlashcardDTO> getFlashcards(
            @RequestParam Language from,
            @RequestParam Language to,
            @RequestParam Category category,
            @RequestParam(defaultValue = "false") boolean due) {
        if (due) {
            return flashcardService.getDueFlashcards(from, to, category);
        }
        return flashcardService.getFlashcards(from, to, category);
    }
}
