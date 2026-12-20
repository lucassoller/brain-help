package com.brain.help.service;

import com.brain.help.dto.login.LoginRequestDTO;
import com.brain.help.dto.login.LoginResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Medico;
import com.brain.help.exception.BusinessException;
import com.brain.help.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private LoginService loginService;

    // -------------------------------------------------------------------------
    // LOGIN MÉDICO
    // -------------------------------------------------------------------------

    @Test
    void deveAutenticarMedicoComSucesso() {
        Medico medico = new Medico();
        medico.setId(1L);
        medico.setNome("João");
        medico.setEmail("joao@exemplo.com");

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(medico);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(jwtService.generateToken(eq(Map.of("role", "ROLE_MEDICO")), eq(medico)))
                .thenReturn("jwt-medico");

        LoginRequestDTO req = criarRequest("joao@exemplo.com", "123456");
        LoginResponseDTO response = loginService.loginMedico(req);

        assertNotNull(response);
        assertEquals("jwt-medico", response.getToken());
        assertEquals(1L, response.getId());
        assertEquals("João", response.getNome());
        assertEquals("joao@exemplo.com", response.getEmail());
        assertEquals("ROLE_MEDICO", response.getRole());

        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertEquals("joao@exemplo.com", captor.getValue().getPrincipal());
        assertEquals("123456", captor.getValue().getCredentials());
    }

    @Test
    void deveLancarBusinessExceptionQuandoLoginMedicoReceberPrincipalDeOutroTipo() {
        Dependente dependente = new Dependente();
        dependente.setId(2L);
        dependente.setEmail("dep@exemplo.com");

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(dependente);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);

        LoginRequestDTO req = criarRequest("dep@exemplo.com", "123456");

        BusinessException ex = assertThrows(BusinessException.class, () -> loginService.loginMedico(req));
        assertEquals("E-mail ou senha inválidos", ex.getMessage());
        verifyNoInteractions(jwtService);
    }

    @Test
    void deveLancarBusinessExceptionQuandoCredenciaisDeMedicoForemInvalidas() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        LoginRequestDTO req = criarRequest("joao@exemplo.com", "errada");

        BusinessException ex = assertThrows(BusinessException.class, () -> loginService.loginMedico(req));
        assertEquals("E-mail ou senha inválidos", ex.getMessage());
        verifyNoInteractions(jwtService);
    }

    // -------------------------------------------------------------------------
    // LOGIN DEPENDENTE
    // -------------------------------------------------------------------------

    @Test
    void deveAutenticarDependenteComSucesso() {
        Dependente dependente = new Dependente();
        dependente.setId(5L);
        dependente.setNome("Maria");
        dependente.setEmail("maria@exemplo.com");

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(dependente);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(jwtService.generateToken(eq(Map.of("role", "ROLE_DEPENDENTE")), eq(dependente)))
                .thenReturn("jwt-dependente");

        LoginRequestDTO req = criarRequest("maria@exemplo.com", "123456");
        LoginResponseDTO response = loginService.loginDependente(req);

        assertNotNull(response);
        assertEquals("jwt-dependente", response.getToken());
        assertEquals(5L, response.getId());
        assertEquals("Maria", response.getNome());
        assertEquals("maria@exemplo.com", response.getEmail());
        assertEquals("ROLE_DEPENDENTE", response.getRole());

        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(captor.capture());
        assertEquals("maria@exemplo.com", captor.getValue().getPrincipal());
        assertEquals("123456", captor.getValue().getCredentials());
    }

    @Test
    void deveLancarBusinessExceptionQuandoLoginDependenteReceberPrincipalDeOutroTipo() {
        Medico medico = new Medico();
        medico.setId(1L);
        medico.setEmail("medico@exemplo.com");

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(medico);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);

        LoginRequestDTO req = criarRequest("medico@exemplo.com", "123456");

        BusinessException ex = assertThrows(BusinessException.class, () -> loginService.loginDependente(req));
        assertEquals("E-mail ou senha inválidos", ex.getMessage());
        verifyNoInteractions(jwtService);
    }

    @Test
    void deveLancarBusinessExceptionQuandoCredenciaisDeDependenteForemInvalidas() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        LoginRequestDTO req = criarRequest("maria@exemplo.com", "errada");

        BusinessException ex = assertThrows(BusinessException.class, () -> loginService.loginDependente(req));
        assertEquals("E-mail ou senha inválidos", ex.getMessage());
        verifyNoInteractions(jwtService);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private LoginRequestDTO criarRequest(String email, String senha) {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(email);
        dto.setSenha(senha);
        return dto;
    }
}