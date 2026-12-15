package com.joyfe.tcgvault.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

// Busca las imágenes en dos sitios: las que van dentro del proyecto y las importadas, en la carpeta data
@Configuration
public class ImagesConfig implements WebMvcConfigurer {

    private final String importedImages;

    public ImagesConfig(@Value("${tcg-vault.data-folder}") String dataFolder) {
        // La barra final es obligatoria para que Spring la trate como carpeta
        this.importedImages = "file:" + Path.of(dataFolder, "images").toAbsolutePath() + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/images/cards/**")
                .addResourceLocations("classpath:/static/images/cards/", importedImages);
    }
}
