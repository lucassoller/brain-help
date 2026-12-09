package com.brain.help.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class EmailService {

    private static final String RESEND_API_URL = "https://api.resend.com/emails";
    private static final String TEMPLATE_REDEFINIR_SENHA = "/templates/redefinir-senha.html";
    private static final String LOGO_PATH = "/imagens/logo.png";

    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public EmailService(@Value("${mail.token:}") String apiKey) {
        this(apiKey, HttpClient.newHttpClient(), new ObjectMapper());
    }

    public EmailService(String apiKey, HttpClient httpClient, ObjectMapper objectMapper) {
        this.apiKey = apiKey;
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    public void enviarEmail(String endereco, String link) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("A propriedade 'mail.token' não foi configurada.");
        }

        String linkNormalizado = normalizarUrl(link);
        String html = carregarTexto(TEMPLATE_REDEFINIR_SENHA)
                .replace("{{BH_LINK_REDEFINICAO}}", linkNormalizado);

        String logoBase64 = carregarBase64(LOGO_PATH);

        try {
            ObjectNode json = objectMapper.createObjectNode();
            json.put("from", "Brain Help <onboarding@resend.dev>");
            json.putArray("to").add(endereco);
            json.put("subject", "Redefinição de senha - Brain Help");
            json.put("html", html);

            ArrayNode attachments = json.putArray("attachments");
            ObjectNode logoAttachment = attachments.addObject();
            logoAttachment.put("filename", "logo.png");
            logoAttachment.put("content", logoBase64);
            logoAttachment.put("content_id", "logo-brain-help");

            String body = objectMapper.writeValueAsString(json);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(RESEND_API_URL))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException(
                        "Falha ao enviar e-mail (HTTP " + response.statusCode() + "): " + response.body()
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Envio de e-mail interrompido.", e);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao enviar e-mail: " + e.getMessage(), e);
        }
    }

    private String normalizarUrl(String url) {
        if (url == null || url.isBlank()) {
            return "http://localhost:5173";
        }
        String trimmed = url.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        return "http://" + trimmed;
    }

    private String carregarTexto(String caminho) {
        try (InputStream inputStream = getClass().getResourceAsStream(caminho)) {
            if (inputStream == null) {
                throw new IllegalStateException("Arquivo não encontrado: " + caminho);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + caminho, e);
        }
    }

    private String carregarBase64(String caminho) {
        try (InputStream inputStream = getClass().getResourceAsStream(caminho)) {
            if (inputStream == null) {
                throw new IllegalStateException("Imagem não encontrada: " + caminho);
            }
            return Base64.getEncoder().encodeToString(inputStream.readAllBytes());
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler a imagem: " + caminho, e);
        }
    }
}