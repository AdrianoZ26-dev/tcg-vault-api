package com.joyfe.tcgvault.dto;

import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.TcgGame;

// status es el estado con el que entran todas las cartas de la colección
public record ImportRequest(TcgGame game, String setId, CardStatus status) {
}
