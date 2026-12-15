package com.joyfe.tcgvault.service;

import com.joyfe.tcgvault.dto.ExpansionRequest;
import com.joyfe.tcgvault.dto.ExpansionResponse;
import com.joyfe.tcgvault.dto.ExpansionStatsResponse;
import com.joyfe.tcgvault.exception.ExpansionAlreadyExistsException;
import com.joyfe.tcgvault.exception.ExpansionHasCardsException;
import com.joyfe.tcgvault.exception.ExpansionNotFoundException;
import com.joyfe.tcgvault.exception.InvalidExpansionException;
import com.joyfe.tcgvault.mapper.ExpansionMapper;
import com.joyfe.tcgvault.model.Card;
import com.joyfe.tcgvault.model.Expansion;
import com.joyfe.tcgvault.model.Rarity;
import com.joyfe.tcgvault.repository.CardRepository;
import com.joyfe.tcgvault.repository.ExpansionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ExpansionService {

    private final ExpansionRepository expansionRepository;
    private final CardRepository cardRepository;
    private final CollectionService collectionService;
    private final ExpansionMapper expansionMapper;

    public ExpansionService(ExpansionRepository expansionRepository, CardRepository cardRepository,
                            CollectionService collectionService, ExpansionMapper expansionMapper) {
        this.expansionRepository = expansionRepository;
        this.cardRepository = cardRepository;
        this.collectionService = collectionService;
        this.expansionMapper = expansionMapper;
    }

    public List<ExpansionResponse> findAll() {
        return expansionRepository.findAllByOrderById().stream()
                .map(expansionMapper::toResponse)
                .toList();
    }

    public ExpansionResponse findById(Long id) {
        return expansionMapper.toResponse(getExpansion(id));
    }

    public ExpansionStatsResponse findStats(Long id, Long userId) {
        Expansion expansion = getExpansion(id);
        List<Card> cards = cardRepository.findByExpansionIdOrderById(id);
        Set<Long> ownedIds = collectionService.findOwnedCardIds(userId);
        List<Card> collected = cards.stream()
                .filter(card -> ownedIds.contains(card.getId()))
                .toList();
        // Una carta puede tener varias versiones con el mismo número: cuentan como una
        int collectedNumbers = (int) collected.stream().map(Card::getCardNumber).distinct().count();
        double value = collected.stream().mapToDouble(Card::getPrice).sum();
        Map<Rarity, Long> cardsByRarity = cards.stream()
                .collect(Collectors.groupingBy(Card::getRarity, Collectors.counting()));
        return new ExpansionStatsResponse(id, expansion.getName(), expansion.getTotalCards(), collectedNumbers,
                Math.round(value * 100) / 100.0, cardsByRarity);
    }

    public ExpansionResponse create(ExpansionRequest request) {
        validate(request);
        if (expansionRepository.findByCodeIgnoreCase(request.code()).isPresent()) {
            throw new ExpansionAlreadyExistsException(request.code());
        }
        Expansion expansion = expansionMapper.toModel(request);
        return expansionMapper.toResponse(expansionRepository.save(expansion));
    }

    public ExpansionResponse replace(Long id, ExpansionRequest request) {
        Expansion expansion = getExpansion(id);
        validate(request);
        // El código puede repetirse solo si es el de la propia expansión
        boolean codeUsedByOther = expansionRepository.findByCodeIgnoreCase(request.code())
                .filter(other -> !other.getId().equals(id))
                .isPresent();
        if (codeUsedByOther) {
            throw new ExpansionAlreadyExistsException(request.code());
        }
        // No se puede reducir el total por debajo de una carta que ya existe
        int highestNumber = cardRepository.findByExpansionIdOrderById(id).stream()
                .mapToInt(Card::getCardNumber)
                .max()
                .orElse(0);
        if (request.totalCards() < highestNumber) {
            throw new InvalidExpansionException("Ya hay una carta con el número " + highestNumber);
        }
        expansion.setName(request.name());
        expansion.setCode(request.code());
        expansion.setGame(request.game());
        expansion.setTotalCards(request.totalCards());
        expansion.setReleaseDate(request.releaseDate());
        expansion.setInPrint(request.inPrint());
        return expansionMapper.toResponse(expansionRepository.save(expansion));
    }

    public void delete(Long id) {
        Expansion expansion = getExpansion(id);
        if (cardRepository.existsByExpansionId(id)) {
            throw new ExpansionHasCardsException(id);
        }
        expansionRepository.delete(expansion);
    }

    private Expansion getExpansion(Long id) {
        return expansionRepository.findById(id)
                .orElseThrow(() -> new ExpansionNotFoundException(id));
    }

    private void validate(ExpansionRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidExpansionException("El nombre es obligatorio");
        }
        if (request.code() == null || request.code().isBlank()) {
            throw new InvalidExpansionException("El código es obligatorio");
        }
        if (request.game() == null) {
            throw new InvalidExpansionException("El juego es obligatorio");
        }
        if (request.totalCards() < 1) {
            throw new InvalidExpansionException("El total de cartas debe ser al menos 1");
        }
    }
}
