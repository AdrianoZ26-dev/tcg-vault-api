package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.TcgGame;

import java.time.LocalDate;

// Lo que envía el cliente: sin id, porque lo genera la base de datos
public record ExpansionRequest(
        String name,
        String code,
        TcgGame game,
        int totalCards,
        LocalDate releaseDate,
        boolean inPrint) {
}
