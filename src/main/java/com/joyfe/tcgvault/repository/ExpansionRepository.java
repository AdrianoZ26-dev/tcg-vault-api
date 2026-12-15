package com.joyfe.tcgvault.repository;

import com.joyfe.tcgvault.model.Expansion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Spring crea la clase y el SQL a partir del nombre de cada método
public interface ExpansionRepository extends JpaRepository<Expansion, Long> {

    List<Expansion> findAllByOrderById();

    Optional<Expansion> findByCodeIgnoreCase(String code);

    List<Expansion> findByImportedTrueOrderById();
}
