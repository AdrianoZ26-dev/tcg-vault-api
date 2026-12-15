package com.joyfe.tcgvault.model;

import java.util.List;

// Ficha con todo lo que da la API externa. language es el idioma de los textos: "es" o "en".
// Sirve para cualquier juego, aunque cada uno tenga datos distintos
public record CardDetails(List<CardFact> facts, List<CardText> texts, String description, String language) {

    public static final CardDetails EMPTY = new CardDetails(List.of(), List.of(), null, null);
}
