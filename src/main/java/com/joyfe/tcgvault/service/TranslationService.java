package com.joyfe.tcgvault.service;

import com.joyfe.tcgvault.client.CatalogClient;
import com.joyfe.tcgvault.client.TranslatorClient;
import com.joyfe.tcgvault.dto.CardTranslationResponse;
import com.joyfe.tcgvault.exception.CardNotFoundException;
import com.joyfe.tcgvault.exception.CatalogUnavailableException;
import com.joyfe.tcgvault.exception.TranslationUnavailableException;
import com.joyfe.tcgvault.model.Card;
import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.CardSheet;
import com.joyfe.tcgvault.model.CardText;
import com.joyfe.tcgvault.model.CardTranslation;
import com.joyfe.tcgvault.model.SavedTranslation;
import com.joyfe.tcgvault.model.TcgGame;
import com.joyfe.tcgvault.repository.CardRepository;
import com.joyfe.tcgvault.repository.CardSheetRepository;
import com.joyfe.tcgvault.repository.TranslationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TranslationService {

    private final CardRepository cardRepository;
    private final CardSheetRepository cardSheetRepository;
    private final TranslationRepository translationRepository;
    private final List<CatalogClient> catalogClients;
    private final TranslatorClient translatorClient;

    public TranslationService(CardRepository cardRepository, CardSheetRepository cardSheetRepository,
                              TranslationRepository translationRepository,
                              List<CatalogClient> catalogClients, TranslatorClient translatorClient) {
        this.cardRepository = cardRepository;
        this.cardSheetRepository = cardSheetRepository;
        this.translationRepository = translationRepository;
        this.catalogClients = catalogClients;
        this.translatorClient = translatorClient;
    }

    public CardTranslationResponse translate(Long cardId) {
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new CardNotFoundException(cardId));
        CardDetails details = cardSheetRepository.findById(cardId)
                .map(CardSheet::getDetails)
                .orElse(CardDetails.EMPTY);
        CardTranslation translation = findTranslation(card, details);
        return new CardTranslationResponse(cardId, translation.texts(), translation.description(),
                translation.official());
    }

    // Por orden: ya está en español, ya la tradujimos, texto oficial y, si no hay, traductor automático
    private CardTranslation findTranslation(Card card, CardDetails details) {
        if ("es".equals(details.language()) || (details.texts().isEmpty() && details.description() == null)) {
            return new CardTranslation(details.texts(), details.description(), true);
        }
        // Sin imagen no hay clave para guardarla
        if (card.getImageFile() == null) {
            return translateAutomatically(details);
        }
        return translationRepository.findById(card.getImageFile()).map(SavedTranslation::getTranslation).orElseGet(() -> {
            CardTranslation translation = findOfficial(card, details)
                    .orElseGet(() -> translateAutomatically(details));
            translationRepository.save(new SavedTranslation(card.getImageFile(), translation));
            return translation;
        });
    }

    private Optional<CardTranslation> findOfficial(Card card, CardDetails details) {
        TcgGame game = card.getExpansion().getGame();
        return catalogClients.stream()
                .filter(client -> client.game() == game)
                .findFirst()
                .flatMap(client -> client.findSpanishDetails(card.getImageFile()))
                .filter(spanish -> isComplete(details, spanish))
                // A veces solo falta la descripción: entonces se queda la original
                .map(spanish -> new CardTranslation(spanish.texts(),
                        spanish.description() == null ? details.description() : spanish.description(), true));
    }

    // La ficha española solo sirve si tiene todos los textos de la original
    private boolean isComplete(CardDetails original, CardDetails spanish) {
        if (original.texts().size() != spanish.texts().size()) {
            return false;
        }
        for (int i = 0; i < original.texts().size(); i++) {
            CardText text = original.texts().get(i);
            CardText translated = spanish.texts().get(i);
            if ((text.name() != null && translated.name() == null)
                    || (text.text() != null && translated.text() == null)) {
                return false;
            }
        }
        return true;
    }

    // Los nombres de los ataques se dejan como están impresos en la carta
    private CardTranslation translateAutomatically(CardDetails details) {
        try {
            List<CardText> texts = details.texts().stream()
                    .map(text -> new CardText(text.kind(), text.name(), text.cost(), text.damage(),
                            text.text() == null ? null : translatorClient.toSpanish(text.text())))
                    .toList();
            String description = details.description() == null
                    ? null : translatorClient.toSpanish(details.description());
            return new CardTranslation(texts, description, false);
        } catch (CatalogUnavailableException exception) {
            throw new TranslationUnavailableException();
        }
    }
}
