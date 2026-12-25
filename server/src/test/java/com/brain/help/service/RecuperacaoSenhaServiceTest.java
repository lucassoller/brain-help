package com.brain.help.service;

import com.brain.help.dto.senha.RecuperarSenhaDTO;
import com.brain.help.dto.senha.RedefinirSenhaDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Medico;
import com.brain.help.entity.RecuperacaoSenha;
import com.brain.help.exception.BusinessException;
import com.brain.help.repository.DependenteRepository;
import com.brain.help.repository.MedicoRepository;
import com.brain.help.repository.RecuperacaoSenhaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecuperacaoSenhaServiceTest {

    @Mock
    private RecuperacaoSenhaRepository recuperacaoSenhaRepository;

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private DependenteRepository dependenteRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private RecuperacaoSenhaService recuperacaoSenhaService;

    // -------------------------------------------------------------------------
    // SOLICITAR RECUPERAÇÃO - MÉDICO
    // -------------------------------------------------------------------------

    @Test
    void deveSolicitarRecuperacaoMedicoComUrlNormalizada() {
        ReflectionTestUtils.setField(recuperacaoSenhaService, "frontendUrl", "  https://brainhelp.app/// ");

        Medico medico = new Medico();
        medico.setId(1L);
        medico.setEmail("joao@exemplo.com");

        when(medicoRepository.findByEmail("joao@exemplo.com")).thenReturn(Optional.of(medico));
        when(recuperacaoSenhaRepository.save(any(RecuperacaoSenha.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RecuperarSenhaDTO dto = new RecuperarSenhaDTO();
        dto.setEmail("joao@exemplo.com");

        recuperacaoSenhaService.solicitarRecuperacaoMedico(dto);

        ArgumentCaptor<RecuperacaoSenha> captor = ArgumentCaptor.forClass(RecuperacaoSenha.class);
        verify(recuperacaoSenhaRepository).save(captor.capture());
        RecuperacaoSenha salvo = captor.getValue();

        assertNotNull(salvo.getToken());
        assertSame(medico, salvo.getMedico());
        assertNull(salvo.getDependente());
        assertFalse(salvo.isUsado());
        assertNotNull(salvo.getExpiracao());
        assertTrue(salvo.getExpiracao().isAfter(LocalDateTime.now().plusMinutes(25)));

        verify(emailService).enviarEmail(
                eq("joao@exemplo.com"),
                eq("https://brainhelp.app/redefinir-senha?token=" + salvo.getToken())
        );
    }

    @Test
    void naoDeveEnviarEmailQuandoMedicoNaoExistir() {
        RecuperarSenhaDTO dto = new RecuperarSenhaDTO();
        dto.setEmail("inexistente@exemplo.com");

        when(medicoRepository.findByEmail("inexistente@exemplo.com")).thenReturn(Optional.empty());

        recuperacaoSenhaService.solicitarRecuperacaoMedico(dto);

        verifyNoInteractions(recuperacaoSenhaRepository, emailService);
    }

    @Test
    void deveLancarBusinessExceptionQuandoFalharAoEnviarEmailDeMedico() {
        ReflectionTestUtils.setField(recuperacaoSenhaService, "frontendUrl", null);

        Medico medico = new Medico();
        medico.setId(1L);
        medico.setEmail("joao@exemplo.com");

        when(medicoRepository.findByEmail("joao@exemplo.com")).thenReturn(Optional.of(medico));
        when(recuperacaoSenhaRepository.save(any(RecuperacaoSenha.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new RuntimeException("SMTP falhou"))
                .when(emailService).enviarEmail(eq("joao@exemplo.com"), anyString());

        RecuperarSenhaDTO dto = new RecuperarSenhaDTO();
        dto.setEmail("joao@exemplo.com");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> recuperacaoSenhaService.solicitarRecuperacaoMedico(dto));
        assertTrue(ex.getMessage().startsWith("Não foi possível enviar o e-mail de recuperação"));
    }

    // -------------------------------------------------------------------------
    // SOLICITAR RECUPERAÇÃO - DEPENDENTE
    // -------------------------------------------------------------------------

    @Test
    void deveSolicitarRecuperacaoDependenteComFallbackLocalhost() {
        ReflectionTestUtils.setField(recuperacaoSenhaService, "frontendUrl", "   ");

        Dependente dependente = new Dependente();
        dependente.setId(5L);
        dependente.setEmail("maria@exemplo.com");

        when(dependenteRepository.findByEmail("maria@exemplo.com")).thenReturn(Optional.of(dependente));
        when(recuperacaoSenhaRepository.save(any(RecuperacaoSenha.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RecuperarSenhaDTO dto = new RecuperarSenhaDTO();
        dto.setEmail("maria@exemplo.com");

        recuperacaoSenhaService.solicitarRecuperacaoDependente(dto);

        ArgumentCaptor<RecuperacaoSenha> captor = ArgumentCaptor.forClass(RecuperacaoSenha.class);
        verify(recuperacaoSenhaRepository).save(captor.capture());
        RecuperacaoSenha salvo = captor.getValue();

        assertNull(salvo.getMedico());
        assertSame(dependente, salvo.getDependente());
        verify(emailService).enviarEmail(
                eq("maria@exemplo.com"),
                eq("http://localhost:5173/redefinir-senha?token=" + salvo.getToken())
        );
    }

    @Test
    void naoDeveEnviarEmailQuandoDependenteNaoExistir() {
        RecuperarSenhaDTO dto = new RecuperarSenhaDTO();
        dto.setEmail("inexistente@exemplo.com");

        when(dependenteRepository.findByEmail("inexistente@exemplo.com")).thenReturn(Optional.empty());

        recuperacaoSenhaService.solicitarRecuperacaoDependente(dto);

        verifyNoInteractions(recuperacaoSenhaRepository, emailService);
    }

    // -------------------------------------------------------------------------
    // REDEFINIR SENHA
    // -------------------------------------------------------------------------

    @Test
    void deveRedefinirSenhaDeMedicoComSucesso() {
        Medico medico = new Medico();
        medico.setId(1L);
        medico.setSenha("hash_antigo");

        RecuperacaoSenha recuperacao = new RecuperacaoSenha();
        recuperacao.setToken("token-medico");
        recuperacao.setMedico(medico);
        recuperacao.setExpiracao(LocalDateTime.now().plusMinutes(15));
        recuperacao.setUsado(false);

        RedefinirSenhaDTO dto = criarRedefinirDTO("token-medico", "novaSenha123", "novaSenha123");

        when(recuperacaoSenhaRepository.findByToken("token-medico")).thenReturn(Optional.of(recuperacao));
        when(passwordEncoder.encode("novaSenha123")).thenReturn("hash_novo");

        recuperacaoSenhaService.redefinirSenha(dto);

        assertEquals("hash_novo", medico.getSenha());
        assertTrue(recuperacao.isUsado());
        verify(medicoRepository).save(medico);
        verify(dependenteRepository, never()).save(any());
        verify(recuperacaoSenhaRepository).save(recuperacao);
    }

    @Test
    void deveRedefinirSenhaDeDependenteComSucesso() {
        Dependente dependente = new Dependente();
        dependente.setId(2L);
        dependente.setSenhaHash("hash_antigo");

        RecuperacaoSenha recuperacao = new RecuperacaoSenha();
        recuperacao.setToken("token-dep");
        recuperacao.setDependente(dependente);
        recuperacao.setExpiracao(LocalDateTime.now().plusMinutes(15));
        recuperacao.setUsado(false);

        RedefinirSenhaDTO dto = criarRedefinirDTO("token-dep", "novaSenha123", "novaSenha123");

        when(recuperacaoSenhaRepository.findByToken("token-dep")).thenReturn(Optional.of(recuperacao));
        when(passwordEncoder.encode("novaSenha123")).thenReturn("hash_novo");

        recuperacaoSenhaService.redefinirSenha(dto);

        assertEquals("hash_novo", dependente.getSenhaHash());
        assertTrue(recuperacao.isUsado());
        verify(dependenteRepository).save(dependente);
        verify(medicoRepository, never()).save(any());
        verify(recuperacaoSenhaRepository).save(recuperacao);
    }

    @Test
    void deveLancarExcecaoQuandoSenhasNaoCoincidirem() {
        RedefinirSenhaDTO dto = criarRedefinirDTO("token", "senha1", "senha2");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> recuperacaoSenhaService.redefinirSenha(dto));
        assertEquals("As senhas não coincidem", ex.getMessage());
        verifyNoInteractions(recuperacaoSenhaRepository, passwordEncoder);
    }

    @Test
    void deveLancarExcecaoQuandoTokenForInvalido() {
        RedefinirSenhaDTO dto = criarRedefinirDTO("invalido", "senha123", "senha123");
        when(recuperacaoSenhaRepository.findByToken("invalido")).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> recuperacaoSenhaService.redefinirSenha(dto));
        assertEquals("Link inválido ou expirado", ex.getMessage());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void deveLancarExcecaoQuandoTokenJaFoiUtilizado() {
        RecuperacaoSenha recuperacao = new RecuperacaoSenha();
        recuperacao.setToken("usado");
        recuperacao.setUsado(true);
        recuperacao.setExpiracao(LocalDateTime.now().plusMinutes(15));

        RedefinirSenhaDTO dto = criarRedefinirDTO("usado", "senha123", "senha123");
        when(recuperacaoSenhaRepository.findByToken("usado")).thenReturn(Optional.of(recuperacao));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> recuperacaoSenhaService.redefinirSenha(dto));
        assertEquals("Link já utilizado", ex.getMessage());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void deveLancarExcecaoQuandoTokenEstiverExpirado() {
        RecuperacaoSenha recuperacao = new RecuperacaoSenha();
        recuperacao.setToken("expirado");
        recuperacao.setUsado(false);
        recuperacao.setExpiracao(LocalDateTime.now().minusMinutes(1));

        RedefinirSenhaDTO dto = criarRedefinirDTO("expirado", "senha123", "senha123");
        when(recuperacaoSenhaRepository.findByToken("expirado")).thenReturn(Optional.of(recuperacao));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> recuperacaoSenhaService.redefinirSenha(dto));
        assertEquals("Link expirado", ex.getMessage());
        verifyNoInteractions(passwordEncoder);
    }

    // -------------------------------------------------------------------------
    // LIMPEZA AGENDADA
    // -------------------------------------------------------------------------

    @Test
    void deveLimparTokensExpirados() {
        recuperacaoSenhaService.limparTokensExpirados();

        verify(recuperacaoSenhaRepository).deleteByExpiracaoBefore(any(LocalDateTime.class));
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private RedefinirSenhaDTO criarRedefinirDTO(String token, String novaSenha, String confirmarSenha) {
        RedefinirSenhaDTO dto = new RedefinirSenhaDTO();
        dto.setToken(token);
        dto.setNovaSenha(novaSenha);
        dto.setConfirmarSenha(confirmarSenha);
        return dto;
    }
}