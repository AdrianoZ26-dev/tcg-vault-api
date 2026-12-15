package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.Rarity;
import com.joyfe.tcgvault.model.TcgGame;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Cartas de One Piece: https://optcgapi.com
@Component
public class OptcgClient implements CatalogClient {

    private static final String BASE_URL = "https://optcgapi.com/api";

    // La API responde en inglés: estos datos los enseñamos en español
    private static final Map<String, String> SPANISH = Map.ofEntries(
            Map.entry("Leader", "Líder"), Map.entry("Character", "Personaje"), Map.entry("Event", "Evento"),
            Map.entry("Stage", "Escenario"), Map.entry("Red", "Rojo"), Map.entry("Green", "Verde"),
            Map.entry("Blue", "Azul"), Map.entry("Purple", "Morado"), Map.entry("Black", "Negro"),
            Map.entry("Yellow", "Amarillo"), Map.entry("Slash", "Corte"), Map.entry("Strike", "Golpe"),
            Map.entry("Ranged", "Distancia"), Map.entry("Special", "Especial"), Map.entry("Wisdom", "Sabiduría"));

    private final ExternalApi externalApi;
    private final double usdToEur;

    // Esta API da los precios en dólares; el cambio se configura en application.yml
    public OptcgClient(ExternalApi externalApi, @Value("${tcg-vault.usd-to-eur}") double usdToEur) {
        this.externalApi = externalApi;
        this.usdToEur = usdToEur;
    }

    @Override
    public TcgGame game() {
        return TcgGame.ONE_PIECE;
    }

    @Override
    public List<CatalogSet> findSets() {
        List<CatalogSet> sets = new ArrayList<>();
        for (JsonNode set : externalApi.get(JsonNode.class, BASE_URL + "/allSets/")) {
            sets.add(new CatalogSet(set.path("set_id").asString(), set.path("set_name").asString(), null, null));
        }
        return sets;
    }

    @Override
    public CatalogCollection findCollection(String setId) {
        JsonNode response = externalApi.get(JsonNode.class, BASE_URL + "/sets/{id}/", setId);
        List<CatalogCard> cards = new ArrayList<>();
        for (JsonNode card : response) {
            String cardId = card.path("card_set_id").asString();
            // Las versiones alternativas tienen otro id de imagen (OP01-001_p1): no las importamos
            if (cardId.equals(card.path("card_image_id").asString())) {
                cards.add(toCard(card, cardId, cards.size() + 1));
            }
        }
        return new CatalogCollection(
                response.path(0).path("set_name").asString(),
                setId.replace("-", "").toUpperCase(),
                TcgGame.ONE_PIECE,
                null,
                cards);
    }

    private CatalogCard toCard(JsonNode card, String cardId, int position) {
        String number = cardId.substring(cardId.lastIndexOf('-') + 1);
        return new CatalogCard(
                card.path("card_name").asString().replaceAll(" \\(\\d+\\)$", ""),
                number.matches("\\d{1,4}") ? Integer.parseInt(number) : position,
                toRarity(card.path("rarity").asString()),
                card.path("market_price").asDouble(0) * usdToEur,
                card.path("card_image").asString(),
                cardId + ".jpg",
                readDetails(card));
    }

    @Override
    public CardDetails readDetails(JsonNode card) {
        return new DetailsBuilder()
                .fact("Clase", spanish(card, "card_type"))
                .fact("Color", spanish(card, "card_color"))
                .fact("Coste", DetailsBuilder.text(card, "card_cost"))
                .fact("Poder", DetailsBuilder.text(card, "card_power"))
                .fact("Vidas", DetailsBuilder.text(card, "life"))
                .fact("Contraataque", DetailsBuilder.text(card, "counter_amount"))
                .fact("Atributo", spanish(card, "attribute"))
                .fact("Grupo", DetailsBuilder.text(card, "sub_types"))
                .fact("Código", DetailsBuilder.text(card, "card_set_id"))
                .fact("Rareza en la carta", DetailsBuilder.text(card, "rarity"))
                .price("Precio más bajo en tienda", card.path("inventory_price"), usdToEur)
                .text("Efecto", null, List.of(), null, DetailsBuilder.text(card, "card_text"))
                .build();
    }

    // Hay cartas con dos valores ("Red Green", "Slash/Strike"): traduce palabra a palabra
    private String spanish(JsonNode card, String field) {
        String value = DetailsBuilder.text(card, field);
        if (value == null) {
            return null;
        }
        for (Map.Entry<String, String> entry : SPANISH.entrySet()) {
            value = value.replaceAll("\\b" + entry.getKey() + "\\b", entry.getValue());
        }
        return value;
    }

    private Rarity toRarity(String rarity) {
        return switch (rarity) {
            case "C" -> Rarity.COMMON;
            case "UC" -> Rarity.UNCOMMON;
            case "R", "L" -> Rarity.RARE;
            case "SEC" -> Rarity.SECRET_RARE;
            default -> Rarity.ULTRA_RARE;
        };
    }
}
