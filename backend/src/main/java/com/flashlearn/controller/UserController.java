package com.flashlearn.controller;

import com.flashlearn.dto.LanguageUpdateRequest;
import com.flashlearn.dto.UpdateUserRequest;
import com.flashlearn.dto.UserResponse;
import com.flashlearn.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser() {
        return userService.getCurrentUser();
    }

    @PutMapping("/language")
    public UserResponse updateLanguage(@Valid @RequestBody LanguageUpdateRequest request) {
        return userService.updateLanguage(request);
    }

    @PutMapping("/me")
    public UserResponse updateProfile(@Valid @RequestBody UpdateUserRequest request) {
        return userService.updateProfile(request);
    }
}
