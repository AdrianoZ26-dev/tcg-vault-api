package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.TcgGame;

import java.time.LocalDate;

public record ExpansionResponse(
        Long id,
        String name,
        String code,
        TcgGame game,
        int totalCards,
        LocalDate releaseDate,
        boolean inPrint) {
}
