package com.brain.help.controller;

import com.brain.help.dto.musica.MusicaDTO;
import com.brain.help.dto.musica.MusicaResponseDTO;
import com.brain.help.service.MusicaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MusicaControllerTest {

    @Mock
    private MusicaService musicaService;

    @InjectMocks
    private MusicaController controller;

    @Test
    void deveCadastrarMusicaComStatusCreated() {
        MusicaDTO req = criarMusicaDTO("Evidências", "Chitãozinho & Xororó", "Churrasco de domingo", "base64audio");
        MusicaResponseDTO resp = criarMusicaResponseDTO(10L, "Evidências", "Chitãozinho & Xororó", "Churrasco de domingo", "base64audio");

        when(musicaService.cadastrar(req)).thenReturn(resp);

        ResponseEntity<MusicaResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Evidências", response.getBody().getNomeMusica());
        assertEquals("Chitãozinho & Xororó", response.getBody().getCantor());
        assertEquals("base64audio", response.getBody().getMusica());
        verify(musicaService).cadastrar(req);
    }

    @Test
    void deveBuscarTodas() {
        MusicaResponseDTO m1 = criarMusicaResponseDTO(10L, "Amor de Índio", "Beto Guedes", "Lembrança 1", "audio1");
        MusicaResponseDTO m2 = criarMusicaResponseDTO(11L, "Como Nossos Pais", "Elis Regina", "Lembrança 2", "audio2");

        when(musicaService.buscarTodosDoLogado()).thenReturn(List.of(m1, m2));

        ResponseEntity<List<MusicaResponseDTO>> response = controller.buscarTodas();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        assertEquals(11L, response.getBody().get(1).getId());
        verify(musicaService).buscarTodosDoLogado();
    }

    @Test
    void deveBuscarPorId() {
        MusicaResponseDTO resp = criarMusicaResponseDTO(10L, "Tocando em Frente", "Almir Sater", "Campo", "audio");

        when(musicaService.buscarPorId(10L)).thenReturn(resp);

        ResponseEntity<MusicaResponseDTO> response = controller.buscarPorId(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Tocando em Frente", response.getBody().getNomeMusica());
        verify(musicaService).buscarPorId(10L);
    }

    @Test
    void deveBuscarPorNomeOuCantorComTermo() {
        MusicaResponseDTO resp = criarMusicaResponseDTO(10L, "Romaria", "Renato Teixeira", "Viagem", "audio");

        when(musicaService.buscarPorNomeOuCantor("Renato Teixeira")).thenReturn(List.of(resp));

        ResponseEntity<List<MusicaResponseDTO>> response = controller.buscarPorNomeOuCantor("Renato Teixeira");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Romaria", response.getBody().get(0).getNomeMusica());
        verify(musicaService).buscarPorNomeOuCantor("Renato Teixeira");
    }

    @Test
    void deveBuscarPorNomeOuCantorSemTermo() {
        MusicaResponseDTO resp = criarMusicaResponseDTO(10L, "Romaria", "Renato Teixeira", "Viagem", "audio");

        when(musicaService.buscarPorNomeOuCantor(null)).thenReturn(List.of(resp));

        ResponseEntity<List<MusicaResponseDTO>> response = controller.buscarPorNomeOuCantor(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(musicaService).buscarPorNomeOuCantor(null);
    }

    @Test
    void deveEditarMusica() {
        MusicaDTO req = criarMusicaDTO("Nova", "Cantor Novo", "Nota Nova", "audio_novo");
        MusicaResponseDTO resp = criarMusicaResponseDTO(10L, "Nova", "Cantor Novo", "Nota Nova", "audio_novo");

        when(musicaService.editar(10L, req)).thenReturn(resp);

        ResponseEntity<MusicaResponseDTO> response = controller.editar(10L, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Nova", response.getBody().getNomeMusica());
        assertEquals("audio_novo", response.getBody().getMusica());
        verify(musicaService).editar(10L, req);
    }

    @Test
    void deveDeletarMusicaComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletar(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(musicaService).deletar(10L);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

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

    private MusicaResponseDTO criarMusicaResponseDTO(Long id,
                                                     String nomeMusica,
                                                     String cantor,
                                                     String lembrancas,
                                                     String musica) {
        MusicaResponseDTO dto = new MusicaResponseDTO();
        dto.setId(id);
        dto.setNomeMusica(nomeMusica);
        dto.setCantor(cantor);
        dto.setLembrancas(lembrancas);
        dto.setMusica(musica);
        return dto;
    }
}