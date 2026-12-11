package com.fire.firesimulator.dto;

import com.fire.firesimulator.model.User;

public record UserResponse(
        Long id,
        String username,
        String email,
        boolean guest
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isGuest()
        );
    }
}