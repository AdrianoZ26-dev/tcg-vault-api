package com.joyfe.tcgvault.service;

import com.joyfe.tcgvault.dto.CardDetailsResponse;
import com.joyfe.tcgvault.dto.CardPriceRequest;
import com.joyfe.tcgvault.dto.CardRequest;
import com.joyfe.tcgvault.dto.CardResponse;
import com.joyfe.tcgvault.dto.CardStatusRequest;
import com.joyfe.tcgvault.exception.CardNotFoundException;
import com.joyfe.tcgvault.exception.CardNumberAlreadyExistsException;
import com.joyfe.tcgvault.exception.ExpansionNotFoundException;
import com.joyfe.tcgvault.exception.InvalidCardException;
import com.joyfe.tcgvault.mapper.CardMapper;
import com.joyfe.tcgvault.model.Card;
import com.joyfe.tcgvault.model.CardDetails;
import com.joyfe.tcgvault.model.CardSheet;
import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.Expansion;
import com.joyfe.tcgvault.model.Rarity;
import com.joyfe.tcgvault.repository.CardRepository;
import com.joyfe.tcgvault.repository.CardSheetRepository;
import com.joyfe.tcgvault.repository.ExpansionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final CardSheetRepository cardSheetRepository;
    private final ExpansionRepository expansionRepository;
    private final CollectionService collectionService;
    private final CardMapper cardMapper;

    public CardService(CardRepository cardRepository, CardSheetRepository cardSheetRepository,
                       ExpansionRepository expansionRepository, CollectionService collectionService,
                       CardMapper cardMapper) {
        this.cardRepository = cardRepository;
        this.cardSheetRepository = cardSheetRepository;
        this.expansionRepository = expansionRepository;
        this.collectionService = collectionService;
        this.cardMapper = cardMapper;
    }

    // Los dos filtros son opcionales y se pueden juntar: el que llega a null no filtra
    public List<CardResponse> findAll(Rarity rarity, Long expansionId, Long userId) {
        List<Card> cards = expansionId == null
                ? cardRepository.findAllByOrderById()
                : cardRepository.findByExpansionIdOrderById(expansionId);
        return toResponses(cards.stream()
                .filter(card -> rarity == null || card.getRarity() == rarity)
                .toList(), userId);
    }

    public CardResponse findById(Long id, Long userId) {
        return toResponse(getCard(id), userId);
    }

    // Una carta creada a mano no tiene ficha: se devuelve vacía
    public CardDetailsResponse findDetails(Long id) {
        getCard(id);
        CardDetails details = cardSheetRepository.findById(id)
                .map(CardSheet::getDetails)
                .orElse(CardDetails.EMPTY);
        return new CardDetailsResponse(id, details.facts(), details.texts(), details.description(),
                details.language());
    }

    public List<CardResponse> findByExpansion(Long expansionId, Long userId) {
        getExpansion(expansionId);
        return toResponses(cardRepository.findByExpansionIdOrderById(expansionId), userId);
    }

    // El estado es solo para quien la crea: a los demás les falta
    @Transactional
    public CardResponse create(CardRequest request, Long userId) {
        Expansion expansion = getRequestedExpansion(request);
        validate(request, expansion);
        checkNumberIsFree(request, expansion);
        Card card = cardRepository.save(cardMapper.toModel(request, expansion));
        collectionService.changeStatus(userId, card.getId(), request.status());
        return toResponse(card, userId);
    }

    // PUT: cambia todos los datos de la carta por los que llegan
    @Transactional
    public CardResponse replace(Long id, CardRequest request, Long userId) {
        Card card = getCard(id);
        Expansion expansion = getRequestedExpansion(request);
        validate(request, expansion);
        // Si sigue en su sitio no se comprueba el número: lo está usando ella misma
        boolean samePlace = card.getCardNumber() == request.cardNumber()
                && card.getExpansion().getId().equals(expansion.getId());
        if (!samePlace) {
            checkNumberIsFree(request, expansion);
        }
        card.setName(request.name());
        card.setCardNumber(request.cardNumber());
        card.setRarity(request.rarity());
        card.setPrice(request.price());
        card.setImageFile(request.imageFile());
        card.setExpansion(expansion);
        collectionService.changeStatus(userId, id, request.status());
        return toResponse(card, userId);
    }

    // Dentro de la transacción, JPA detecta el cambio y hace el UPDATE al terminar: no hace falta save()
    @Transactional
    public CardResponse updatePrice(Long id, CardPriceRequest request, Long userId) {
        Card card = getCard(id);
        if (request.price() == null) {
            throw new InvalidCardException("El precio es obligatorio");
        }
        checkPrice(request.price());
        card.setPrice(request.price());
        return toResponse(card, userId);
    }

    // Solo cambia la colección del usuario, no la de los demás
    public CardResponse updateStatus(Long id, CardStatusRequest request, Long userId) {
        Card card = getCard(id);
        if (request.status() == null) {
            throw new InvalidCardException("El estado es obligatorio");
        }
        collectionService.changeStatus(userId, id, request.status());
        return toResponse(card, userId);
    }

    // Su ficha la borra MySQL (ON DELETE CASCADE en schema.sql)
    public void delete(Long id) {
        cardRepository.delete(getCard(id));
    }

    private CardResponse toResponse(Card card, Long userId) {
        return cardMapper.toResponse(card, collectionService.findStatus(userId, card.getId()));
    }

    private List<CardResponse> toResponses(List<Card> cards, Long userId) {
        Set<Long> ownedIds = collectionService.findOwnedCardIds(userId);
        return cards.stream()
                .map(card -> cardMapper.toResponse(card,
                        ownedIds.contains(card.getId()) ? CardStatus.OWNED : CardStatus.WANTED))
                .toList();
    }

    private Card getCard(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException(id));
    }

    private Expansion getExpansion(Long id) {
        return expansionRepository.findById(id)
                .orElseThrow(() -> new ExpansionNotFoundException(id));
    }

    private Expansion getRequestedExpansion(CardRequest request) {
        if (request.expansionId() == null) {
            throw new InvalidCardException("La expansión es obligatoria");
        }
        return getExpansion(request.expansionId());
    }

    private void validate(CardRequest request, Expansion expansion) {
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidCardException("El nombre es obligatorio");
        }
        if (request.rarity() == null || request.status() == null) {
            throw new InvalidCardException("La rareza y el estado son obligatorios");
        }
        checkPrice(request.price());
        if (request.cardNumber() < 1 || request.cardNumber() > expansion.getTotalCards()) {
            throw new InvalidCardException("El número de carta debe estar entre 1 y " + expansion.getTotalCards());
        }
    }

    private void checkPrice(double price) {
        if (price < 0) {
            throw new InvalidCardException("El precio no puede ser negativo");
        }
    }

    // Dentro de una expansión, el número identifica a la carta
    private void checkNumberIsFree(CardRequest request, Expansion expansion) {
        if (cardRepository.existsByExpansionIdAndCardNumber(expansion.getId(), request.cardNumber())) {
            throw new CardNumberAlreadyExistsException(request.cardNumber());
        }
    }
}
