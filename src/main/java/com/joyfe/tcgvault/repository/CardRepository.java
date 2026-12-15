package com.joyfe.tcgvault.repository;

import com.joyfe.tcgvault.model.Card;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// EntityGraph trae la expansión en la misma consulta (JOIN). Sin él haría otra consulta para leer su nombre
public interface CardRepository extends JpaRepository<Card, Long> {

    @Override
    @EntityGraph(attributePaths = "expansion")
    Optional<Card> findById(Long id);

    @EntityGraph(attributePaths = "expansion")
    List<Card> findAllByOrderById();

    @EntityGraph(attributePaths = "expansion")
    List<Card> findByExpansionIdOrderById(Long expansionId);

    boolean existsByExpansionId(Long expansionId);

    boolean existsByExpansionIdAndCardNumber(Long expansionId, int cardNumber);

    // Un solo DELETE para todas, en vez de uno por carta
    @Modifying
    @Query("delete from Card card where card.expansion.id = :expansionId")
    void deleteByExpansionId(@Param("expansionId") Long expansionId);
}
