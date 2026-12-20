package com.brain.help.controller;

import com.brain.help.dto.desempenho.DesempenhoDTO;
import com.brain.help.dto.desempenho.DesempenhoResponseDTO;
import com.brain.help.enums.AvaliacaoDesempenho;
import com.brain.help.service.DesempenhoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DesempenhoControllerTest {

    @Mock
    private DesempenhoService desempenhoService;

    @InjectMocks
    private DesempenhoController controller;

    @Test
    void deveCadastrarDesempenhoComStatusCreated() {
        DesempenhoDTO req = criarDesempenhoDTO("Memoria visual", 90, 120, AvaliacaoDesempenho.BOA);
        DesempenhoResponseDTO resp = criarDesempenhoResponseDTO(10L, "Memoria visual", 90, 120, AvaliacaoDesempenho.BOA);

        when(desempenhoService.cadastrar(req)).thenReturn(resp);

        ResponseEntity<DesempenhoResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Memoria visual", response.getBody().getAtividade());
        assertEquals(AvaliacaoDesempenho.BOA, response.getBody().getAvaliacaoDesempenho());
        verify(desempenhoService).cadastrar(req);
    }

    @Test
    void deveBuscarTodosDoLogado() {
        DesempenhoResponseDTO d1 = criarDesempenhoResponseDTO(10L, "Ativ 1", 80, 60, AvaliacaoDesempenho.REGULAR);
        DesempenhoResponseDTO d2 = criarDesempenhoResponseDTO(11L, "Ativ 2", 95, 45, AvaliacaoDesempenho.EXCELENTE);

        when(desempenhoService.buscarTodosDoLogado()).thenReturn(List.of(d1, d2));

        ResponseEntity<List<DesempenhoResponseDTO>> response = controller.buscarTodos();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        assertEquals(11L, response.getBody().get(1).getId());
        verify(desempenhoService).buscarTodosDoLogado();
    }

    @Test
    void deveBuscarPorDependenteComDatas() {
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fim = LocalDate.of(2026, 11, 30);
        DesempenhoResponseDTO d1 = criarDesempenhoResponseDTO(10L, "Atencao", 75, 110, AvaliacaoDesempenho.REGULAR);

        when(desempenhoService.buscarDesempenhosDoVinculadoPorData(1L, inicio, fim))
                .thenReturn(List.of(d1));

        ResponseEntity<List<DesempenhoResponseDTO>> response =
                controller.buscarPorDependente(1L, inicio, fim);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        verify(desempenhoService).buscarDesempenhosDoVinculadoPorData(1L, inicio, fim);
    }

    @Test
    void deveBuscarPorDependenteSemDatas() {
        when(desempenhoService.buscarDesempenhosDoVinculadoPorData(1L, null, null))
                .thenReturn(List.of());

        ResponseEntity<List<DesempenhoResponseDTO>> response =
                controller.buscarPorDependente(1L, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(desempenhoService).buscarDesempenhosDoVinculadoPorData(1L, null, null);
    }

    @Test
    void deveEditarDesempenho() {
        DesempenhoDTO req = criarDesempenhoDTO("Nova", 95, 70, AvaliacaoDesempenho.EXCELENTE);
        DesempenhoResponseDTO resp = criarDesempenhoResponseDTO(10L, "Nova", 95, 70, AvaliacaoDesempenho.EXCELENTE);

        when(desempenhoService.editar(10L, req)).thenReturn(resp);

        ResponseEntity<DesempenhoResponseDTO> response = controller.editar(10L, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Nova", response.getBody().getAtividade());
        assertEquals(AvaliacaoDesempenho.EXCELENTE, response.getBody().getAvaliacaoDesempenho());
        verify(desempenhoService).editar(10L, req);
    }

    @Test
    void deveDeletarDesempenhoComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletar(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(desempenhoService).deletar(10L);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private DesempenhoDTO criarDesempenhoDTO(String atividade,
                                             Integer pontuacao,
                                             Integer tempoSegundos,
                                             AvaliacaoDesempenho avaliacao) {
        DesempenhoDTO dto = new DesempenhoDTO();
        dto.setAtividade(atividade);
        dto.setPontuacao(pontuacao);
        dto.setTempoSegundos(tempoSegundos);
        dto.setAvaliacaoDesempenho(avaliacao);
        return dto;
    }

    private DesempenhoResponseDTO criarDesempenhoResponseDTO(Long id,
                                                             String atividade,
                                                             Integer pontuacao,
                                                             Integer tempoSegundos,
                                                             AvaliacaoDesempenho avaliacao) {
        DesempenhoResponseDTO dto = new DesempenhoResponseDTO();
        dto.setId(id);
        dto.setAtividade(atividade);
        dto.setPontuacao(pontuacao);
        dto.setTempoSegundos(tempoSegundos);
        dto.setDataRealizacao(LocalDateTime.of(2026, 12, 1, 12, 0));
        dto.setAvaliacaoDesempenho(avaliacao);
        return dto;
    }
}