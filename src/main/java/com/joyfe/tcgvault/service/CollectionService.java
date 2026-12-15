package com.joyfe.tcgvault.service;

import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.OwnedCard;
import com.joyfe.tcgvault.repository.OwnedCardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

// La colección de cada usuario. Las cartas son las mismas para todos; lo que cambia es quién las tiene.
// userId es null cuando se mira la web sin sesión: entonces no tiene ninguna
@Service
public class CollectionService {

    private final OwnedCardRepository ownedCardRepository;

    public CollectionService(OwnedCardRepository ownedCardRepository) {
        this.ownedCardRepository = ownedCardRepository;
    }

    // Todas de una vez, para no hacer una consulta por cada carta de una lista
    public Set<Long> findOwnedCardIds(Long userId) {
        if (userId == null) {
            return Set.of();
        }
        return ownedCardRepository.findByUserId(userId).stream()
                .map(OwnedCard::getCardId)
                .collect(Collectors.toSet());
    }

    public CardStatus findStatus(Long userId, Long cardId) {
        boolean owned = userId != null && ownedCardRepository.existsByUserIdAndCardId(userId, cardId);
        return owned ? CardStatus.OWNED : CardStatus.WANTED;
    }

    @Transactional
    public void changeStatus(Long userId, Long cardId, CardStatus status) {
        if (status == CardStatus.WANTED) {
            ownedCardRepository.deleteByUserIdAndCardId(userId, cardId);
        } else if (!ownedCardRepository.existsByUserIdAndCardId(userId, cardId)) {
            ownedCardRepository.save(new OwnedCard(userId, cardId));
        }
    }
}
