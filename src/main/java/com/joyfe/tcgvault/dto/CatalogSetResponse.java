package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.TcgGame;

// Colección que se puede importar. totalCards y logoUrl son null si la API externa no los da
public record CatalogSetResponse(
        String setId,
        String name,
        TcgGame game,
        Integer totalCards,
        String logoUrl,
        boolean imported) {
}
