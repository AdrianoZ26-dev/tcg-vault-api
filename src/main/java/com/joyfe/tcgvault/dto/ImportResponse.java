package com.joyfe.tcgvault.dto;

public record ImportResponse(ExpansionResponse expansion, int importedCards, int cardsWithoutImage) {
}
