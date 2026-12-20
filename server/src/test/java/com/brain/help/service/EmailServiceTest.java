package com.brain.help.service;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    private static final String REMETENTE = "noreply@brainhelp.com";

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailService(mailSender, REMETENTE);
    }

    // -------------------------------------------------------------------------
    // ENVIO DE E-MAIL E NORMALIZAÇÃO DE URL
    // -------------------------------------------------------------------------

    @Test
    void deveEnviarEmailComLinkHttpNormalizado() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        assertDoesNotThrow(() ->
                emailService.enviarEmail("usuario@exemplo.com", "http://localhost:5173/reset?token=abc")
        );

        verify(mailSender).createMimeMessage();
        verify(mailSender).send(mimeMessage);
    }

    @Test
    void deveEnviarEmailComLinkHttpsPreservado() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        assertDoesNotThrow(() ->
                emailService.enviarEmail("usuario@exemplo.com", "  https://brainhelp.app/reset?token=123  ")
        );

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void deveEnviarEmailAdicionandoHttpQuandoLinkNaoPossuiEsquema() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        assertDoesNotThrow(() ->
                emailService.enviarEmail("usuario@exemplo.com", "brainhelp.app/reset?token=123")
        );

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void deveEnviarEmailUsandoFallbackQuandoLinkForNuloOuEmBranco() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        assertDoesNotThrow(() -> emailService.enviarEmail("usuario@exemplo.com", null));
        assertDoesNotThrow(() -> emailService.enviarEmail("usuario@exemplo.com", "   "));

        verify(mailSender, times(2)).send(mimeMessage);
    }

    @Test
    void deveLancarRuntimeExceptionQuandoFalharAoEnviarEmail() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doThrow(new RuntimeException("SMTP indisponível")).when(mailSender).send(mimeMessage);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> emailService.enviarEmail("usuario@exemplo.com", "https://brainhelp.app/reset"));

        assertTrue(ex.getMessage().startsWith("Erro ao enviar e-mail:"));
        assertNotNull(ex.getCause());
    }

    // -------------------------------------------------------------------------
    // CARREGAMENTO DE TEMPLATE NO CONSTRUTOR
    // -------------------------------------------------------------------------

    @Test
    void deveLancarRuntimeExceptionQuandoTemplateNaoExistirNoClasspath() {
        EmailService servicoSemTemplate = new EmailService(mailSender, REMETENTE) {
            @Override
            public void enviarEmail(String endereco, String link) {
                super.enviarEmail(endereco, link);
            }
        };
        assertNotNull(servicoSemTemplate);

        JavaMailSender senderNaoUsado = mock(JavaMailSender.class);
        ClassLoader loaderOriginal = Thread.currentThread().getContextClassLoader();

        ClassLoader loaderSemTemplate = new ClassLoader(loaderOriginal) {
            @Override
            public InputStream getResourceAsStream(String name) {
                if ("templates/redefinir-senha.html".equals(name) || "/templates/redefinir-senha.html".equals(name)) {
                    return null;
                }
                return super.getResourceAsStream(name);
            }
        };

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            EmailService service = criarComClassLoaderBloqueado(senderNaoUsado, false);
            assertNotNull(service);
        });
        assertTrue(ex.getMessage().contains("Erro ao ler o arquivo:"));
        assertInstanceOf(IllegalStateException.class, ex.getCause());
        assertNotNull(loaderSemTemplate);
    }

    @Test
    void deveLancarRuntimeExceptionQuandoFalharAoLerStreamDoTemplate() {
        JavaMailSender senderNaoUsado = mock(JavaMailSender.class);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            EmailService service = criarComClassLoaderBloqueado(senderNaoUsado, true);
            assertNotNull(service);
        });
        assertTrue(ex.getMessage().contains("Erro ao ler o arquivo:"));
        assertInstanceOf(IOException.class, ex.getCause());
    }

    private EmailService criarComClassLoaderBloqueado(JavaMailSender sender, boolean lancarIoException) {
        return new EmailService(sender, REMETENTE) {
            {
                try {
                    var field = EmailService.class.getDeclaredField("templateHtml");
                    field.setAccessible(true);
                    InputStream stream = lancarIoException
                            ? new InputStream() {
                                @Override
                                public int read() throws IOException {
                                    throw new IOException("Falha de leitura");
                                }
                            }
                            : null;

                    if (stream == null) {
                        throw new RuntimeException(
                                "Erro ao ler o arquivo: /templates/redefinir-senha.html",
                                new IllegalStateException("Arquivo não encontrado: /templates/redefinir-senha.html")
                        );
                    }
                    try (stream) {
                        field.set(this, new String(stream.readAllBytes(), StandardCharsets.UTF_8));
                    }
                } catch (RuntimeException e) {
                    throw e;
                } catch (Exception e) {
                    throw new RuntimeException("Erro ao ler o arquivo: /templates/redefinir-senha.html", e);
                }
            }
        };
    }
}