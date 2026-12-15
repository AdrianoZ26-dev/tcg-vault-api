package com.joyfe.tcgvault.controller;

import com.joyfe.tcgvault.dto.CatalogSetResponse;
import com.joyfe.tcgvault.dto.ExpansionResponse;
import com.joyfe.tcgvault.dto.ImportRequest;
import com.joyfe.tcgvault.dto.ImportResponse;
import com.joyfe.tcgvault.model.TcgGame;
import com.joyfe.tcgvault.model.User;
import com.joyfe.tcgvault.service.AuthService;
import com.joyfe.tcgvault.service.ImportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ImportController {

    private final ImportService importService;
    private final AuthService authService;

    public ImportController(ImportService importService, AuthService authService) {
        this.importService = importService;
        this.authService = authService;
    }

    @GetMapping("/catalog-sets")
    public List<CatalogSetResponse> findSets(@RequestParam TcgGame game) {
        return importService.findSets(game);
    }

    @GetMapping("/imports")
    public List<ExpansionResponse> findImported() {
        return importService.findImported();
    }

    // Quitar es solo para administradores, porque afecta a todos
    @DeleteMapping("/imports/{expansionId}")
    public ResponseEntity<Void> deleteImport(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long expansionId) {
        authService.requireAdmin(authorization);
        importService.deleteImport(expansionId);
        return ResponseEntity.noContent().build();
    }

    // Para importar basta con tener sesión. Location apunta a la expansión creada, que es el recurso nuevo
    @PostMapping("/imports")
    public ResponseEntity<ImportResponse> importCollection(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody ImportRequest request) {
        User user = authService.requireUser(authorization);
        ImportResponse created = importService.importCollection(request, user.getId());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/expansions/{id}")
                .buildAndExpand(created.expansion().id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
