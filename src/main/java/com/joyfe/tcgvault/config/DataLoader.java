package com.joyfe.tcgvault.config;

import com.joyfe.tcgvault.model.Card;
import com.joyfe.tcgvault.model.CardSheet;
import com.joyfe.tcgvault.model.Expansion;
import com.joyfe.tcgvault.model.TcgGame;
import com.joyfe.tcgvault.repository.CardRepository;
import com.joyfe.tcgvault.repository.CardSheetRepository;
import com.joyfe.tcgvault.repository.ExpansionRepository;
import com.joyfe.tcgvault.service.CollectionService;
import com.joyfe.tcgvault.service.ImportService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;

// Solo actúa la primera vez, con la base de datos vacía: mete los datos de ejemplo y los que había en data/
@Component
@Order(1)
public class DataLoader implements CommandLineRunner {

    private static final String CARDS_FILE = "sample-data/cards.json";
    // Los datos de cada carta, con el nombre de su imagen como clave
    private static final String DETAILS_FILE = "sample-data/card-details.json";

    private final ExpansionRepository expansionRepository;
    private final CardRepository cardRepository;
    private final CardSheetRepository cardSheetRepository;
    private final JsonMapper jsonMapper;
    private final ImportService importService;
    private final OldDataImporter oldDataImporter;
    private final CollectionService collectionService;
    private final AdminLoader adminLoader;

    public DataLoader(ExpansionRepository expansionRepository, CardRepository cardRepository,
                      CardSheetRepository cardSheetRepository, JsonMapper jsonMapper, ImportService importService,
                      OldDataImporter oldDataImporter, CollectionService collectionService,
                      AdminLoader adminLoader) {
        this.expansionRepository = expansionRepository;
        this.cardRepository = cardRepository;
        this.cardSheetRepository = cardSheetRepository;
        this.jsonMapper = jsonMapper;
        this.importService = importService;
        this.oldDataImporter = oldDataImporter;
        this.collectionService = collectionService;
        this.adminLoader = adminLoader;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) throws IOException {
        if (expansionRepository.count() > 0) {
            return;
        }
        // Las cartas marcadas de ejemplo son solo del administrador. Los demás usuarios empiezan de cero
        oldDataImporter.importUsers();
        Long adminId = adminLoader.saveAdmin();

        saveExpansion("Base Set", "BS", TcgGame.POKEMON, 102, LocalDate.of(1999, 1, 9), false);
        saveExpansion("151", "MEW", TcgGame.POKEMON, 207, LocalDate.of(2023, 9, 22), true);
        saveExpansion("Romance Dawn", "OP01", TcgGame.ONE_PIECE, 121, LocalDate.of(2022, 12, 2), true);
        saveExpansion("Legend of Blue Eyes White Dragon", "LOB", TcgGame.YUGIOH, 126, LocalDate.of(2002, 3, 8), false);
        // Esta no tiene cartas: sirve para probar el borrado con 204
        saveExpansion("Limited Edition Alpha", "LEA", TcgGame.MAGIC, 295, LocalDate.of(1993, 8, 5), false);
        saveExpansion("Jungle", "JU", TcgGame.POKEMON, 64, LocalDate.of(1999, 6, 16), false);

        // Las cartas son muchas, así que están en un JSON y no escritas aquí
        try (InputStream file = new ClassPathResource(CARDS_FILE).getInputStream();
             InputStream detailsFile = new ClassPathResource(DETAILS_FILE).getInputStream()) {
            JsonNode details = jsonMapper.readTree(detailsFile);
            for (SampleCard sample : jsonMapper.readValue(file, SampleCard[].class)) {
                saveCard(sample, details.path(sample.imageFile()), adminId);
            }
        }
        oldDataImporter.importAll(adminId);
    }

    private void saveExpansion(String name, String code, TcgGame game, int totalCards,
                               LocalDate releaseDate, boolean inPrint) {
        expansionRepository.save(new Expansion(name, code, game, totalCards, releaseDate, inPrint, false));
    }

    private void saveCard(SampleCard sample, JsonNode details, Long adminId) {
        Expansion expansion = expansionRepository.findByCodeIgnoreCase(sample.expansionCode()).orElseThrow();
        Card card = cardRepository.save(new Card(sample.name(), sample.cardNumber(), sample.rarity(), sample.price(),
                sample.imageFile(), expansion));
        if (adminId != null) {
            collectionService.changeStatus(adminId, card.getId(), sample.status());
        }
        if (details.isObject()) {
            cardSheetRepository.save(new CardSheet(card.getId(),
                    importService.readDetails(expansion.getGame(), details)));
        }
    }
}
