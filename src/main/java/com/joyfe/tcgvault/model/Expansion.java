package com.joyfe.tcgvault.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "expansions")
public class Expansion {

    // El id lo crea MySQL al insertar (AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String code;
    @Enumerated(EnumType.STRING)
    private TcgGame game;
    private int totalCards;
    private LocalDate releaseDate;
    private boolean inPrint;
    // true si se descargó de una API externa: solo esas se pueden quitar enteras, con sus cartas
    private boolean imported;

    // JPA necesita un constructor vacío para crear el objeto al leer de la base de datos
    protected Expansion() {
    }

    public Expansion(String name, String code, TcgGame game, int totalCards, LocalDate releaseDate,
                     boolean inPrint, boolean imported) {
        this.name = name;
        this.code = code;
        this.game = game;
        this.totalCards = totalCards;
        this.releaseDate = releaseDate;
        this.inPrint = inPrint;
        this.imported = imported;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public TcgGame getGame() {
        return game;
    }

    public void setGame(TcgGame game) {
        this.game = game;
    }

    public int getTotalCards() {
        return totalCards;
    }

    public void setTotalCards(int totalCards) {
        this.totalCards = totalCards;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public boolean isInPrint() {
        return inPrint;
    }

    public void setInPrint(boolean inPrint) {
        this.inPrint = inPrint;
    }

    public boolean isImported() {
        return imported;
    }
}
