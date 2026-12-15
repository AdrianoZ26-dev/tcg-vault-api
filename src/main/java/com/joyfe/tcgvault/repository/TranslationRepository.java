package com.joyfe.tcgvault.repository;

import com.joyfe.tcgvault.model.SavedTranslation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationRepository extends JpaRepository<SavedTranslation, String> {
}
