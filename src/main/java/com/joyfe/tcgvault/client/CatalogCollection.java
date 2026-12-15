package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.model.TcgGame;

import java.time.LocalDate;
import java.util.List;

public record CatalogCollection(
        String name,
        String code,
        TcgGame game,
        LocalDate releaseDate,
        List<CatalogCard> cards) {
}
