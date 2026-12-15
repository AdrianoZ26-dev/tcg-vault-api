package com.joyfe.tcgvault.controller;

import com.joyfe.tcgvault.dto.CardDetailsResponse;
import com.joyfe.tcgvault.dto.CardPriceRequest;
import com.joyfe.tcgvault.dto.CardRequest;
import com.joyfe.tcgvault.dto.CardResponse;
import com.joyfe.tcgvault.dto.CardStatusRequest;
import com.joyfe.tcgvault.dto.CardTranslationResponse;
import com.joyfe.tcgvault.model.Rarity;
import com.joyfe.tcgvault.model.User;
import com.joyfe.tcgvault.service.AuthService;
import com.joyfe.tcgvault.service.CardService;
import com.joyfe.tcgvault.service.TranslationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

// El catálogo lo cambia el administrador, porque es de todos. El estado, cada usuario en su colección
@RestController
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardService cardService;
    private final TranslationService translationService;
    private final AuthService authService;

    public CardController(CardService cardService, TranslationService translationService,
                          AuthService authService) {
        this.cardService = cardService;
        this.translationService = translationService;
        this.authService = authService;
    }

    @GetMapping
    public List<CardResponse> findAll(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam(required = false) Rarity rarity,
            @RequestParam(required = false) Long expansionId) {
        return cardService.findAll(rarity, expansionId, authService.findUserId(authorization));
    }

    @GetMapping("/{id}")
    public CardResponse findById(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id) {
        return cardService.findById(id, authService.findUserId(authorization));
    }

    @GetMapping("/{id}/details")
    public CardDetailsResponse findDetails(@PathVariable Long id) {
        return cardService.findDetails(id);
    }

    @GetMapping("/{id}/translation")
    public CardTranslationResponse translate(@PathVariable Long id) {
        return translationService.translate(id);
    }

    @PostMapping
    public ResponseEntity<CardResponse> create(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody CardRequest request) {
        User admin = authService.requireAdmin(authorization);
        CardResponse created = cardService.create(request, admin.getId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public CardResponse replace(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id,
            @RequestBody CardRequest request) {
        User admin = authService.requireAdmin(authorization);
        return cardService.replace(id, request, admin.getId());
    }

    @PatchMapping("/{id}/price")
    public CardResponse updatePrice(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id,
            @RequestBody CardPriceRequest request) {
        User admin = authService.requireAdmin(authorization);
        return cardService.updatePrice(id, request, admin.getId());
    }

    @PatchMapping("/{id}")
    public CardResponse updateStatus(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id,
            @RequestBody CardStatusRequest request) {
        User user = authService.requireUser(authorization);
        return cardService.updateStatus(id, request, user.getId());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id) {
        authService.requireAdmin(authorization);
        cardService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
