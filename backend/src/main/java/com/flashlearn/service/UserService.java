package com.flashlearn.service;

import com.flashlearn.dto.LanguageUpdateRequest;
import com.flashlearn.dto.UpdateUserRequest;
import com.flashlearn.dto.UserResponse;
import com.flashlearn.entity.User;
import com.flashlearn.exception.ConflictException;
import com.flashlearn.exception.ResourceNotFoundException;
import com.flashlearn.mapper.UserMapper;
import com.flashlearn.repository.FavoriteRepository;
import com.flashlearn.repository.UserRepository;
import com.flashlearn.security.UserPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       FavoriteRepository favoriteRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse getCurrentUser() {
        User user = getAuthenticatedUser();
        long favoriteCount = favoriteRepository.countByUserId(user.getId());
        return UserMapper.toResponse(user, favoriteCount);
    }

    @Transactional
    public UserResponse updateLanguage(LanguageUpdateRequest request) {
        User user = getAuthenticatedUser();
        user.setSelectedLanguage(request.getLanguage());
        user = userRepository.save(user);
        long favoriteCount = favoriteRepository.countByUserId(user.getId());
        return UserMapper.toResponse(user, favoriteCount);
    }

    @Transactional
    public UserResponse updateProfile(UpdateUserRequest request) {
        User user = getAuthenticatedUser();

        if (userRepository.existsByUsernameAndIdNot(request.getUsername(), user.getId())) {
            throw new ConflictException("Username already taken");
        }
        if (userRepository.existsByEmailAndIdNot(request.getEmail(), user.getId())) {
            throw new ConflictException("Email already registered");
        }

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setSelectedLanguage(request.getLanguage());

        if (StringUtils.hasText(request.getNewPassword())) {
            if (request.getNewPassword().length() < 6) {
                throw new IllegalArgumentException("New password must be at least 6 characters");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        user = userRepository.save(user);
        long favoriteCount = favoriteRepository.countByUserId(user.getId());
        return UserMapper.toResponse(user, favoriteCount);
    }

    public User getAuthenticatedUser() {
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public Long getAuthenticatedUserId() {
        return getAuthenticatedUser().getId();
    }
}
