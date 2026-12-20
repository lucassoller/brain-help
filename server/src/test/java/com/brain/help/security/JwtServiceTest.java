package com.brain.help.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // Chave HMAC-SHA256 com >= 32 bytes (256 bits) exigida pelo JJWT
    private static final String SECRET = "chave-secreta-super-segura-para-testes-jwt-brain-help-2026";
    private static final long EXPIRATION_MS = 3_600_000L; // 1 hora

    private JwtService jwtService;
    private UserDetails usuario;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "expiration", EXPIRATION_MS);

        usuario = User.withUsername("medico@brainhelp.com")
                .password("senha-codificada")
                .authorities(List.of(() -> "ROLE_MEDICO"))
                .build();
    }

    // -------------------------------------------------------------------------
    // GERAÇÃO E EXTRAÇÃO DE CLAIMS
    // -------------------------------------------------------------------------

    @Test
    void deveGerarTokenEExtrairUsernameEClaims() {
        String token = jwtService.generateToken(Map.of("role", "ROLE_MEDICO", "id", 42), usuario);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals("medico@brainhelp.com", jwtService.extractUsername(token));
        assertEquals("ROLE_MEDICO", jwtService.extractClaim(token, claims -> claims.get("role", String.class)));
        Integer idClaim = jwtService.extractClaim(token, claims -> claims.get("id", Integer.class));
        assertEquals(42, idClaim);
    }

    // -------------------------------------------------------------------------
    // VALIDAÇÃO DE TOKEN
    // -------------------------------------------------------------------------

    @Test
    void deveRetornarTrueQuandoTokenForValidoParaOUsuario() {
        String token = jwtService.generateToken(Map.of("role", "ROLE_MEDICO"), usuario);

        assertTrue(jwtService.isTokenValid(token, usuario));
    }

    @Test
    void deveRetornarFalseQuandoUsernameNaoCorresponderAoUsuario() {
        String token = jwtService.generateToken(Map.of("role", "ROLE_MEDICO"), usuario);

        UserDetails outroUsuario = User.withUsername("outro@brainhelp.com")
                .password("senha-codificada")
                .authorities(List.of(() -> "ROLE_MEDICO"))
                .build();

        assertFalse(jwtService.isTokenValid(token, outroUsuario));
    }

    @Test
    void deveLancarExcecaoQuandoTokenEstiverExpirado() {
        ReflectionTestUtils.setField(jwtService, "expiration", -1_000L);
        String tokenExpirado = jwtService.generateToken(Map.of("role", "ROLE_MEDICO"), usuario);

        assertThrows(Exception.class, () -> jwtService.isTokenValid(tokenExpirado, usuario));
    }

    @Test
    void deveLancarExcecaoQuandoAssinaturaForInvalida() {
        String token = jwtService.generateToken(Map.of("role", "ROLE_MEDICO"), usuario);

        JwtService outroServico = new JwtService();
        ReflectionTestUtils.setField(outroServico, "secret", "outra-chave-secreta-diferente-para-invalidar-assinatura-2026");
        ReflectionTestUtils.setField(outroServico, "expiration", EXPIRATION_MS);

        assertThrows(SignatureException.class, () -> outroServico.extractUsername(token));
    }

    @Test
    void deveLancarExcecaoQuandoTokenEstiverMalformado() {
        assertThrows(Exception.class, () -> jwtService.extractUsername("token.invalido.aqui"));
    }
}