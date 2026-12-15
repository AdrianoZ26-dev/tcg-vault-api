package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.Rarity;

public record CardRequest(
        String name,
        int cardNumber,
        Rarity rarity,
        double price,
        CardStatus status,
        String imageFile,
        Long expansionId) {
}
