package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.exception.CatalogSetNotFoundException;
import com.joyfe.tcgvault.exception.CatalogUnavailableException;
import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.Rarity;
import com.joyfe.tcgvault.model.TcgGame;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Cartas de Pokémon: https://tcgdex.dev
@Component
public class TcgdexClient implements CatalogClient {

    private static final String BASE_URL = "https://api.tcgdex.net/v2/en";
    private static final String SPANISH_URL = "https://api.tcgdex.net/v2/es";
    private static final int PARALLEL_REQUESTS = 8;

    // La API responde en inglés: estos datos los enseñamos en español
    private static final Map<String, String> SPANISH = Map.ofEntries(
            Map.entry("Grass", "Planta"), Map.entry("Fire", "Fuego"), Map.entry("Water", "Agua"),
            Map.entry("Lightning", "Rayo"), Map.entry("Psychic", "Psíquico"), Map.entry("Fighting", "Lucha"),
            Map.entry("Darkness", "Oscura"), Map.entry("Metal", "Metálica"), Map.entry("Dragon", "Dragón"),
            Map.entry("Fairy", "Hada"), Map.entry("Colorless", "Incolora"),
            Map.entry("Pokemon", "Pokémon"), Map.entry("Trainer", "Entrenador"), Map.entry("Energy", "Energía"),
            Map.entry("Basic", "Básico"), Map.entry("Stage1", "Fase 1"), Map.entry("Stage2", "Fase 2"),
            Map.entry("Item", "Objeto"), Map.entry("Supporter", "Partidario"), Map.entry("Stadium", "Estadio"),
            Map.entry("Tool", "Herramienta"), Map.entry("Special", "Especial"), Map.entry("Normal", "Básica"),
            Map.entry("Ability", "Habilidad"), Map.entry("Pokemon Power", "Poder Pokémon"));
    private static final Map<String, String> VARIANTS = Map.of("normal", "normal", "holo", "holográfica",
            "reverse", "reverse", "firstEdition", "primera edición", "wPromo", "promocional");

    private final ExternalApi externalApi;

    public TcgdexClient(ExternalApi externalApi) {
        this.externalApi = externalApi;
    }

    @Override
    public TcgGame game() {
        return TcgGame.POKEMON;
    }

    @Override
    public List<CatalogSet> findSets() {
        List<CatalogSet> sets = new ArrayList<>();
        for (JsonNode set : externalApi.get(JsonNode.class, BASE_URL + "/sets")) {
            String logo = text(set, "logo");
            sets.add(new CatalogSet(
                    text(set, "id"),
                    text(set, "name"),
                    set.path("cardCount").path("total").asInt(),
                    logo == null ? null : logo + ".webp"));
        }
        return sets.reversed(); // las más nuevas, primero
    }

    @Override
    public CatalogCollection findCollection(String setId) {
        JsonNode set = externalApi.get(JsonNode.class, BASE_URL + "/sets/{id}", setId);
        String officialCode = text(set.path("abbreviation"), "official");
        String releaseDate = text(set, "releaseDate");
        return new CatalogCollection(
                text(set, "name"),
                officialCode == null ? text(set, "id").toUpperCase() : officialCode,
                TcgGame.POKEMON,
                releaseDate == null ? null : LocalDate.parse(releaseDate),
                findCards(set.path("cards")));
    }

    // La lista no trae rareza ni precio, así que pedimos cada carta: 8 a la vez para tardar menos
    private List<CatalogCard> findCards(JsonNode summaries) {
        try (ExecutorService executor = Executors.newFixedThreadPool(PARALLEL_REQUESTS)) {
            List<Future<JsonNode>> requests = new ArrayList<>();
            for (JsonNode summary : summaries) {
                String cardId = text(summary, "id");
                requests.add(executor.submit(
                        () -> externalApi.get(JsonNode.class, BASE_URL + "/cards/{id}", cardId)));
            }
            List<CatalogCard> cards = new ArrayList<>();
            for (Future<JsonNode> request : requests) {
                cards.add(toCard(request.get(), cards.size() + 1));
            }
            return cards;
        } catch (ExecutionException exception) {
            throw new CatalogUnavailableException("La API externa ha fallado a mitad de la descarga");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new CatalogUnavailableException("Se ha interrumpido la descarga");
        }
    }

    // Algunos números no son numéricos (por ejemplo "TG01"): entonces usamos la posición en la lista
    private CatalogCard toCard(JsonNode card, int position) {
        String number = text(card, "localId");
        String image = text(card, "image");
        return new CatalogCard(
                text(card, "name"),
                number != null && number.matches("\\d{1,4}") ? Integer.parseInt(number) : position,
                toRarity(text(card, "rarity")),
                card.path("pricing").path("cardmarket").path("trend").asDouble(0),
                image == null ? null : image + "/high.webp",
                image == null ? null : text(card, "id") + ".webp",
                readDetails(card));
    }

