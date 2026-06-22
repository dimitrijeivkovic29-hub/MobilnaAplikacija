package com.flashlearn.mapper;

import com.flashlearn.dto.UserResponse;
import com.flashlearn.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user, long favoriteCount) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setSelectedLanguage(user.getSelectedLanguage());
        response.setCreatedAt(user.getCreatedAt());
        response.setFavoriteCount(favoriteCount);
        return response;
    }
}
