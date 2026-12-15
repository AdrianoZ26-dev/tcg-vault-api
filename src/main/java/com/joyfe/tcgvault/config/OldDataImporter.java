package com.joyfe.tcgvault.config;

import com.joyfe.tcgvault.client.CatalogCollection;
import com.joyfe.tcgvault.model.CardStatus;
import com.joyfe.tcgvault.model.CardTranslation;
import com.joyfe.tcgvault.model.MatColor;
import com.joyfe.tcgvault.model.Role;
import com.joyfe.tcgvault.model.SavedTranslation;
import com.joyfe.tcgvault.model.TcgGame;
import com.joyfe.tcgvault.model.User;
import com.joyfe.tcgvault.repository.TranslationRepository;
import com.joyfe.tcgvault.repository.UserRepository;
import com.joyfe.tcgvault.service.ImportService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

// Antes de tener MySQL, estos datos se guardaban en archivos JSON. Los pasa a la base de datos y no los borra.
// Cuando ya estén pasados en todos los ordenadores, esta clase se puede quitar
@Component
public class OldDataImporter {

    private final ImportService importService;
    private final UserRepository userRepository;
    private final TranslationRepository translationRepository;
    private final JsonMapper jsonMapper;
    private final Path dataFolder;

    public OldDataImporter(ImportService importService, UserRepository userRepository,
                           TranslationRepository translationRepository, JsonMapper jsonMapper,
                           @Value("${tcg-vault.data-folder}") String dataFolder) {
        this.importService = importService;
        this.userRepository = userRepository;
        this.translationRepository = translationRepository;
        this.jsonMapper = jsonMapper;
        this.dataFolder = Path.of(dataFolder);
    }

    public void importAll(Long adminId) throws IOException {
        importCollections(adminId);
        importTranslations();
    }

    public void importUsers() {
        Path file = dataFolder.resolve("users.json");
        if (Files.exists(file)) {
            for (OldUser user : jsonMapper.readValue(file.toFile(), OldUser[].class)) {
                userRepository.save(new User(user.username(), user.passwordHash(), user.displayName(),
                        user.favoriteGame(), user.mat(), user.avatarUrl(), user.showcase(), user.role()));
            }
        }
    }

    private void importCollections(Long adminId) throws IOException {
        Path folder = dataFolder.resolve("collections");
        if (!Files.isDirectory(folder)) {
            return;
        }
        try (Stream<Path> files = Files.list(folder)) {
            files.filter(file -> file.toString().endsWith(".json"))
                    .sorted()
                    .map(file -> jsonMapper.readValue(file.toFile(), OldCollection.class))
                    .forEach(old -> importService.saveCollection(old.collection(), old.status(), adminId));
        }
    }

    private void importTranslations() {
        Path file = dataFolder.resolve("translations.json");
        if (Files.exists(file)) {
            jsonMapper.readValue(file.toFile(), new TypeReference<Map<String, CardTranslation>>() { })
                    .forEach((imageFile, translation) ->
                            translationRepository.save(new SavedTranslation(imageFile, translation)));
        }
    }

    private record OldCollection(CardStatus status, CatalogCollection collection) {
    }

    private record OldUser(String username, String passwordHash, String displayName, TcgGame favoriteGame,
                           MatColor mat, String avatarUrl, List<String> showcase, Role role) {
    }
}
