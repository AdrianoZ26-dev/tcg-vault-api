package com.joyfe.tcgvault.controller;

import com.joyfe.tcgvault.dto.CardResponse;
import com.joyfe.tcgvault.dto.ExpansionRequest;
import com.joyfe.tcgvault.dto.ExpansionResponse;
import com.joyfe.tcgvault.dto.ExpansionStatsResponse;
import com.joyfe.tcgvault.service.AuthService;
import com.joyfe.tcgvault.service.CardService;
import com.joyfe.tcgvault.service.ExpansionService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/expansions")
public class ExpansionController {

    private final ExpansionService expansionService;
    private final CardService cardService;
    private final AuthService authService;

    public ExpansionController(ExpansionService expansionService, CardService cardService,
                               AuthService authService) {
        this.expansionService = expansionService;
        this.cardService = cardService;
        this.authService = authService;
    }

    @GetMapping
    public List<ExpansionResponse> findAll() {
        return expansionService.findAll();
    }

    @GetMapping("/{id}")
    public ExpansionResponse findById(@PathVariable Long id) {
        return expansionService.findById(id);
    }

    @GetMapping("/{id}/cards")
    public List<CardResponse> findCards(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id) {
        return cardService.findByExpansion(id, authService.findUserId(authorization));
    }

    @GetMapping("/{id}/stats")
    public ExpansionStatsResponse findStats(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id) {
        return expansionService.findStats(id, authService.findUserId(authorization));
    }

    @PostMapping
    public ResponseEntity<ExpansionResponse> create(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody ExpansionRequest request) {
        authService.requireAdmin(authorization);
        ExpansionResponse created = expansionService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ExpansionResponse replace(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id,
            @RequestBody ExpansionRequest request) {
        authService.requireAdmin(authorization);
        return expansionService.replace(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long id) {
        authService.requireAdmin(authorization);
        expansionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
