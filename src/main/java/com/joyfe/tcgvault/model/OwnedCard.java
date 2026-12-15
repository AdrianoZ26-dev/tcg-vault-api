package com.joyfe.tcgvault.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// "Este usuario tiene esta carta". Si no hay fila, le falta: por eso una cuenta nueva empieza de cero
@Entity
@Table(name = "owned_cards")
public class OwnedCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long cardId;

    protected OwnedCard() {
    }

    public OwnedCard(Long userId, Long cardId) {
        this.userId = userId;
        this.cardId = cardId;
    }

    public Long getCardId() {
        return cardId;
    }
}
