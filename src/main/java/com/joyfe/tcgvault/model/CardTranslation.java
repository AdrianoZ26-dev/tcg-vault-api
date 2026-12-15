package com.joyfe.tcgvault.model;

import java.util.List;

// official: true si es el texto de la carta en español; false si lo ha hecho un traductor automático
public record CardTranslation(List<CardText> texts, String description, boolean official) {
}
