package com.joyfe.tcgvault.repository;

import com.joyfe.tcgvault.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findAllByOrderById();

    // "Adriano" y "adriano" son el mismo usuario
    Optional<User> findByUsernameIgnoreCase(String username);
}
