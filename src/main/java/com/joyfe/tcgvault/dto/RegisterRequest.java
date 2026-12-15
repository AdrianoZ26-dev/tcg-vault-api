package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.TcgGame;

public record RegisterRequest(String username, String password, TcgGame favoriteGame) {
}
