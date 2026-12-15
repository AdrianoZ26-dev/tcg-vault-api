package com.joyfe.tcgvault.repository;

import com.joyfe.tcgvault.model.OwnedCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OwnedCardRepository extends JpaRepository<OwnedCard, Long> {

    List<OwnedCard> findByUserId(Long userId);

    boolean existsByUserIdAndCardId(Long userId, Long cardId);

    void deleteByUserIdAndCardId(Long userId, Long cardId);
}
