package com.brain.help.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Service
public class EmailService {

    private static final String TEMPLATE_REDEFINIR_SENHA = "/templates/redefinir-senha.html";
    private final JavaMailSender mailSender;
    private final String remetente;
    private final String templateHtml;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${spring.mail.username}") String remetente
    ) {
        this.mailSender = mailSender;
        this.remetente = remetente;
        this.templateHtml = carregarTexto(TEMPLATE_REDEFINIR_SENHA);
    }

    public void enviarEmail(String endereco, String link) {
        String linkNormalizado = normalizarUrl(link);
        String html = templateHtml.replace("{{BH_LINK_REDEFINICAO}}", linkNormalizado);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            helper.setFrom(remetente, "Brain Help");
            helper.setTo(endereco);
            helper.setSubject("Redefinição de senha - Brain Help");
            helper.setText(html, true);

            mailSender.send(message);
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
}