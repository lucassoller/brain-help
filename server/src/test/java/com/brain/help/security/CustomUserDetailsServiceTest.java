package com.brain.help.security;

import com.brain.help.entity.Dependente;
import com.brain.help.entity.Medico;
import com.brain.help.repository.DependenteRepository;
import com.brain.help.repository.MedicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private DependenteRepository dependenteRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void deveCarregarMedicoPorEmail() {
        Medico medico = new Medico();
        medico.setId(1L);
        medico.setEmail("medico@brainhelp.com");

        when(medicoRepository.findByEmail("medico@brainhelp.com")).thenReturn(Optional.of(medico));

        UserDetails result = service.loadUserByUsername("medico@brainhelp.com");

        assertSame(medico, result);
        verify(dependenteRepository, never()).findByEmail(any());
    }

    @Test
    void deveCarregarDependenteQuandoNaoForMedico() {
        Dependente dependente = new Dependente();
        dependente.setId(2L);
        dependente.setEmail("dep@brainhelp.com");

        when(medicoRepository.findByEmail("dep@brainhelp.com")).thenReturn(Optional.empty());
        when(dependenteRepository.findByEmail("dep@brainhelp.com")).thenReturn(Optional.of(dependente));

        UserDetails result = service.loadUserByUsername("dep@brainhelp.com");

        assertSame(dependente, result);
    }

    @Test
    void deveLancarUsernameNotFoundExceptionQuandoNaoEncontrarUsuario() {
        when(medicoRepository.findByEmail("naoexiste@brainhelp.com")).thenReturn(Optional.empty());
        when(dependenteRepository.findByEmail("naoexiste@brainhelp.com")).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("naoexiste@brainhelp.com")
        );
        assertEquals("Usuário não encontrado com o e-mail: naoexiste@brainhelp.com", ex.getMessage());
    }
}