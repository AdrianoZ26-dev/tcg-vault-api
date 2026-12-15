package com.joyfe.tcgvault.service;

import com.joyfe.tcgvault.dto.ProfileRequest;
import com.joyfe.tcgvault.dto.UserResponse;
import com.joyfe.tcgvault.exception.InvalidUserException;
import com.joyfe.tcgvault.exception.OwnAccountException;
import com.joyfe.tcgvault.exception.UserNotFoundException;
import com.joyfe.tcgvault.mapper.UserMapper;
import com.joyfe.tcgvault.model.Role;
import com.joyfe.tcgvault.model.User;
import com.joyfe.tcgvault.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private static final int MAX_NAME_LENGTH = 30;
    private static final int MAX_SHOWCASE_CARDS = 3;
    private static final String CARD_IMAGE = "/images/cards/[A-Za-z0-9._-]+";

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserResponse findProfile(User user) {
        return userMapper.toResponse(user);
    }

    public UserResponse updateProfile(User user, ProfileRequest request) {
        validate(request);
        user.setDisplayName(request.displayName().trim());
        user.setFavoriteGame(request.favoriteGame());
        user.setMat(request.mat());
        user.setAvatarUrl(request.avatarUrl());
        user.setShowcase(request.showcase());
        return userMapper.toResponse(userRepository.save(user));
    }

    public List<UserResponse> findAll() {
        return userRepository.findAllByOrderById().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public UserResponse changeRole(User admin, Long id, Role role) {
        if (role == null) {
            throw new InvalidUserException("El rol es obligatorio");
        }
        User user = getOtherUser(admin, id);
        user.setRole(role);
        return userMapper.toResponse(userRepository.save(user));
    }

    public void delete(User admin, Long id) {
        getOtherUser(admin, id);
        userRepository.deleteById(id);
    }

    // Un admin no puede tocar su propia cuenta: así siempre queda al menos uno
    private User getOtherUser(User admin, Long id) {
        if (admin.getId().equals(id)) {
            throw new OwnAccountException();
        }
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    private void validate(ProfileRequest request) {
        String name = request.displayName();
        if (name == null || name.isBlank() || name.trim().length() > MAX_NAME_LENGTH) {
            throw new InvalidUserException("El nombre debe tener entre 1 y 30 caracteres");
        }
        if (request.favoriteGame() == null || request.mat() == null) {
            throw new InvalidUserException("El juego favorito y el tapete son obligatorios");
        }
        List<String> showcase = request.showcase();
        if (showcase == null || showcase.size() > MAX_SHOWCASE_CARDS) {
            throw new InvalidUserException("En la vitrina caben 3 cartas como máximo");
        }
        // Solo imágenes de nuestras cartas, no direcciones de otras webs
        boolean avatarIsCard = request.avatarUrl() == null || request.avatarUrl().matches(CARD_IMAGE);
        if (!avatarIsCard || !showcase.stream().allMatch(url -> url != null && url.matches(CARD_IMAGE))) {
            throw new InvalidUserException("Las imágenes tienen que ser de cartas de la colección");
        }
    }
}
