package com.joyfe.tcgvault.config;

import com.joyfe.tcgvault.model.MatColor;
import com.joyfe.tcgvault.model.Role;
import com.joyfe.tcgvault.model.TcgGame;
import com.joyfe.tcgvault.model.User;
import com.joyfe.tcgvault.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

// Al arrancar crea la cuenta de administrador con los datos de admin.properties
// DataLoader también lo usa la primera vez, para darle las cartas de ejemplo al administrador
@Component
@Order(2)
public class AdminLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminLoader.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminLoader(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       @Value("${tcg-vault.admin.username:}") String username,
                       @Value("${tcg-vault.admin.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        saveAdmin();
    }

    // Devuelve el id del administrador, o null si no está configurado
    Long saveAdmin() {
        if (username.isBlank() || password.isBlank()) {
            log.warn("No hay cuenta de administrador: copia admin.properties.example como admin.properties");
            return null;
        }
        // Si ya existe, conserva su perfil y usa la contraseña del archivo, por si ha cambiado
        User admin = userRepository.findByUsernameIgnoreCase(username)
                .orElseGet(() -> new User(username, null, username, TcgGame.POKEMON, MatColor.YELLOW, null,
                        List.of(), Role.ADMIN));
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        return userRepository.save(admin).getId();
    }
}
