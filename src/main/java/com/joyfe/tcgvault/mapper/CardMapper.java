package com.joyfe.tcgvault.mapper;

import com.joyfe.tcgvault.dto.CardRequest;
import com.joyfe.tcgvault.dto.CardResponse;
import com.joyfe.tcgvault.model.Card;
import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.Expansion;
import org.springframework.stereotype.Component;

@Component
public class CardMapper {

    private static final String IMAGES_PATH = "/images/cards/";

    public Card toModel(CardRequest request, Expansion expansion) {
        return new Card(
                request.name(),
                request.cardNumber(),
                request.rarity(),
                request.price(),
                request.imageFile(),
                expansion);
    }

    public CardResponse toResponse(Card card, CardStatus status) {
        return new CardResponse(
                card.getId(),
                card.getName(),
                card.getCardNumber(),
                card.getRarity(),
                card.getPrice(),
                status,
                toImageUrl(card.getImageFile()),
                card.getExpansion().getId(),
                card.getExpansion().getName());
    }

    // La imagen es opcional: sin archivo, la URL es null
    private String toImageUrl(String imageFile) {
        if (imageFile == null || imageFile.isBlank()) {
            return null;
        }
        return IMAGES_PATH + imageFile;
    }
}
