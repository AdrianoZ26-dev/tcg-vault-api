package com.joyfe.tcgvault.service;

import com.joyfe.tcgvault.dto.LoginRequest;
import com.joyfe.tcgvault.dto.RegisterRequest;
import com.joyfe.tcgvault.dto.SessionResponse;
import com.joyfe.tcgvault.exception.ForbiddenException;
import com.joyfe.tcgvault.exception.InvalidUserException;
import com.joyfe.tcgvault.exception.UnauthorizedException;
import com.joyfe.tcgvault.exception.UsernameAlreadyExistsException;
import com.joyfe.tcgvault.mapper.UserMapper;
import com.joyfe.tcgvault.model.MatColor;
import com.joyfe.tcgvault.model.Role;
import com.joyfe.tcgvault.model.User;
import com.joyfe.tcgvault.repository.SessionRepository;
import com.joyfe.tcgvault.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.List;

@Service
public class AuthService {

    private static final String BEARER = "Bearer ";
    private static final int MIN_PASSWORD_LENGTH = 8;
    // BCrypt no admite más
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository userRepository, SessionRepository sessionRepository,
                       PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    // Las cuentas nuevas son siempre USER: el rol no se puede pedir en el registro
    // synchronized: dos registros a la vez no pueden quedarse con el mismo nombre
    public synchronized SessionResponse register(RegisterRequest request) {
        validate(request);
        if (userRepository.findByUsernameIgnoreCase(request.username()).isPresent()) {
            throw new UsernameAlreadyExistsException(request.username());
        }
        User user = userRepository.save(new User(request.username(),
                passwordEncoder.encode(request.password()), request.username(), request.favoriteGame(),
                MatColor.YELLOW, null, List.of(), Role.USER));
        return openSession(user);
    }

    // El mismo mensaje en los dos casos, para no revelar qué usuarios existen
    public SessionResponse login(LoginRequest request) {
        if (request.username() == null || request.password() == null) {
            throw new InvalidUserException("El usuario y la contraseña son obligatorios");
        }
        User user = userRepository.findByUsernameIgnoreCase(request.username())
                .filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException("Usuario o contraseña incorrectos"));
        return openSession(user);
    }

    public void logout(String authorization) {
        requireUser(authorization);
        sessionRepository.delete(readToken(authorization));
    }

    // Lo llaman los endpoints que necesitan sesión. Sin un token válido lanza un 401
    public User requireUser(String authorization) {
        return sessionRepository.findUserId(readToken(authorization))
                .flatMap(userRepository::findById)
                .orElseThrow(() -> new UnauthorizedException("Inicia sesión para continuar"));
    }

    // Para lo que se puede ver sin sesión: null si no hay. Con un token caducado sí da 401, y así la web se entera
    public Long findUserId(String authorization) {
        return authorization == null ? null : requireUser(authorization).getId();
    }

    // 401 si no ha entrado, 403 si ha entrado pero no es administrador
    public User requireAdmin(String authorization) {
        User user = requireUser(authorization);
        if (user.getRole() != Role.ADMIN) {
            throw new ForbiddenException();
        }
        return user;
    }

    private SessionResponse openSession(User user) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = HexFormat.of().formatHex(bytes);
        sessionRepository.save(token, user.getId());
        return new SessionResponse(token, userMapper.toResponse(user));
    }

    // La cabecera llega así: "Bearer 3f9a..."
    private String readToken(String authorization) {
        return authorization != null && authorization.startsWith(BEARER)
                ? authorization.substring(BEARER.length())
                : "";
    }

    private void validate(RegisterRequest request) {
        if (request.username() == null || !request.username().matches("[A-Za-z0-9_]{3,20}")) {
            throw new InvalidUserException("El usuario debe tener de 3 a 20 letras, números o guiones bajos");
        }
        if (request.password() == null || request.password().length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidUserException("La contraseña debe tener al menos 8 caracteres");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new InvalidUserException("La contraseña es demasiado larga");
        }
        if (request.favoriteGame() == null) {
            throw new InvalidUserException("Elige tu juego favorito");
        }
    }
}
