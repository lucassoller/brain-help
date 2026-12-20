package com.brain.help.controller;

import com.brain.help.dto.dependente.DependenteDTO;
import com.brain.help.dto.dependente.DependenteResponseDTO;
import com.brain.help.dto.login.LoginRequestDTO;
import com.brain.help.dto.login.LoginResponseDTO;
import com.brain.help.dto.medico.MedicoDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.RecuperarSenhaDTO;
import com.brain.help.dto.senha.RedefinirSenhaDTO;
import com.brain.help.service.DependenteService;
import com.brain.help.service.LoginService;
import com.brain.help.service.MedicoService;
import com.brain.help.service.RecuperacaoSenhaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private LoginService loginService;

    @Mock
    private RecuperacaoSenhaService recuperacaoSenhaService;

    @Mock
    private MedicoService medicoService;

    @Mock
    private DependenteService dependenteService;

    @InjectMocks
    private AuthController controller;

    // -------------------------------------------------------------------------
    // LOGIN
    // -------------------------------------------------------------------------

    @Test
    void deveAutenticarMedicoComStatusOk() {
        LoginRequestDTO req = new LoginRequestDTO();
        req.setEmail("joao@exemplo.com");
        req.setSenha("123456");

        LoginResponseDTO resp = LoginResponseDTO.builder()
                .token("jwt-medico")
                .id(1L)
                .nome("João")
                .email("joao@exemplo.com")
                .role("ROLE_MEDICO")
                .build();

        when(loginService.loginMedico(req)).thenReturn(resp);

        ResponseEntity<LoginResponseDTO> response = controller.loginMedico(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("jwt-medico", response.getBody().getToken());
        assertEquals("ROLE_MEDICO", response.getBody().getRole());
        verify(loginService).loginMedico(req);
    }

    @Test
    void deveAutenticarDependenteComStatusOk() {
        LoginRequestDTO req = new LoginRequestDTO();
        req.setEmail("maria@exemplo.com");
        req.setSenha("123456");

        LoginResponseDTO resp = LoginResponseDTO.builder()
                .token("jwt-dependente")
                .id(5L)
                .nome("Maria")
                .email("maria@exemplo.com")
                .role("ROLE_DEPENDENTE")
                .build();

        when(loginService.loginDependente(req)).thenReturn(resp);

        ResponseEntity<LoginResponseDTO> response = controller.loginDependente(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("jwt-dependente", response.getBody().getToken());
        assertEquals("ROLE_DEPENDENTE", response.getBody().getRole());
        verify(loginService).loginDependente(req);
    }

    // -------------------------------------------------------------------------
    // CADASTRO
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarMedicoComStatusCreated() throws Exception {
        MedicoDTO req = new MedicoDTO();
        req.setNome("João");
        req.setEmail("joao@exemplo.com");

        MedicoResponseDTO resp = new MedicoResponseDTO();
        resp.setId(1L);
        resp.setNome("João");
        resp.setEmail("joao@exemplo.com");

        when(medicoService.criar(req)).thenReturn(resp);

        ResponseEntity<MedicoResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("João", response.getBody().getNome());
        verify(medicoService).criar(req);
    }

    @Test
    void deveCadastrarDependenteComStatusCreated() throws Exception {
        DependenteDTO req = new DependenteDTO();
        req.setNome("Maria");
        req.setEmail("maria@exemplo.com");

        DependenteResponseDTO resp = new DependenteResponseDTO();
        resp.setId(5L);
        resp.setNome("Maria");
        resp.setEmail("maria@exemplo.com");

        when(dependenteService.criar(req)).thenReturn(resp);

        ResponseEntity<DependenteResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(5L, response.getBody().getId());
        assertEquals("Maria", response.getBody().getNome());
        verify(dependenteService).criar(req);
    }

    // -------------------------------------------------------------------------
    // RECUPERAÇÃO E REDEFINIÇÃO DE SENHA
    // -------------------------------------------------------------------------

    @Test
    void deveSolicitarRecuperacaoSenhaMedicoComStatusNoContent() {
        RecuperarSenhaDTO req = new RecuperarSenhaDTO();
        req.setEmail("joao@exemplo.com");

        ResponseEntity<Void> response = controller.recuperarSenhaMedico(req);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(recuperacaoSenhaService).solicitarRecuperacaoMedico(req);
    }

    @Test
    void deveSolicitarRecuperacaoSenhaDependenteComStatusNoContent() {
        RecuperarSenhaDTO req = new RecuperarSenhaDTO();
        req.setEmail("maria@exemplo.com");

        ResponseEntity<Void> response = controller.recuperarSenhaDependente(req);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(recuperacaoSenhaService).solicitarRecuperacaoDependente(req);
    }

    @Test
    void deveRedefinirSenhaComStatusNoContent() {
        RedefinirSenhaDTO req = new RedefinirSenhaDTO();
        req.setToken("token-123");
        req.setNovaSenha("novaSenha123");
        req.setConfirmarSenha("novaSenha123");

        ResponseEntity<Void> response = controller.redefinirSenha(req);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(recuperacaoSenhaService).redefinirSenha(req);
    }
}