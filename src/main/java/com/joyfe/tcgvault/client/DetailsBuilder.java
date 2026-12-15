package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.CardFact;
import com.joyfe.tcgvault.model.CardText;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Va juntando la ficha de una carta y se salta los datos que la API no trae
class DetailsBuilder {

    private final List<CardFact> facts = new ArrayList<>();
    private final List<CardText> texts = new ArrayList<>();
    private String description;
    private String language = "en";

    DetailsBuilder fact(String label, String value) {
        if (value != null && !value.isBlank()) {
            facts.add(new CardFact(label, value));
        }
        return this;
    }

    DetailsBuilder price(String label, JsonNode price, double rate) {
        if (price.isNumber() && price.asDouble() > 0) {
            fact(label, String.format(Locale.of("es", "ES"), "%.2f €", price.asDouble() * rate));
        }
        return this;
    }

    DetailsBuilder text(String kind, String name, List<String> cost, String damage, String text) {
        if (name != null || text != null) {
            texts.add(new CardText(kind, name, cost, damage, text));
        }
        return this;
    }

    DetailsBuilder description(String value) {
        description = value;
        return this;
    }

    DetailsBuilder language(String value) {
        language = value;
        return this;
    }

    CardDetails build() {
        return new CardDetails(facts, texts, description, language);
    }

    // null si el campo no está, está vacío o trae la palabra "NULL"
    static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (value.isMissingNode() || value.isNull() || value.asString().isBlank()
                || value.asString().equalsIgnoreCase("null")) {
            return null;
        }
        return value.asString();
    }
}
