package com.joyfe.tcgvault.repository;

import com.joyfe.tcgvault.model.CardSheet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardSheetRepository extends JpaRepository<CardSheet, Long> {
}
