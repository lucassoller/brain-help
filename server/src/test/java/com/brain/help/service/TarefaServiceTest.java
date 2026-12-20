package com.brain.help.service;

import com.brain.help.dto.tarefa.TarefaDTO;
import com.brain.help.dto.tarefa.TarefaResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Tarefa;
import com.brain.help.enums.StatusTarefa;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.TarefaRepository;
import com.brain.help.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @InjectMocks
    private TarefaService tarefaService;

    // -------------------------------------------------------------------------
    // CADASTRAR
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarTarefaNaoConcluidaComSucesso() {
        Dependente dep = criarDependente(1L);
        LocalDateTime prevista = LocalDateTime.now().plusDays(3);
        TarefaDTO dto = criarTarefaDTO("Tomar água", "Beber 2L ao dia", prevista);
        Tarefa salva = criarTarefa(10L, dep, dto, StatusTarefa.NAO_CONCLUIDA, null);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(salva);

        TarefaResponseDTO response = tarefaService.cadastrar(dto);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Tomar água", response.getTarefa());
        assertEquals("Beber 2L ao dia", response.getDescricao());
        assertEquals(prevista, response.getDataPrevista());
        assertEquals(StatusTarefa.NAO_CONCLUIDA, response.getStatusTarefa());
        assertNull(response.getDataFinalizacao());

        ArgumentCaptor<Tarefa> captor = ArgumentCaptor.forClass(Tarefa.class);
        verify(tarefaRepository).save(captor.capture());
        assertEquals(dep, captor.getValue().getDependente());
        assertNotNull(captor.getValue().getDataCriacao());
        assertEquals(StatusTarefa.NAO_CONCLUIDA, captor.getValue().getStatusTarefa());
    }

    @Test
    void deveCadastrarTarefaAtrasadaQuandoDataPrevistaEstiverNoPassado() {
        Dependente dep = criarDependente(1L);
        LocalDateTime prevista = LocalDateTime.now().minusDays(2);
        TarefaDTO dto = criarTarefaDTO("Consulta", "Retorno médico", prevista);
        Tarefa salva = criarTarefa(11L, dep, dto, StatusTarefa.ATRASADA, null);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(tarefaRepository.save(any(Tarefa.class))).thenReturn(salva);

        TarefaResponseDTO response = tarefaService.cadastrar(dto);

        assertEquals(StatusTarefa.ATRASADA, response.getStatusTarefa());

        ArgumentCaptor<Tarefa> captor = ArgumentCaptor.forClass(Tarefa.class);
        verify(tarefaRepository).save(captor.capture());
        assertEquals(StatusTarefa.ATRASADA, captor.getValue().getStatusTarefa());
    }

    // -------------------------------------------------------------------------
    // BUSCAS E SINCRONIZAÇÃO
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarTodosDoLogadoESincronizarStatusAlterado() {
        Dependente dep = criarDependente(1L);
        Tarefa atrasadaMasMarcadaNaoConcluida = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Caminhada", "Parque", LocalDateTime.now().minusDays(1)),
                StatusTarefa.NAO_CONCLUIDA,
                null
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByDependenteIdOrderByDataCriacaoDesc(1L))
                .thenReturn(List.of(atrasadaMasMarcadaNaoConcluida));
        when(tarefaRepository.save(atrasadaMasMarcadaNaoConcluida))
                .thenReturn(atrasadaMasMarcadaNaoConcluida);

        List<TarefaResponseDTO> resultado = tarefaService.buscarTodosDoLogado();

        assertEquals(1, resultado.size());
        assertEquals(StatusTarefa.ATRASADA, resultado.get(0).getStatusTarefa());
        assertEquals(StatusTarefa.ATRASADA, atrasadaMasMarcadaNaoConcluida.getStatusTarefa());
        verify(tarefaRepository).save(atrasadaMasMarcadaNaoConcluida);
    }

    @Test
    void deveBuscarPorIdSemAlterarStatusQuandoTarefaEstiverConcluida() {
        Dependente dep = criarDependente(1L);
        LocalDateTime finalizacao = LocalDateTime.now().minusHours(2);
        Tarefa concluida = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Leitura", "Capítulo 1", LocalDateTime.now().minusDays(5)),
                StatusTarefa.CONCLUIDA,
                finalizacao
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(concluida));

        TarefaResponseDTO response = tarefaService.buscarPorId(10L);

        assertEquals(StatusTarefa.CONCLUIDA, response.getStatusTarefa());
        assertEquals(finalizacao, response.getDataFinalizacao());
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    void deveBuscarPorIdSemSalvarQuandoStatusJaEstiverSincronizado() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Leitura", "Capítulo 2", LocalDateTime.now().plusDays(2)),
                StatusTarefa.NAO_CONCLUIDA,
                null
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        TarefaResponseDTO response = tarefaService.buscarPorId(10L);

        assertEquals(StatusTarefa.NAO_CONCLUIDA, response.getStatusTarefa());
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    void deveLancarNotFoundAoBuscarPorIdInexistenteOuDeOutroDependente() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(99L, 1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> tarefaService.buscarPorId(99L));
        assertEquals("Tarefa não encontrada", ex.getMessage());
    }

    @Test
    void deveBuscarPorTarefaComTermoLimpo() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Fisioterapia", "Sessão", LocalDateTime.now().plusDays(1)),
                StatusTarefa.NAO_CONCLUIDA,
                null
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.buscarPorDependenteETarefa(1L, "Fisioterapia")).thenReturn(List.of(entity));

        List<TarefaResponseDTO> resultado = tarefaService.buscarPorTarefa("  Fisioterapia  ");

        assertEquals(1, resultado.size());
        assertEquals("Fisioterapia", resultado.get(0).getTarefa());
        verify(tarefaRepository).buscarPorDependenteETarefa(1L, "Fisioterapia");
    }

    @Test
    void deveRetornarTodasQuandoTermoDeBuscaForNuloOuEmBranco() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Fisioterapia", "Sessão", LocalDateTime.now().plusDays(1)),
                StatusTarefa.NAO_CONCLUIDA,
                null
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByDependenteIdOrderByDataCriacaoDesc(1L)).thenReturn(List.of(entity));

        List<TarefaResponseDTO> porNulo = tarefaService.buscarPorTarefa(null);
        List<TarefaResponseDTO> porBranco = tarefaService.buscarPorTarefa("   ");

        assertEquals(1, porNulo.size());
        assertEquals(1, porBranco.size());
        verify(tarefaRepository, never()).buscarPorDependenteETarefa(any(), any());
    }

    // -------------------------------------------------------------------------
    // EDITAR
    // -------------------------------------------------------------------------

    @Test
    void deveEditarTarefaAbertaComSucesso() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Antiga", "Velha", LocalDateTime.now().minusDays(2)),
                StatusTarefa.ATRASADA,
                null
        );
        LocalDateTime novaData = LocalDateTime.now().plusDays(5);
        TarefaDTO dto = criarTarefaDTO("Nova", "Atualizada", novaData);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(tarefaRepository.save(entity)).thenReturn(entity);

        TarefaResponseDTO response = tarefaService.editar(10L, dto);

        assertEquals("Nova", response.getTarefa());
        assertEquals("Atualizada", response.getDescricao());
        assertEquals(novaData, response.getDataPrevista());
        assertEquals(StatusTarefa.NAO_CONCLUIDA, response.getStatusTarefa());
        verify(tarefaRepository).save(entity);
    }

    @Test
    void deveLancarExcecaoAoEditarTarefaConcluida() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Concluída", "Feita", LocalDateTime.now().plusDays(1)),
                StatusTarefa.CONCLUIDA,
                LocalDateTime.now()
        );
        TarefaDTO dto = criarTarefaDTO("Nova", "Desc", LocalDateTime.now().plusDays(2));

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        BusinessException ex = assertThrows(BusinessException.class, () -> tarefaService.editar(10L, dto));
        assertEquals("Reabra a tarefa antes de editá-la", ex.getMessage());
        verify(tarefaRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // FINALIZAR / REABRIR / DELETAR / AGENDAMENTO
    // -------------------------------------------------------------------------

    @Test
    void deveFinalizarTarefaComSucesso() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Leitura", "Capítulo 1", LocalDateTime.now().plusDays(1)),
                StatusTarefa.NAO_CONCLUIDA,
                null
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(tarefaRepository.save(entity)).thenReturn(entity);

        TarefaResponseDTO response = tarefaService.finalizar(10L);

        assertEquals(StatusTarefa.CONCLUIDA, response.getStatusTarefa());
        assertNotNull(response.getDataFinalizacao());
        verify(tarefaRepository).save(entity);
    }

    @Test
    void deveLancarExcecaoAoFinalizarTarefaJaConcluida() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Leitura", "Capítulo 1", LocalDateTime.now().plusDays(1)),
                StatusTarefa.CONCLUIDA,
                LocalDateTime.now()
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        BusinessException ex = assertThrows(BusinessException.class, () -> tarefaService.finalizar(10L));
        assertEquals("Esta tarefa já foi finalizada", ex.getMessage());
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    void deveReabrirTarefaConcluidaComoNaoConcluida() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Leitura", "Capítulo 1", LocalDateTime.now().plusDays(3)),
                StatusTarefa.CONCLUIDA,
                LocalDateTime.now().minusHours(1)
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(tarefaRepository.save(entity)).thenReturn(entity);

        TarefaResponseDTO response = tarefaService.reabrir(10L);

        assertEquals(StatusTarefa.NAO_CONCLUIDA, response.getStatusTarefa());
        assertNull(response.getDataFinalizacao());
        verify(tarefaRepository).save(entity);
    }

    @Test
    void deveReabrirTarefaConcluidaVencidaComoAtrasada() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Consulta", "Retorno", LocalDateTime.now().minusDays(2)),
                StatusTarefa.CONCLUIDA,
                LocalDateTime.now().minusDays(1)
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(tarefaRepository.save(entity)).thenReturn(entity);

        TarefaResponseDTO response = tarefaService.reabrir(10L);

        assertEquals(StatusTarefa.ATRASADA, response.getStatusTarefa());
        assertNull(response.getDataFinalizacao());
        verify(tarefaRepository).save(entity);
    }

    @Test
    void deveLancarExcecaoAoReabrirTarefaQueNaoEstavaConcluida() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Leitura", "Capítulo 1", LocalDateTime.now().plusDays(1)),
                StatusTarefa.NAO_CONCLUIDA,
                null
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        BusinessException ex = assertThrows(BusinessException.class, () -> tarefaService.reabrir(10L));
        assertEquals("Esta tarefa não foi finalizada", ex.getMessage());
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    void deveDeletarTarefaComSucesso() {
        Dependente dep = criarDependente(1L);
        Tarefa entity = criarTarefa(
                10L,
                dep,
                criarTarefaDTO("Leitura", "Capítulo 1", LocalDateTime.now().plusDays(1)),
                StatusTarefa.NAO_CONCLUIDA,
                null
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(tarefaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        tarefaService.deletar(10L);

        verify(tarefaRepository).delete(entity);
    }

    @Test
    void deveMarcarTarefasAtrasadasEmSegundoPlano() {
        tarefaService.marcarTarefasAtrasadasEmSegundoPlano();

        verify(tarefaRepository).marcarTarefasAtrasadas(
                eq(StatusTarefa.NAO_CONCLUIDA),
                eq(StatusTarefa.ATRASADA),
                any(LocalDateTime.class)
        );
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Dependente criarDependente(Long id) {
        Dependente d = new Dependente();
        d.setId(id);
        return d;
    }

    private TarefaDTO criarTarefaDTO(String tarefa, String descricao, LocalDateTime dataPrevista) {
        TarefaDTO dto = new TarefaDTO();
        dto.setTarefa(tarefa);
        dto.setDescricao(descricao);
        dto.setDataPrevista(dataPrevista);
        return dto;
    }

    private Tarefa criarTarefa(Long id,
                               Dependente dependente,
                               TarefaDTO dto,
                               StatusTarefa status,
                               LocalDateTime dataFinalizacao) {
        Tarefa entity = new Tarefa();
        entity.setId(id);
        entity.setDependente(dependente);
        entity.setTarefa(dto.getTarefa());
        entity.setDescricao(dto.getDescricao());
        entity.setDataCriacao(LocalDateTime.of(2026, 12, 1, 9, 0));
        entity.setDataPrevista(dto.getDataPrevista());
        entity.setDataFinalizacao(dataFinalizacao);
        entity.setStatusTarefa(status);
        return entity;
    }
}