package com.joyfe.tcgvault.service;

import com.joyfe.tcgvault.client.CatalogCard;
import com.joyfe.tcgvault.client.CatalogClient;
import com.joyfe.tcgvault.client.CatalogCollection;
import com.joyfe.tcgvault.client.ExternalApi;
import com.joyfe.tcgvault.dto.CatalogSetResponse;
import com.joyfe.tcgvault.dto.ExpansionResponse;
import com.joyfe.tcgvault.dto.ImportRequest;
import com.joyfe.tcgvault.dto.ImportResponse;
import com.joyfe.tcgvault.exception.CatalogSetNotFoundException;
import com.joyfe.tcgvault.exception.CatalogUnavailableException;
import com.joyfe.tcgvault.exception.ExpansionAlreadyExistsException;
import com.joyfe.tcgvault.exception.ExpansionNotFoundException;
import com.joyfe.tcgvault.exception.InvalidImportException;
import com.joyfe.tcgvault.mapper.ExpansionMapper;
import com.joyfe.tcgvault.model.Card;
import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.CardSheet;
import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.Expansion;
import com.joyfe.tcgvault.model.TcgGame;
import com.joyfe.tcgvault.repository.CardRepository;
import com.joyfe.tcgvault.repository.CardSheetRepository;
import com.joyfe.tcgvault.repository.ExpansionRepository;
import com.joyfe.tcgvault.repository.ImageStorage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
public class ImportService {

    private static final int PARALLEL_DOWNLOADS = 8;

    private final List<CatalogClient> catalogClients;
    private final ExternalApi externalApi;
    private final ImageStorage imageStorage;
    private final ExpansionRepository expansionRepository;
    private final CardRepository cardRepository;
    private final CardSheetRepository cardSheetRepository;
    private final CollectionService collectionService;
    private final ExpansionMapper expansionMapper;
    private final TransactionTemplate transaction;

    // Spring mete en la lista todas las clases que implementan CatalogClient
    public ImportService(List<CatalogClient> catalogClients, ExternalApi externalApi, ImageStorage imageStorage,
                         ExpansionRepository expansionRepository, CardRepository cardRepository,
                         CardSheetRepository cardSheetRepository, CollectionService collectionService,
                         ExpansionMapper expansionMapper, TransactionTemplate transaction) {
        this.catalogClients = catalogClients;
        this.externalApi = externalApi;
        this.imageStorage = imageStorage;
        this.expansionRepository = expansionRepository;
        this.cardRepository = cardRepository;
        this.cardSheetRepository = cardSheetRepository;
        this.collectionService = collectionService;
        this.expansionMapper = expansionMapper;
        this.transaction = transaction;
    }

    public List<CatalogSetResponse> findSets(TcgGame game) {
        Set<String> ownNames = expansionRepository.findAllByOrderById().stream()
                .filter(expansion -> expansion.getGame() == game)
                .map(Expansion::getName)
                .collect(Collectors.toSet());
        return getClient(game).findSets().stream()
                .map(set -> new CatalogSetResponse(set.setId(), set.name(), game, set.totalCards(), set.logoUrl(),
                        ownNames.contains(set.name())))
                .toList();
    }

    // synchronized: las importaciones van de una en una, para no crear dos veces la misma expansión
    public synchronized ImportResponse importCollection(ImportRequest request, Long userId) {
        if (request.game() == null || request.status() == null
                || request.setId() == null || request.setId().isBlank()) {
            throw new InvalidImportException("El juego, la colección y el estado son obligatorios");
        }
        CatalogCollection collection = getClient(request.game()).findCollection(request.setId());
        if (collection.cards().isEmpty()) {
            throw new CatalogSetNotFoundException();
        }
        if (expansionRepository.findByCodeIgnoreCase(collection.code()).isPresent()) {
            throw new ExpansionAlreadyExistsException(collection.code());
        }
        downloadImages(collection.cards());
        Expansion expansion = saveCollection(collection, request.status(), userId);
        int withoutImage = (int) collection.cards().stream().filter(card -> !hasImage(card)).count();
        return new ImportResponse(expansionMapper.toResponse(expansion), collection.cards().size(), withoutImage);
    }

    public List<ExpansionResponse> findImported() {
        return expansionRepository.findByImportedTrueOrderById().stream()
                .map(expansionMapper::toResponse)
                .toList();
    }

    // Deshace una importación: borra la expansión y todas sus cartas. Las imágenes se quedan por si se repite
    @Transactional
    public void deleteImport(Long expansionId) {
        Expansion expansion = expansionRepository.findById(expansionId)
                .filter(Expansion::isImported)
                .orElseThrow(() -> new ExpansionNotFoundException(expansionId));
        cardRepository.deleteByExpansionId(expansionId);
        expansionRepository.delete(expansion);
    }

    // Guarda la expansión y todas sus cartas en una transacción: o entra entera o no entra nada.
    // Las descargas quedan fuera, para no tener la base de datos esperando a internet
    // El estado es solo para quien la importa: a los demás les faltan todas
    public Expansion saveCollection(CatalogCollection collection, CardStatus status, Long userId) {
        return transaction.execute(action -> {
            int totalCards = collection.cards().stream().mapToInt(CatalogCard::cardNumber).max().orElse(1);
            Expansion expansion = expansionRepository.save(new Expansion(collection.name(), collection.code(),
                    collection.game(), totalCards, collection.releaseDate(), false, true));
            for (CatalogCard card : collection.cards()) {
                Card saved = cardRepository.save(new Card(card.name(), card.cardNumber(), card.rarity(), card.price(),
                        hasImage(card) ? card.imageFile() : null, expansion));
                if (userId != null) {
                    collectionService.changeStatus(userId, saved.getId(), status);
                }
                // Las colecciones importadas antes de tener fichas no las llevan
                if (card.details() != null) {
                    cardSheetRepository.save(new CardSheet(saved.getId(), card.details()));
                }
            }
            return expansion;
        });
    }

    public CardDetails readDetails(TcgGame game, JsonNode card) {
        return getClient(game).readDetails(card);
    }

    private boolean hasImage(CatalogCard card) {
        return card.imageFile() != null && imageStorage.hasImage(card.imageFile());
    }

    private void downloadImages(List<CatalogCard> cards) {
        // Al salir del try se espera a que terminen todas las descargas
        try (ExecutorService executor = Executors.newFixedThreadPool(PARALLEL_DOWNLOADS)) {
            cards.stream()
                    .filter(card -> card.imageFile() != null && !hasImage(card))
                    .forEach(card -> executor.submit(() -> downloadImage(card)));
        }
    }

    // Si falla una imagen, la carta se importa igualmente, pero sin imagen
    private void downloadImage(CatalogCard card) {
        try {
            imageStorage.saveImage(card.imageFile(), externalApi.get(byte[].class, card.imageUrl()));
        } catch (CatalogUnavailableException | CatalogSetNotFoundException exception) {
            System.err.println("Sin imagen: " + card.imageFile());
        }
    }

    private CatalogClient getClient(TcgGame game) {
        return catalogClients.stream()
                .filter(client -> client.game() == game)
                .findFirst()
                .orElseThrow(() -> new InvalidImportException("Todavía no se pueden importar cartas de " + game));
    }
}
