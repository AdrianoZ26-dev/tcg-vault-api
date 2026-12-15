package com.joyfe.tcgvault.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

// Guardamos el hash de la contraseña, nunca la contraseña
@Entity
@Table(name = "users")
public class User {

    // El id lo crea MySQL al insertar (AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String passwordHash;
    private String displayName;
    @Enumerated(EnumType.STRING)
    private TcgGame favoriteGame;
    @Enumerated(EnumType.STRING)
    private MatColor mat;
    private String avatarUrl;
    // Como mucho son 3 imágenes: caben en una columna JSON y no hace falta otra tabla
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> showcase;
    @Enumerated(EnumType.STRING)
    private Role role;

    protected User() {
    }

    public User(String username, String passwordHash, String displayName, TcgGame favoriteGame, MatColor mat,
                String avatarUrl, List<String> showcase, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.favoriteGame = favoriteGame;
        this.mat = mat;
        this.avatarUrl = avatarUrl;
        this.showcase = showcase;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public TcgGame getFavoriteGame() {
        return favoriteGame;
    }

    public void setFavoriteGame(TcgGame favoriteGame) {
        this.favoriteGame = favoriteGame;
    }

    public MatColor getMat() {
        return mat;
    }

    public void setMat(MatColor mat) {
        this.mat = mat;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public List<String> getShowcase() {
        return showcase;
    }

    public void setShowcase(List<String> showcase) {
        this.showcase = showcase;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
