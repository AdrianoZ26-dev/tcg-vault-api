package com.joyfe.tcgvault.config;

import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.Rarity;

// Una línea de sample-data/cards.json: guarda el código de la expansión porque los ids se generan al arrancar
record SampleCard(
        String expansionCode,
        String name,
        int cardNumber,
        Rarity rarity,
        double price,
        CardStatus status,
        String imageFile) {
}
