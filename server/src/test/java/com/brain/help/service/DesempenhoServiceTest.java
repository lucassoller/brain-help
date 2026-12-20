package com.brain.help.service;

import com.brain.help.dto.desempenho.DesempenhoDTO;
import com.brain.help.dto.desempenho.DesempenhoResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Desempenho;
import com.brain.help.entity.Medico;
import com.brain.help.enums.AvaliacaoDesempenho;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.DependenteRepository;
import com.brain.help.repository.DesempenhoRepository;
import com.brain.help.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DesempenhoServiceTest {

    @Mock
    private DesempenhoRepository desempenhoRepository;

    @Mock
    private DependenteRepository dependenteRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @InjectMocks
    private DesempenhoService desempenhoService;

    // -------------------------------------------------------------------------
    // CADASTRAR
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarDesempenhoComSucesso() {
        Dependente dep = criarDependente(1L, null);
        DesempenhoDTO dto = criarDesempenhoDTO("Memoria visual", 90, 120, AvaliacaoDesempenho.BOA);

        Desempenho salvo = criarDesempenho(10L, dep, dto);
        salvo.setDataRealizacao(LocalDateTime.of(2026, 12, 1, 10, 0));

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(desempenhoRepository.save(any(Desempenho.class))).thenReturn(salvo);

        DesempenhoResponseDTO response = desempenhoService.cadastrar(dto);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Memoria visual", response.getAtividade());
        assertEquals(90, response.getPontuacao());
        assertEquals(120, response.getTempoSegundos());
        assertEquals(AvaliacaoDesempenho.BOA, response.getAvaliacaoDesempenho());
        assertEquals(LocalDateTime.of(2026, 12, 1, 10, 0), response.getDataRealizacao());

        ArgumentCaptor<Desempenho> captor = ArgumentCaptor.forClass(Desempenho.class);
        verify(desempenhoRepository).save(captor.capture());
        assertEquals(dep, captor.getValue().getDependente());
        assertEquals(AvaliacaoDesempenho.BOA,  captor.getValue().getAvaliacaoDesempenho());
        assertNotNull(captor.getValue().getDataRealizacao());
    }

    // -------------------------------------------------------------------------
    // BUSCAS DO DEPENDENTE LOGADO
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarTodosDoLogado() {
        Dependente dep = criarDependente(1L, null);
        Desempenho d1 = criarDesempenho(10L, dep, criarDesempenhoDTO("Ativ 1", 80, 60, AvaliacaoDesempenho.REGULAR));
        Desempenho d2 = criarDesempenho(11L, dep, criarDesempenhoDTO("Ativ 2", 95, 45, AvaliacaoDesempenho.EXCELENTE));

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(desempenhoRepository.findByDependenteIdOrderByDataRealizacaoDesc(1L))
                .thenReturn(List.of(d1, d2));

        List<DesempenhoResponseDTO> resultado = desempenhoService.buscarTodosDoLogado();

        assertEquals(2, resultado.size());
        assertEquals(10L, resultado.get(0).getId());
        assertEquals(11L, resultado.get(1).getId());
        verify(desempenhoRepository).findByDependenteIdOrderByDataRealizacaoDesc(1L);
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        Dependente dep = criarDependente(1L, null);
        Desempenho entity = criarDesempenho(10L, dep, criarDesempenhoDTO("Memoria", 88, 90, AvaliacaoDesempenho.BOA));

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(desempenhoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        DesempenhoResponseDTO response = desempenhoService.buscarPorId(10L);

        assertEquals(10L, response.getId());
        assertEquals("Memoria", response.getAtividade());
    }

    @Test
    void deveLancarNotFoundAoBuscarPorIdInexistenteOuDeOutroDependente() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(desempenhoRepository.findByIdAndDependenteId(99L, 1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> desempenhoService.buscarPorId(99L));
        assertEquals("Registro de desempenho não encontrado", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // BUSCAR DO VINCULADO POR DATA (MÉDICO)
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarDesempenhosDoVinculadoPorDataComIntervaloCompleto() {
        Medico medico = criarMedico(10L);
        Dependente dep = criarDependente(1L, medico);
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fim = LocalDate.of(2026, 11, 30);

        Desempenho d1 = criarDesempenho(10L, dep, criarDesempenhoDTO("Atencao", 75, 110, AvaliacaoDesempenho.REGULAR));

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dep));
        when(desempenhoRepository.buscarDesempenhosDoVinculadoPorData(
                1L,
                inicio.atStartOfDay(),
                fim.atTime(LocalTime.MAX)
        )).thenReturn(List.of(d1));

        List<DesempenhoResponseDTO> resultado =
                desempenhoService.buscarDesempenhosDoVinculadoPorData(1L, inicio, fim);

        assertEquals(1, resultado.size());
        assertEquals(10L, resultado.get(0).getId());
        verify(desempenhoRepository).buscarDesempenhosDoVinculadoPorData(
                1L,
                inicio.atStartOfDay(),
                fim.atTime(LocalTime.MAX)
        );
    }

    @Test
    void deveBuscarDesempenhosDoVinculadoSemDatas() {
        Medico medico = criarMedico(10L);
        Dependente dep = criarDependente(1L, medico);

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dep));
        when(desempenhoRepository.buscarDesempenhosDoVinculadoPorData(1L, null, null))
                .thenReturn(List.of());

        List<DesempenhoResponseDTO> resultado =
                desempenhoService.buscarDesempenhosDoVinculadoPorData(1L, null, null);

        assertTrue(resultado.isEmpty());
        verify(desempenhoRepository).buscarDesempenhosDoVinculadoPorData(1L, null, null);
    }

    @Test
    void deveLancarNotFoundQuandoDependenteNaoExistirNaBuscaPorData() {
        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> desempenhoService.buscarDesempenhosDoVinculadoPorData(99L, null, null));
        assertEquals("Dependente não encontrado", ex.getMessage());
        verifyNoInteractions(desempenhoRepository);
    }

    @Test
    void deveLancarBusinessExceptionQuandoDependenteNaoEstiverVinculado() {
        Dependente dep = criarDependente(1L, null);

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dep));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> desempenhoService.buscarDesempenhosDoVinculadoPorData(1L, null, null));
        assertEquals("Este dependente não está vinculado ao seu perfil", ex.getMessage());
        verifyNoInteractions(desempenhoRepository);
    }

    @Test
    void deveLancarBusinessExceptionQuandoDependenteEstiverVinculadoAOutroMedico() {
        Medico outroMedico = criarMedico(20L);
        Dependente dep = criarDependente(1L, outroMedico);

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dep));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> desempenhoService.buscarDesempenhosDoVinculadoPorData(1L, null, null));
        assertEquals("Este dependente não está vinculado ao seu perfil", ex.getMessage());
        verifyNoInteractions(desempenhoRepository);
    }

    @Test
    void deveLancarBusinessExceptionQuandoDataInicialMaiorQueFinal() {
        Medico medico = criarMedico(10L);
        Dependente dep = criarDependente(1L, medico);
        LocalDate inicio = LocalDate.of(2026, 12, 10);
        LocalDate fim = LocalDate.of(2026, 12, 1);

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dep));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> desempenhoService.buscarDesempenhosDoVinculadoPorData(1L, inicio, fim));
        assertEquals("A data inicial não pode ser maior que a data final", ex.getMessage());
        verifyNoInteractions(desempenhoRepository);
    }

    // -------------------------------------------------------------------------
    // EDITAR / DELETAR
    // -------------------------------------------------------------------------

    @Test
    void deveEditarDesempenhoComSucesso() {
        Dependente dep = criarDependente(1L, null);
        Desempenho entity = criarDesempenho(10L, dep, criarDesempenhoDTO("Antiga", 50, 120, AvaliacaoDesempenho.RUIM));
        DesempenhoDTO dto = criarDesempenhoDTO("Nova", 95, 70, AvaliacaoDesempenho.EXCELENTE);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(desempenhoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(desempenhoRepository.save(entity)).thenReturn(entity);

        DesempenhoResponseDTO response = desempenhoService.editar(10L, dto);

        assertEquals(10L, response.getId());
        assertEquals("Nova", response.getAtividade());
        assertEquals(95, response.getPontuacao());
        assertEquals(70, response.getTempoSegundos());
        assertEquals(AvaliacaoDesempenho.EXCELENTE, response.getAvaliacaoDesempenho());
        verify(desempenhoRepository).save(entity);
    }

    @Test
    void deveDeletarDesempenhoComSucesso() {
        Dependente dep = criarDependente(1L, null);
        Desempenho entity = criarDesempenho(10L, dep, criarDesempenhoDTO("Ativ", 80, 60, AvaliacaoDesempenho.REGULAR));

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(desempenhoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        desempenhoService.deletar(10L);

        verify(desempenhoRepository).delete(entity);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Dependente criarDependente(Long id, Medico medico) {
        Dependente d = new Dependente();
        d.setId(id);
        d.setMedico(medico);
        return d;
    }

    private Medico criarMedico(Long id) {
        Medico m = new Medico();
        m.setId(id);
        return m;
    }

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

    private Desempenho criarDesempenho(Long id, Dependente dependente, DesempenhoDTO dto) {
        Desempenho entity = new Desempenho();
        entity.setId(id);
        entity.setDependente(dependente);
        entity.setAtividade(dto.getAtividade());
        entity.setPontuacao(dto.getPontuacao());
        entity.setTempoSegundos(dto.getTempoSegundos());
        entity.setDataRealizacao(LocalDateTime.of(2026, 12, 1, 12, 0));
        entity.setAvaliacaoDesempenho(dto.getAvaliacaoDesempenho());
        return entity;
    }
}