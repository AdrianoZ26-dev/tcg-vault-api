package com.joyfe.tcgvault.client;

import com.joyfe.tcgvault.exception.CatalogSetNotFoundException;
import com.joyfe.tcgvault.exception.CatalogUnavailableException;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;

// Única clase que hace peticiones a otras APIs. Convierte sus errores en nuestras excepciones
@Component
public class ExternalApi {

    private final RestClient restClient;

    public ExternalApi() {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .defaultHeader("User-Agent", "tcg-student-app/1.0")
                .build();
    }

    // Los valores de variables sustituyen a los {huecos} de la URL, ya codificados
    public <T> T get(Class<T> type, String url, Object... variables) {
        try {
            T body = restClient.get().uri(url, variables).retrieve().body(type);
            if (body == null) {
                throw new CatalogUnavailableException("La API externa ha respondido vacío");
            }
            return body;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new CatalogSetNotFoundException();
        } catch (RestClientException exception) {
            throw new CatalogUnavailableException("No se puede conectar con la API externa");
        }
    }
}
