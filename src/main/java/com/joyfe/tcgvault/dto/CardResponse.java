package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.Rarity;

// expansionName e imageUrl no están en el modelo: los añade el mapper
public record CardResponse(
        Long id,
        String name,
        int cardNumber,
        Rarity rarity,
        double price,
        CardStatus status,
        String imageUrl,
        Long expansionId,
        String expansionName) {
}
