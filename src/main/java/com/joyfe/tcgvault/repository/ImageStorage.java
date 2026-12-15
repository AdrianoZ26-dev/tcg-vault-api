package com.joyfe.tcgvault.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Las imágenes importadas siguen siendo archivos: en la base de datos solo está su nombre
@Component
public class ImageStorage {

    private final Path imagesFolder;

    public ImageStorage(@Value("${tcg-vault.data-folder}") String dataFolder) {
        this.imagesFolder = Path.of(dataFolder, "images");
    }

    public boolean hasImage(String imageFile) {
        return Files.exists(imagesFolder.resolve(safeName(imageFile)));
    }

    public void saveImage(String imageFile, byte[] content) {
        try {
            Files.createDirectories(imagesFolder);
            Files.write(imagesFolder.resolve(safeName(imageFile)), content);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    // Los nombres vienen de fuera: quitamos lo que no sea letra, número, punto o guion,
    // para que nadie pueda escribir fuera de la carpeta
    private String safeName(String name) {
        return name.replaceAll("[^A-Za-z0-9.-]", "_");
    }
}
