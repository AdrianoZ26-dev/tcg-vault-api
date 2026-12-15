package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.MatColor;
import com.joyfe.tcgvault.model.Role;
import com.joyfe.tcgvault.model.TcgGame;

import java.util.List;

// Sin el hash de la contraseña: no debe salir de la API
public record UserResponse(
        Long id,
        String username,
        String displayName,
        TcgGame favoriteGame,
        MatColor mat,
        String avatarUrl,
        List<String> showcase,
        Role role) {
}
