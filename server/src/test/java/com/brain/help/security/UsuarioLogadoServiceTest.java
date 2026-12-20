package com.brain.help.security;

import com.brain.help.entity.Dependente;
import com.brain.help.entity.Medico;
import com.brain.help.repository.DependenteRepository;
import com.brain.help.repository.MedicoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioLogadoServiceTest {

    @Mock
    private DependenteRepository dependenteRepository;

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private UsuarioLogadoService usuarioLogadoService;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    // -------------------------------------------------------------------------
    // SESSÃO / AUTENTICAÇÃO INVÁLIDA
    // -------------------------------------------------------------------------

    @Test
    void deveLancarExcecaoQuandoNaoHaAutenticacaoNoContexto() {
        SecurityContextHolder.clearContext();

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioLogadoService.getDependenteLogado()
        );
        assertEquals("Nenhum usuário autenticado na sessão.", ex.getMessage());
        verifyNoInteractions(dependenteRepository, medicoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoAutenticacaoNaoEstaAutenticada() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(false);
        SecurityContextHolder.getContext().setAuthentication(auth);

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioLogadoService.getMedicoLogado()
        );
        assertEquals("Nenhum usuário autenticado na sessão.", ex.getMessage());
        verifyNoInteractions(dependenteRepository, medicoRepository);
    }

    @Test
    void deveLancarExcecaoQuandoNomeDoUsuarioForNulo() {
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn(null);
        SecurityContextHolder.getContext().setAuthentication(auth);

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioLogadoService.getDependenteIdLogado()
        );
        assertEquals("Nenhum usuário autenticado na sessão.", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // DEPENDENTE
    // -------------------------------------------------------------------------

    @Test
    void deveRetornarDependenteQuandoPrincipalJaForDependente() {
        Dependente dependente = new Dependente();
        dependente.setId(10L);
        dependente.setEmail("helena@exemplo.com");

        Authentication auth = new UsernamePasswordAuthenticationToken(
                dependente, null, List.of(() -> "ROLE_DEPENDENTE")
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        Dependente resultado = usuarioLogadoService.getDependenteLogado();

        assertSame(dependente, resultado);
        verifyNoInteractions(dependenteRepository);
    }

    @Test
    void deveBuscarDependentePorEmailQuandoPrincipalNaoForDependente() {
        Dependente dependente = new Dependente();
        dependente.setId(10L);
        dependente.setEmail("helena@exemplo.com");

        Authentication auth = new UsernamePasswordAuthenticationToken(
                "helena@exemplo.com", null, List.of(() -> "ROLE_DEPENDENTE")
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(dependenteRepository.findByEmail("helena@exemplo.com")).thenReturn(Optional.of(dependente));

        Long id = usuarioLogadoService.getDependenteIdLogado();

        assertEquals(10L, id);
        verify(dependenteRepository).findByEmail("helena@exemplo.com");
    }

    @Test
    void deveLancarExcecaoQuandoDependenteNaoForEncontradoPorEmail() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "inexistente@exemplo.com", null, List.of(() -> "ROLE_DEPENDENTE")
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(dependenteRepository.findByEmail("inexistente@exemplo.com")).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioLogadoService.getDependenteLogado()
        );
        assertEquals("Dependente não encontrado: inexistente@exemplo.com", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // MÉDICO
    // -------------------------------------------------------------------------

    @Test
    void deveRetornarMedicoQuandoPrincipalJaForMedico() {
        Medico medico = new Medico();
        medico.setId(25L);
        medico.setEmail("joao@exemplo.com");

        Authentication auth = new UsernamePasswordAuthenticationToken(
                medico, null, List.of(() -> "ROLE_MEDICO")
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        Medico resultado = usuarioLogadoService.getMedicoLogado();

        assertSame(medico, resultado);
        verifyNoInteractions(medicoRepository);
    }

    @Test
    void deveBuscarMedicoPorEmailQuandoPrincipalNaoForMedico() {
        Medico medico = new Medico();
        medico.setId(25L);
        medico.setEmail("joao@exemplo.com");

        Authentication auth = new UsernamePasswordAuthenticationToken(
                "joao@exemplo.com", null, List.of(() -> "ROLE_MEDICO")
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(medicoRepository.findByEmail("joao@exemplo.com")).thenReturn(Optional.of(medico));

        Long id = usuarioLogadoService.getMedicoIdLogado();

        assertEquals(25L, id);
        verify(medicoRepository).findByEmail("joao@exemplo.com");
    }

    @Test
    void deveLancarExcecaoQuandoMedicoNaoForEncontradoPorEmail() {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "inexistente@exemplo.com", null, List.of(() -> "ROLE_MEDICO")
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        when(medicoRepository.findByEmail("inexistente@exemplo.com")).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioLogadoService.getMedicoLogado()
        );
        assertEquals("Médico não encontrado: inexistente@exemplo.com", ex.getMessage());
    }
}