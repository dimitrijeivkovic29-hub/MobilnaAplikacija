package com.flashlearn.controller;

import com.flashlearn.dto.FavoriteRequest;
import com.flashlearn.dto.FavoriteWordDTO;
import com.flashlearn.entity.Language;
import com.flashlearn.service.FavoriteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/add")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addFavorite(@Valid @RequestBody FavoriteRequest request) {
        favoriteService.addFavorite(request.getWordId());
    }

    @PostMapping("/remove")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@Valid @RequestBody FavoriteRequest request) {
        favoriteService.removeFavorite(request.getWordId());
    }

    @GetMapping("/user/{userId}")
    public List<FavoriteWordDTO> getUserFavorites(
            @PathVariable Long userId,
            @RequestParam Language language) {
        return favoriteService.getUserFavorites(userId, language);
    }
}
