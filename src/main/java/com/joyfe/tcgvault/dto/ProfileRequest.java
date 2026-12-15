package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.MatColor;
import com.joyfe.tcgvault.model.TcgGame;

import java.util.List;

public record ProfileRequest(
        String displayName,
        TcgGame favoriteGame,
        MatColor mat,
        String avatarUrl,
        List<String> showcase) {
}
