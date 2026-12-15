package com.joyfe.tcgvault.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// Fila con la ficha de una carta. Va en otra tabla para que listar las cartas siga siendo ligero.
// Es JSON porque cada juego tiene datos distintos y nunca buscamos dentro
@Entity
@Table(name = "card_sheets")
public class CardSheet {

    @Id
    private Long cardId;
    @JdbcTypeCode(SqlTypes.JSON)
    private CardDetails details;

    protected CardSheet() {
    }

    public CardSheet(Long cardId, CardDetails details) {
        this.cardId = cardId;
        this.details = details;
    }

    public CardDetails getDetails() {
        return details;
    }
}
