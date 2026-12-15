package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.CardFact;
import com.joyfe.tcgvault.model.CardText;

import java.util.List;

public record CardDetailsResponse(Long cardId, List<CardFact> facts, List<CardText> texts, String description,
                                  String language) {
}
