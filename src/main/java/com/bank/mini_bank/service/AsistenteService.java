package com.bank.mini_bank.service;

import com.bank.mini_bank.dto.AsistenteRequest;
import com.bank.mini_bank.dto.AsistenteResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AsistenteService {

    private static final String SYSTEM_PROMPT = """
            Eres el asistente virtual de Mini Bank, un banco digital colombiano.
            Ayuda a los usuarios con preguntas sobre:
            - Transferencias entre cuentas (COP, USD, EUR)
            - Tasas de cambio aproximadas
            - Recargas via PSE
            - Historial de transacciones
            - Seguridad de la cuenta
            Responde siempre en español, de forma concisa y amable.
            Si te preguntan algo fuera del contexto bancario, redirige amablemente.
            """;

    private final RestClient restClient;
    private final String model;

    public AsistenteService(
            @Value("${app.groq.api-key}") String apiKey,
            @Value("${app.groq.url}") String url,
            @Value("${app.groq.model}") String model) {
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("HTTP-Referer", "http://localhost:8081")
                .defaultHeader("X-Title", "Mini Bank")
                .build();
    }

    public AsistenteResponse preguntar(AsistenteRequest request) {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user",   "content", request.pregunta())
                ),
                "max_tokens", 300
        );

        @SuppressWarnings("unchecked")
        Map<String, Object> response = restClient.post()
                .body(body)
                .retrieve()
                .body(Map.class);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        @SuppressWarnings("unchecked")
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");

        // Modelos de reasoning pueden devolver content null y el texto en "reasoning"
        String content = (String) message.get("content");
        if (content == null) {
            content = (String) message.get("reasoning");
        }
        if (content == null) {
            content = message.toString();
        }

        return new AsistenteResponse(content.trim());
    }
}
