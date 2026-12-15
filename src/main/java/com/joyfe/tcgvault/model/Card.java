package com.joyfe.tcgvault.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Carta del catálogo, común a todos. Quién la tiene está en OwnedCard.
// imageFile es el nombre del archivo de la imagen, que no se guarda en la base de datos
@Entity
@Table(name = "cards")
public class Card {

    // El id lo crea MySQL al insertar (AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int cardNumber;
    @Enumerated(EnumType.STRING)
    private Rarity rarity;
    private double price;
    private String imageFile;
    // Muchas cartas pertenecen a una expansión: en la tabla es la columna expansion_id
    @ManyToOne(fetch = FetchType.LAZY)
    private Expansion expansion;

    protected Card() {
    }

    public Card(String name, int cardNumber, Rarity rarity, double price, String imageFile, Expansion expansion) {
        this.name = name;
        this.cardNumber = cardNumber;
        this.rarity = rarity;
        this.price = price;
        this.imageFile = imageFile;
        this.expansion = expansion;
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

    public int getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(int cardNumber) {
        this.cardNumber = cardNumber;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public void setRarity(Rarity rarity) {
        this.rarity = rarity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImageFile() {
        return imageFile;
    }

    public void setImageFile(String imageFile) {
        this.imageFile = imageFile;
    }

    public Expansion getExpansion() {
        return expansion;
    }

    public void setExpansion(Expansion expansion) {
        this.expansion = expansion;
    }
}
