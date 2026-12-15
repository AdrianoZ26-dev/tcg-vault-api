package com.joyfe.tcgvault.repository;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Sesiones abiertas: de cada token sabemos su usuario. Se cierran todas al reiniciar
@Component
public class SessionRepository {

    private final Map<String, Long> userIdsByToken = new ConcurrentHashMap<>();

    public void save(String token, Long userId) {
        userIdsByToken.put(token, userId);
    }

    public Optional<Long> findUserId(String token) {
        return Optional.ofNullable(userIdsByToken.get(token));
    }

    public void delete(String token) {
        userIdsByToken.remove(token);
    }
}