    @Override
    public CardDetails readDetails(JsonNode card) {
        DetailsBuilder details = new DetailsBuilder()
                .fact("Clase", spanish(text(card, "category")))
                .fact("Tipo", String.join(", ", spanishList(card.path("types"))))
                .fact("PS", text(card, "hp"))
                .fact("Etapa", spanish(text(card, "stage")))
                .fact("Sufijo", text(card, "suffix"))
                .fact("Evoluciona de", text(card, "evolveFrom"))
                .fact("Nivel", text(card, "level"))
                .fact("Clase de entrenador", spanish(text(card, "trainerType")))
                .fact("Clase de energía", spanish(text(card, "energyType")))
                .fact("Debilidad", typeValues(card.path("weaknesses")))
                .fact("Resistencia", typeValues(card.path("resistances")))
                .fact("Coste de retirada", text(card, "retreat"))
                .fact("Número de Pokédex", join(card.path("dexId")))
                .fact("Rareza en la carta", text(card, "rarity"))
                .fact("Ilustración", text(card, "illustrator"))
                .fact("Versiones", findVariants(card.path("variants")))
                .fact("Marca de regulación", text(card, "regulationMark"))
                .fact("Formatos en los que es legal", findFormats(card.path("legal")));
        JsonNode prices = card.path("pricing").path("cardmarket");
        details.price("Precio más bajo", prices.path("low"), 1)
                .price("Precio medio", prices.path("avg"), 1)
                .price("Precio medio de 30 días", prices.path("avg30"), 1)
                .price("Precio holográfica", prices.path("trend-holo"), 1);

        for (JsonNode ability : card.path("abilities")) {
            details.text(spanish(text(ability, "type")), text(ability, "name"), List.of(), null,
                    text(ability, "effect"));
        }
        for (JsonNode attack : card.path("attacks")) {
            details.text("Ataque", text(attack, "name"), spanishList(attack.path("cost")), text(attack, "damage"),
                    text(attack, "effect"));
        }
        details.text("Objeto equipado", text(card.path("item"), "name"), List.of(), null,
                text(card.path("item"), "effect"));
        details.text("Efecto", null, List.of(), null, text(card, "effect"));
        // En español la API escribe "Pokémon"; en inglés, "Pokemon"
        return details.description(text(card, "description"))
                .language(SPANISH.containsKey(text(card, "category")) ? "en" : "es")
                .build();
    }

    // La misma carta en español. Las antiguas existen, pero casi sin textos
    @Override
    public Optional<CardDetails> findSpanishDetails(String imageFile) {
        try {
            String cardId = imageFile.replace(".webp", "");
            return Optional.of(readDetails(externalApi.get(JsonNode.class, SPANISH_URL + "/cards/{id}", cardId)));
        } catch (CatalogSetNotFoundException exception) {
            return Optional.empty();
        }
    }

    private String findVariants(JsonNode variants) {
        return String.join(", ", variants.propertyNames().stream()
                .filter(name -> variants.path(name).asBoolean(false))
                .map(name -> VARIANTS.getOrDefault(name, name))
                .toList());
    }

    private String findFormats(JsonNode legal) {
        if (legal.isMissingNode()) {
            return null;
        }
        List<String> formats = new ArrayList<>();
        if (legal.path("standard").asBoolean(false)) {
            formats.add("Estándar");
        }
        if (legal.path("expanded").asBoolean(false)) {
            formats.add("Expandido");
        }
        return formats.isEmpty() ? "Ninguno" : String.join(", ", formats);
    }

    // Debilidades y resistencias: "Fuego ×2"
    private String typeValues(JsonNode values) {
        List<String> result = new ArrayList<>();
        for (JsonNode value : values) {
            String amount = text(value, "value");
            result.add(spanish(text(value, "type")) + (amount == null ? "" : " " + amount));
        }
        return String.join(", ", result);
    }

    private String join(JsonNode values) {
        List<String> result = new ArrayList<>();
        for (JsonNode value : values) {
            result.add(value.asString());
        }
        return String.join(", ", result);
    }

    private List<String> spanishList(JsonNode values) {
        List<String> result = new ArrayList<>();
        for (JsonNode value : values) {
            result.add(spanish(value.asString()));
        }
        return result;
    }

    private String spanish(String value) {
        return value == null ? null : SPANISH.getOrDefault(value, value);
    }

    private Rarity toRarity(String rarity) {
        String value = rarity == null ? "none" : rarity.toLowerCase();
        return switch (value) {
            case "none", "common", "one diamond" -> Rarity.COMMON;
            case "uncommon", "two diamond" -> Rarity.UNCOMMON;
            case "rare", "rare holo", "holo rare", "three diamond" -> Rarity.RARE;
            default -> value.matches(".*(secret|hyper|special illustration|crown).*")
                    ? Rarity.SECRET_RARE
                    : Rarity.ULTRA_RARE;
        };
    }

    private String text(JsonNode node, String field) {
        return DetailsBuilder.text(node, field);
    }
}
