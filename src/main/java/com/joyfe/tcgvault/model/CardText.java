package com.joyfe.tcgvault.model;

import java.util.List;

// Un texto de la carta: ataque, habilidad o efecto. cost y damage solo los tienen los ataques
public record CardText(String kind, String name, List<String> cost, String damage, String text) {
}
