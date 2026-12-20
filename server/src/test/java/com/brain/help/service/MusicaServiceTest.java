package com.brain.help.service;

import com.brain.help.dto.musica.MusicaDTO;
import com.brain.help.dto.musica.MusicaResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Musica;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.MusicaRepository;
import com.brain.help.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MusicaServiceTest {

    @Mock
    private MusicaRepository musicaRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @InjectMocks
    private MusicaService musicaService;

    // -------------------------------------------------------------------------
    // CADASTRAR
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarMusicaComSucesso() {
        Dependente dep = criarDependente(1L);
        MusicaDTO dto = criarMusicaDTO("Evidências", "Chitãozinho & Xororó", "Churrasco de domingo", "base64audio");
        Musica salva = criarMusica(10L, dep, "Evidências", "Chitãozinho & Xororó", "Churrasco de domingo", "base64audio");

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(musicaRepository.save(any(Musica.class))).thenReturn(salva);

        MusicaResponseDTO response = musicaService.cadastrar(dto);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Evidências", response.getNomeMusica());
        assertEquals("Chitãozinho & Xororó", response.getCantor());
        assertEquals("Churrasco de domingo", response.getLembrancas());
        assertEquals("base64audio", response.getMusica());

        ArgumentCaptor<Musica> captor = ArgumentCaptor.forClass(Musica.class);
        verify(musicaRepository).save(captor.capture());
        assertEquals(dep, captor.getValue().getDependente());
        assertEquals("Evidências", captor.getValue().getNomeMusica());
    }

    // -------------------------------------------------------------------------
    // BUSCAS
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarTodasDoLogado() {
        Dependente dep = criarDependente(1L);
        Musica m1 = criarMusica(10L, dep, "Amor de Índio", "Beto Guedes", "Lembrança 1", "audio1");
        Musica m2 = criarMusica(11L, dep, "Como Nossos Pais", "Elis Regina", "Lembrança 2", "audio2");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(musicaRepository.findByDependenteIdOrderByNomeMusicaAsc(1L)).thenReturn(List.of(m1, m2));

        List<MusicaResponseDTO> resultado = musicaService.buscarTodosDoLogado();

        assertEquals(2, resultado.size());
        assertEquals(10L, resultado.get(0).getId());
        assertEquals(11L, resultado.get(1).getId());
        verify(musicaRepository).findByDependenteIdOrderByNomeMusicaAsc(1L);
    }

    @Test
    void deveBuscarPorNomeOuCantorComTermoLimpo() {
        Dependente dep = criarDependente(1L);
        Musica entity = criarMusica(10L, dep, "Romaria", "Renato Teixeira", "Viagem", "audio");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(musicaRepository.buscarPorDependenteENomeOuCantor(1L, "Renato Teixeira")).thenReturn(List.of(entity));

        List<MusicaResponseDTO> resultado = musicaService.buscarPorNomeOuCantor("  Renato Teixeira  ");

        assertEquals(1, resultado.size());
        assertEquals("Romaria", resultado.get(0).getNomeMusica());
        verify(musicaRepository).buscarPorDependenteENomeOuCantor(1L, "Renato Teixeira");
    }

    @Test
    void deveRetornarTodasQuandoTermoDeBuscaForNuloOuEmBranco() {
        Dependente dep = criarDependente(1L);
        Musica entity = criarMusica(10L, dep, "Romaria", "Renato Teixeira", "Viagem", "audio");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(musicaRepository.findByDependenteIdOrderByNomeMusicaAsc(1L)).thenReturn(List.of(entity));

        List<MusicaResponseDTO> porNulo = musicaService.buscarPorNomeOuCantor(null);
        List<MusicaResponseDTO> porBranco = musicaService.buscarPorNomeOuCantor("   ");

        assertEquals(1, porNulo.size());
        assertEquals(1, porBranco.size());
        verify(musicaRepository, never()).buscarPorDependenteENomeOuCantor(any(), any());
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        Dependente dep = criarDependente(1L);
        Musica entity = criarMusica(10L, dep, "Tocando em Frente", "Almir Sater", "Campo", "audio");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(musicaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        MusicaResponseDTO response = musicaService.buscarPorId(10L);

        assertEquals(10L, response.getId());
        assertEquals("Tocando em Frente", response.getNomeMusica());
    }

    @Test
    void deveLancarNotFoundAoBuscarPorIdInexistenteOuDeOutroDependente() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(musicaRepository.findByIdAndDependenteId(99L, 1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> musicaService.buscarPorId(99L));
        assertEquals("Música não encontrada", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // EDITAR / DELETAR
    // -------------------------------------------------------------------------

    @Test
    void deveEditarMusicaComSucesso() {
        Dependente dep = criarDependente(1L);
        Musica entity = criarMusica(10L, dep, "Antiga", "Cantor Antigo", "Nota Antiga", "audio_antigo");
        MusicaDTO dto = criarMusicaDTO("Nova", "Cantor Novo", "Nota Nova", "audio_novo");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(musicaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(musicaRepository.save(entity)).thenReturn(entity);

        MusicaResponseDTO response = musicaService.editar(10L, dto);

        assertEquals(10L, response.getId());
        assertEquals("Nova", response.getNomeMusica());
        assertEquals("Cantor Novo", response.getCantor());
        assertEquals("Nota Nova", response.getLembrancas());
        assertEquals("audio_novo", response.getMusica());
        verify(musicaRepository).save(entity);
    }

    @Test
    void deveDeletarMusicaComSucesso() {
        Dependente dep = criarDependente(1L);
        Musica entity = criarMusica(10L, dep, "Romaria", "Renato Teixeira", "Viagem", "audio");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(musicaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        musicaService.deletar(10L);

        verify(musicaRepository).delete(entity);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Dependente criarDependente(Long id) {
        Dependente d = new Dependente();
        d.setId(id);
        return d;
    }

    private MusicaDTO criarMusicaDTO(String nomeMusica,
                                     String cantor,
                                     String lembrancas,
                                     String musica) {
        MusicaDTO dto = new MusicaDTO();
        dto.setNomeMusica(nomeMusica);
        dto.setCantor(cantor);
        dto.setLembrancas(lembrancas);
        dto.setMusica(musica);
        return dto;
    }

    private Musica criarMusica(Long id,
                               Dependente dependente,
                               String nomeMusica,
                               String cantor,
                               String lembrancas,
                               String musica) {
        Musica entity = new Musica();
        entity.setId(id);
        entity.setDependente(dependente);
        entity.setNomeMusica(nomeMusica);
        entity.setCantor(cantor);
        entity.setLembrancas(lembrancas);
        entity.setMusica(musica);
        return entity;
    }
}