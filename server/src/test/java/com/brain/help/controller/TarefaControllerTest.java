package com.brain.help.controller;

import com.brain.help.dto.tarefa.TarefaDTO;
import com.brain.help.dto.tarefa.TarefaResponseDTO;
import com.brain.help.enums.StatusTarefa;
import com.brain.help.service.TarefaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaControllerTest {

    @Mock
    private TarefaService tarefaService;

    @InjectMocks
    private TarefaController controller;

    @Test
    void deveCadastrarTarefaComStatusCreated() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 23, 9, 0);
        TarefaDTO req = criarTarefaDTO("Tomar água", "Beber 2L ao dia", prevista);
        TarefaResponseDTO resp = criarTarefaResponseDTO(
                10L, "Tomar água", "Beber 2L ao dia", prevista, null, StatusTarefa.NAO_CONCLUIDA
        );

        when(tarefaService.cadastrar(req)).thenReturn(resp);

        ResponseEntity<TarefaResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Tomar água", response.getBody().getTarefa());
        assertEquals(StatusTarefa.NAO_CONCLUIDA, response.getBody().getStatusTarefa());
        verify(tarefaService).cadastrar(req);
    }

    @Test
    void deveBuscarTodas() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 23, 9, 0);
        TarefaResponseDTO t1 = criarTarefaResponseDTO(10L, "Tarefa 1", "Desc 1", prevista, null, StatusTarefa.NAO_CONCLUIDA);
        TarefaResponseDTO t2 = criarTarefaResponseDTO(11L, "Tarefa 2", "Desc 2", prevista.minusDays(2), null, StatusTarefa.ATRASADA);

        when(tarefaService.buscarTodosDoLogado()).thenReturn(List.of(t1, t2));

        ResponseEntity<List<TarefaResponseDTO>> response = controller.buscarTodas();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        assertEquals(11L, response.getBody().get(1).getId());
        verify(tarefaService).buscarTodosDoLogado();
    }

    @Test
    void deveBuscarPorId() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 23, 9, 0);
        TarefaResponseDTO resp = criarTarefaResponseDTO(10L, "Leitura", "Capítulo 1", prevista, null, StatusTarefa.NAO_CONCLUIDA);

        when(tarefaService.buscarPorId(10L)).thenReturn(resp);

        ResponseEntity<TarefaResponseDTO> response = controller.buscarPorId(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Leitura", response.getBody().getTarefa());
        verify(tarefaService).buscarPorId(10L);
    }

    @Test
    void deveBuscarPorTarefaComTermo() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 23, 9, 0);
        TarefaResponseDTO resp = criarTarefaResponseDTO(10L, "Fisioterapia", "Sessão", prevista, null, StatusTarefa.NAO_CONCLUIDA);

        when(tarefaService.buscarPorTarefa("Fisioterapia")).thenReturn(List.of(resp));

        ResponseEntity<List<TarefaResponseDTO>> response = controller.buscarPorTarefa("Fisioterapia");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Fisioterapia", response.getBody().get(0).getTarefa());
        verify(tarefaService).buscarPorTarefa("Fisioterapia");
    }

    @Test
    void deveBuscarPorTarefaSemTermo() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 23, 9, 0);
        TarefaResponseDTO resp = criarTarefaResponseDTO(10L, "Fisioterapia", "Sessão", prevista, null, StatusTarefa.NAO_CONCLUIDA);

        when(tarefaService.buscarPorTarefa(null)).thenReturn(List.of(resp));

        ResponseEntity<List<TarefaResponseDTO>> response = controller.buscarPorTarefa(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(tarefaService).buscarPorTarefa(null);
    }

    @Test
    void deveEditarTarefa() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 28, 9, 0);
        TarefaDTO req = criarTarefaDTO("Nova", "Atualizada", prevista);
        TarefaResponseDTO resp = criarTarefaResponseDTO(10L, "Nova", "Atualizada", prevista, null, StatusTarefa.NAO_CONCLUIDA);

        when(tarefaService.editar(10L, req)).thenReturn(resp);

        ResponseEntity<TarefaResponseDTO> response = controller.editar(10L, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Nova", response.getBody().getTarefa());
        verify(tarefaService).editar(10L, req);
    }

    @Test
    void deveFinalizarTarefa() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 23, 9, 0);
        LocalDateTime finalizacao = LocalDateTime.of(2026, 12, 20, 1, 0);
        TarefaResponseDTO resp = criarTarefaResponseDTO(10L, "Leitura", "Capítulo 1", prevista, finalizacao, StatusTarefa.CONCLUIDA);

        when(tarefaService.finalizar(10L)).thenReturn(resp);

        ResponseEntity<TarefaResponseDTO> response = controller.finalizar(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(StatusTarefa.CONCLUIDA, response.getBody().getStatusTarefa());
        assertEquals(finalizacao, response.getBody().getDataFinalizacao());
        verify(tarefaService).finalizar(10L);
    }

    @Test
    void deveReabrirTarefa() {
        LocalDateTime prevista = LocalDateTime.of(2026, 12, 23, 9, 0);
        TarefaResponseDTO resp = criarTarefaResponseDTO(10L, "Leitura", "Capítulo 1", prevista, null, StatusTarefa.NAO_CONCLUIDA);

        when(tarefaService.reabrir(10L)).thenReturn(resp);

        ResponseEntity<TarefaResponseDTO> response = controller.reabrir(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(StatusTarefa.NAO_CONCLUIDA, response.getBody().getStatusTarefa());
        assertNull(response.getBody().getDataFinalizacao());
        verify(tarefaService).reabrir(10L);
    }

    @Test
    void deveDeletarTarefaComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletar(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(tarefaService).deletar(10L);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private TarefaDTO criarTarefaDTO(String tarefa, String descricao, LocalDateTime dataPrevista) {
        TarefaDTO dto = new TarefaDTO();
        dto.setTarefa(tarefa);
        dto.setDescricao(descricao);
        dto.setDataPrevista(dataPrevista);
        return dto;
    }

    private TarefaResponseDTO criarTarefaResponseDTO(Long id,
                                                     String tarefa,
                                                     String descricao,
                                                     LocalDateTime dataPrevista,
                                                     LocalDateTime dataFinalizacao,
                                                     StatusTarefa status) {
        TarefaResponseDTO dto = new TarefaResponseDTO();
        dto.setId(id);
        dto.setTarefa(tarefa);
        dto.setDescricao(descricao);
        dto.setDataCriacao(LocalDateTime.of(2026, 12, 1, 9, 0));
        dto.setDataPrevista(dataPrevista);
        dto.setDataFinalizacao(dataFinalizacao);
        dto.setStatusTarefa(status);
        return dto;
    }
}