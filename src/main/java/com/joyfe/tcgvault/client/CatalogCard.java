package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.Rarity;

// imageUrl es la dirección de la imagen en la API externa; imageFile, el nombre con el que la guardamos
public record CatalogCard(
        String name,
        int cardNumber,
        Rarity rarity,
        double price,
        String imageUrl,
        String imageFile,
        CardDetails details) {
}
