package com.joyfe.tcgvault.mapper;

import com.joyfe.tcgvault.dto.UserResponse;
import com.joyfe.tcgvault.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getDisplayName(), user.getFavoriteGame(), user.getMat(),
                user.getAvatarUrl(), user.getShowcase(), user.getRole());
    }
}
