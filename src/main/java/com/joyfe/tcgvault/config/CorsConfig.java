package com.joyfe.tcgvault.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Permite que la web llame a esta API desde el navegador. Su dirección está en application.yml
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] webUrls;

    public CorsConfig(@Value("${tcg-vault.web-url}") String[] webUrls) {
        this.webUrls = webUrls;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(webUrls)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")
                .exposedHeaders("Location");
    }
}
