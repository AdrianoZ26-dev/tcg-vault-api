package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.TcgGame;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Optional;

// Cada API externa tiene su implementación. Para añadir otro juego basta con crear otra clase
public interface CatalogClient {

    TcgGame game();

    List<CatalogSet> findSets();

    CatalogCollection findCollection(String setId);

    // Convierte la carta tal como la da la API externa en nuestra ficha
    CardDetails readDetails(JsonNode card);

    // Ficha oficial en español, si la API la tiene
    default Optional<CardDetails> findSpanishDetails(String imageFile) {
        return Optional.empty();
    }
}
