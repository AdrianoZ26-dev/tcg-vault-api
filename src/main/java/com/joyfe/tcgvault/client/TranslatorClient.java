package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.exception.TranslationUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

// Traductor automático gratuito y sin clave: https://mymemory.translated.net
@Component
public class TranslatorClient {

    private static final String URL = "https://api.mymemory.translated.net/get?q={text}&langpair={languages}";
    private static final int MAX_LENGTH = 450; // admite 500 bytes por petición

    private final ExternalApi externalApi;

    public TranslatorClient(ExternalApi externalApi) {
        this.externalApi = externalApi;
    }

    public String toSpanish(String text) {
        List<String> translated = new ArrayList<>();
        for (String part : split(text)) {
            JsonNode response = externalApi.get(JsonNode.class, URL, part, "en|es");
            // Cuando se acaba el cupo del día contesta 200, pero lo dice dentro del JSON
            if (response.path("responseStatus").asInt() != 200 || response.path("quotaFinished").asBoolean(false)) {
                throw new TranslationUnavailableException();
            }
            translated.add(HtmlUtils.htmlUnescape(response.path("responseData").path("translatedText").asString()));
        }
        return String.join(" ", translated);
    }

    // Junta frases enteras hasta llegar al máximo
    private List<String> split(String text) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String sentence : text.split("(?<=[.:;])\\s+")) {
            if (!current.isEmpty() && current.length() + sentence.length() > MAX_LENGTH) {
                parts.add(current.toString());
                current.setLength(0);
            }
            current.append(current.isEmpty() ? "" : " ").append(sentence);
        }
        parts.add(current.toString());
        return parts;
    }
}
