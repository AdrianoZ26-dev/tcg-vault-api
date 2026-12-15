package com.joyfe.tcgvault.dto;

// Double y no double: así, si no llega el precio, es null y podemos responder con un 400 claro
public record CardPriceRequest(Double price) {
}
