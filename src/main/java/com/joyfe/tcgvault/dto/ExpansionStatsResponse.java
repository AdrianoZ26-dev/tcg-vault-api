package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.Rarity;

import java.util.Map;

// collectedCards y collectedValue no cuentan las cartas WANTED, porque aún no se tienen
public record ExpansionStatsResponse(
        Long expansionId,
        String expansionName,
        int totalCards,
        long collectedCards,
        double collectedValue,
        Map<Rarity, Long> cardsByRarity) {
}
