package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.CardText;

import java.util.List;

public record CardTranslationResponse(Long cardId, List<CardText> texts, String description, boolean official) {
}
