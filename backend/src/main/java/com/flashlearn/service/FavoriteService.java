package com.flashlearn.service;

import com.flashlearn.dto.FavoriteWordDTO;
import com.flashlearn.entity.Favorite;
import com.flashlearn.entity.Language;
import com.flashlearn.entity.User;
import com.flashlearn.entity.Word;
import com.flashlearn.exception.ForbiddenException;
import com.flashlearn.exception.ResourceNotFoundException;
import com.flashlearn.repository.FavoriteRepository;
import com.flashlearn.repository.UserRepository;
import com.flashlearn.repository.WordRepository;
import com.flashlearn.repository.WordTranslationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final WordRepository wordRepository;
    private final WordTranslationRepository wordTranslationRepository;
    private final UserService userService;

    public FavoriteService(FavoriteRepository favoriteRepository,
                           UserRepository userRepository,
                           WordRepository wordRepository,
                           WordTranslationRepository wordTranslationRepository,
                           UserService userService) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.wordRepository = wordRepository;
        this.wordTranslationRepository = wordTranslationRepository;
        this.userService = userService;
    }

    @Transactional
    public void addFavorite(Long wordId) {
        User user = userService.getAuthenticatedUser();
        Word word = wordRepository.findById(wordId)
                .orElseThrow(() -> new ResourceNotFoundException("Word not found"));

        if (favoriteRepository.existsByUserIdAndWordId(user.getId(), wordId)) {
            return;
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setWord(word);
        favoriteRepository.save(favorite);
    }

    @Transactional
    public void removeFavorite(Long wordId) {
        Long userId = userService.getAuthenticatedUserId();
        favoriteRepository.deleteByUserIdAndWordId(userId, wordId);
    }

    public List<FavoriteWordDTO> getUserFavorites(Long userId, Language language) {
        Long authenticatedUserId = userService.getAuthenticatedUserId();
        if (!authenticatedUserId.equals(userId)) {
            throw new ForbiddenException("Access denied to other user's favorites");
        }

        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Favorite> favorites = favoriteRepository.findByUserIdWithWord(userId);
        if (favorites.isEmpty()) {
            return List.of();
        }

        List<Long> wordIds = favorites.stream()
                .map(f -> f.getWord().getId())
                .toList();

        return BilingualWordAssembler.buildOrdered(
                wordIds,
                language,
                wordId -> favorites.stream()
                        .filter(f -> f.getWord().getId().equals(wordId))
                        .findFirst()
                        .map(f -> f.getWord().getCategory())
                        .orElseThrow(),
                wordTranslationRepository);
    }
}
