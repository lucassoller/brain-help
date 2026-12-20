package com.brain.help.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveSeguirCadeiaQuandoHeaderAuthorizationAusenteOuSemBearer() throws ServletException, IOException {
        MockHttpServletRequest reqSemHeader = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilterInternal(reqSemHeader, res, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, customUserDetailsService);
        verify(filterChain).doFilter(reqSemHeader, res);

        MockHttpServletRequest reqSemBearer = new MockHttpServletRequest();
        reqSemBearer.addHeader("Authorization", "Basic abc");

        filter.doFilterInternal(reqSemBearer, res, filterChain);

        verify(filterChain).doFilter(reqSemBearer, res);
    }

    @Test
    void deveAutenticarUsuarioQuandoTokenForValido() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-valido");
        request.setRemoteAddr("127.0.0.1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        UserDetails userDetails = User.withUsername("medico@brainhelp.com")
                .password("hash")
                .authorities(List.of(() -> "ROLE_MEDICO"))
                .build();

        when(jwtService.extractUsername("token-valido")).thenReturn("medico@brainhelp.com");
        when(customUserDetailsService.loadUserByUsername("medico@brainhelp.com")).thenReturn(userDetails);
        when(jwtService.isTokenValid("token-valido", userDetails)).thenReturn(true);

        filter.doFilterInternal(request, response, filterChain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertSame(userDetails, auth.getPrincipal());
        assertNotNull(auth.getDetails());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void naoDeveSobrescreverAutenticacaoJaExistente() throws ServletException, IOException {
        Authentication existente = new UsernamePasswordAuthenticationToken("existente", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(existente);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-valido");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.extractUsername("token-valido")).thenReturn("medico@brainhelp.com");

        filter.doFilterInternal(request, response, filterChain);

        assertSame(existente, SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(customUserDetailsService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void deveLimparContextoQuandoTokenForInvalidoOuLancarExcecao() throws ServletException, IOException {
        Authentication existente = new UsernamePasswordAuthenticationToken("existente", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(existente);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-invalido");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.extractUsername("token-invalido")).thenThrow(new RuntimeException("JWT expirado"));

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void naoDeveAutenticarQuandoIsTokenValidRetornarFalse() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-invalido-usuario");
        MockHttpServletResponse response = new MockHttpServletResponse();

        UserDetails userDetails = User.withUsername("medico@brainhelp.com")
                .password("hash")
                .authorities(List.of(() -> "ROLE_MEDICO"))
                .build();

        when(jwtService.extractUsername("token-invalido-usuario")).thenReturn("medico@brainhelp.com");
        when(customUserDetailsService.loadUserByUsername("medico@brainhelp.com")).thenReturn(userDetails);
        when(jwtService.isTokenValid("token-invalido-usuario", userDetails)).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verify(filterChain).doFilter(request, response);
    }
}