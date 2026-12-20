package com.brain.help.service;

import com.brain.help.dto.medicamento.MedicamentoDTO;
import com.brain.help.dto.medicamento.MedicamentoResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Medicamento;
import com.brain.help.enums.Frequencia;
import com.brain.help.enums.Medida;
import com.brain.help.enums.StatusMedicamento;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.MedicamentoRepository;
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
class MedicamentoServiceTest {

    @Mock
    private MedicamentoRepository medicamentoRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @InjectMocks
    private MedicamentoService medicamentoService;

    // -------------------------------------------------------------------------
    // CADASTRAR
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarMedicamentoEmAndamentoComSucesso() throws Exception {
        Dependente dep = criarDependente(1L);
        LocalDateTime inicio = LocalDateTime.now().plusHours(1);
        LocalDateTime fim = LocalDateTime.now().plusDays(7);

        MedicamentoDTO dto = criarMedicamentoDTO(
                "Donepezila",
                "Memória",
                "Alergia",
                "Náusea",
                1,
                Medida.COMPRIMIDOS,
                inicio,
                fim,
                Frequencia.DIARIA,
                "base64foto"
        );

        Medicamento salvo = criarMedicamento(10L, dep, dto, StatusMedicamento.EM_ANDAMENTO);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(medicamentoRepository.save(any(Medicamento.class))).thenReturn(salvo);

        MedicamentoResponseDTO response = medicamentoService.cadastrar(dto);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Donepezila", response.getNomeMedicamento());
        assertEquals(Medida.COMPRIMIDOS, response.getMedida());
        assertEquals(Frequencia.DIARIA, response.getFrequencia());
        assertEquals(StatusMedicamento.EM_ANDAMENTO, response.getStatusMedicamento());
        assertEquals("base64foto", response.getFoto());

        ArgumentCaptor<Medicamento> captor = ArgumentCaptor.forClass(Medicamento.class);
        verify(medicamentoRepository).save(captor.capture());
        assertEquals(dep, captor.getValue().getDependente());
        assertEquals(StatusMedicamento.EM_ANDAMENTO, captor.getValue().getStatusMedicamento());
    }

    @Test
    void deveCadastrarMedicamentoComDataFinalNulaUsandoDataInicial() throws Exception {
        Dependente dep = criarDependente(1L);
        LocalDateTime inicio = LocalDateTime.now().minusDays(2);

        MedicamentoDTO dto = criarMedicamentoDTO(
                "Dipirona",
                "Dor",
                null,
                null,
                500,
                Medida.MG,
                inicio,
                null,
                Frequencia.A_CADA_6_HORAS,
                "   "
        );

        Medicamento salvo = criarMedicamento(11L, dep, dto, StatusMedicamento.ENCERRADO);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(medicamentoRepository.save(any(Medicamento.class))).thenReturn(salvo);

        MedicamentoResponseDTO response = medicamentoService.cadastrar(dto);

        assertEquals(inicio, dto.getDataHoraFinal());
        assertEquals(Medida.MG, response.getMedida());
        assertEquals(Frequencia.A_CADA_6_HORAS, response.getFrequencia());
        assertEquals(StatusMedicamento.ENCERRADO, response.getStatusMedicamento());

        ArgumentCaptor<Medicamento> captor = ArgumentCaptor.forClass(Medicamento.class);
        verify(medicamentoRepository).save(captor.capture());
        assertNull(captor.getValue().getFoto());
        assertEquals(StatusMedicamento.ENCERRADO, captor.getValue().getStatusMedicamento());
    }

    @Test
    void deveLancarExcecaoAoCadastrarSemDataHoraInicial() {
        MedicamentoDTO dto = criarMedicamentoDTO(
                "Donepezila", "Memória", null, null, 1, Medida.COMPRIMIDOS,
                null, LocalDateTime.now().plusDays(1), Frequencia.DIARIA, null
        );

        BusinessException ex = assertThrows(BusinessException.class, () -> medicamentoService.cadastrar(dto));
        assertEquals("A data e hora inicial são obrigatórias", ex.getMessage());
        verifyNoInteractions(medicamentoRepository, usuarioLogadoService);
    }

    @Test
    void deveLancarExcecaoAoCadastrarComDataFinalAnteriorAInicial() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(5);
        LocalDateTime fim = LocalDateTime.now().plusDays(1);

        MedicamentoDTO dto = criarMedicamentoDTO(
                "Donepezila", "Memória", null, null, 1, Medida.COMPRIMIDOS,
                inicio, fim, Frequencia.DIARIA, null
        );

        BusinessException ex = assertThrows(BusinessException.class, () -> medicamentoService.cadastrar(dto));
        assertEquals("A data final não pode ser anterior à data inicial", ex.getMessage());
        verifyNoInteractions(medicamentoRepository, usuarioLogadoService);
    }

    // -------------------------------------------------------------------------
    // BUSCAS E SINCRONIZAÇÃO DE STATUS
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarTodosDoLogadoESincronizarStatusAlterado() {
        Dependente dep = criarDependente(1L);
        Medicamento vencidoAindaEmAndamento = criarMedicamento(
                10L,
                dep,
                criarMedicamentoDTO("Ativ", null, null, null, 1, Medida.MG,
                        LocalDateTime.now().minusDays(10), LocalDateTime.now().minusDays(1), Frequencia.DIARIA, null),
                StatusMedicamento.EM_ANDAMENTO
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.findByDependenteIdOrderByNomeMedicamentoAsc(1L))
                .thenReturn(List.of(vencidoAindaEmAndamento));
        when(medicamentoRepository.save(vencidoAindaEmAndamento)).thenReturn(vencidoAindaEmAndamento);

        List<MedicamentoResponseDTO> resultado = medicamentoService.buscarTodosDoLogado();

        assertEquals(1, resultado.size());
        assertEquals(StatusMedicamento.ENCERRADO, resultado.get(0).getStatusMedicamento());
        assertEquals(StatusMedicamento.ENCERRADO, vencidoAindaEmAndamento.getStatusMedicamento());
        verify(medicamentoRepository).save(vencidoAindaEmAndamento);
    }

    @Test
    void deveBuscarPorIdSemSalvarQuandoStatusJaEstiverSincronizado() {
        Dependente dep = criarDependente(1L);
        Medicamento entity = criarMedicamento(
                10L,
                dep,
                criarMedicamentoDTO("Donepezila", null, null, null, 1, Medida.MG,
                        LocalDateTime.now().minusHours(1), LocalDateTime.now().plusDays(5), Frequencia.DIARIA, null),
                StatusMedicamento.EM_ANDAMENTO
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        MedicamentoResponseDTO response = medicamentoService.buscarPorId(10L);

        assertEquals(10L, response.getId());
        assertEquals(StatusMedicamento.EM_ANDAMENTO, response.getStatusMedicamento());
        verify(medicamentoRepository, never()).save(any());
    }

    @Test
    void deveLancarNotFoundAoBuscarPorIdInexistenteOuDeOutroDependente() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.findByIdAndDependenteId(99L, 1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> medicamentoService.buscarPorId(99L));
        assertEquals("Medicamento não encontrado", ex.getMessage());
    }

    @Test
    void deveBuscarPorNomeComTermoLimpo() {
        Dependente dep = criarDependente(1L);
        Medicamento entity = criarMedicamento(
                10L,
                dep,
                criarMedicamentoDTO("Donepezila", null, null, null, 1, Medida.MG,
                        LocalDateTime.now().minusHours(1), LocalDateTime.now().plusDays(5), Frequencia.DIARIA, null),
                StatusMedicamento.EM_ANDAMENTO
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.buscarPorDependenteENome(1L, "Donepezila")).thenReturn(List.of(entity));

        List<MedicamentoResponseDTO> resultado = medicamentoService.buscarPorNome("  Donepezila  ");

        assertEquals(1, resultado.size());
        assertEquals("Donepezila", resultado.get(0).getNomeMedicamento());
        verify(medicamentoRepository).buscarPorDependenteENome(1L, "Donepezila");
    }

    @Test
    void deveRetornarTodosQuandoTermoDeBuscaPorNomeForNuloOuEmBranco() {
        Dependente dep = criarDependente(1L);
        Medicamento entity = criarMedicamento(
                10L,
                dep,
                criarMedicamentoDTO("Donepezila", null, null, null, 1, Medida.MG,
                        LocalDateTime.now().minusHours(1), LocalDateTime.now().plusDays(5), Frequencia.DIARIA, null),
                StatusMedicamento.EM_ANDAMENTO
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.findByDependenteIdOrderByNomeMedicamentoAsc(1L)).thenReturn(List.of(entity));

        List<MedicamentoResponseDTO> porNulo = medicamentoService.buscarPorNome(null);
        List<MedicamentoResponseDTO> porBranco = medicamentoService.buscarPorNome("   ");

        assertEquals(1, porNulo.size());
        assertEquals(1, porBranco.size());
        verify(medicamentoRepository, never()).buscarPorDependenteENome(any(), any());
    }

    // -------------------------------------------------------------------------
    // EDITAR / DELETAR / AGENDAMENTO
    // -------------------------------------------------------------------------

    @Test
    void deveEditarMedicamentoPreservandoFotoQuandoNovaFotoForEmBranco() throws Exception {
        Dependente dep = criarDependente(1L);
        Medicamento entity = criarMedicamento(
                10L,
                dep,
                criarMedicamentoDTO("Antigo", "Velha", "Contra", "Efeito", 1, Medida.MG,
                        LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1), Frequencia.A_CADA_12_HORAS, "foto_antiga"),
                StatusMedicamento.ENCERRADO
        );

        LocalDateTime novoInicio = LocalDateTime.now();
        LocalDateTime novoFim = LocalDateTime.now().plusDays(10);
        MedicamentoDTO dto = criarMedicamentoDTO(
                "Novo", "Nova função", "Sem", "Sem", 2, Medida.COMPRIMIDOS,
                novoInicio, novoFim, Frequencia.A_CADA_8_HORAS, "   "
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(medicamentoRepository.save(entity)).thenReturn(entity);

        MedicamentoResponseDTO response = medicamentoService.editar(10L, dto);

        assertEquals("Novo", response.getNomeMedicamento());
        assertEquals("Nova função", response.getFuncao());
        assertEquals(2, response.getQuantidade());
        assertEquals(Medida.COMPRIMIDOS, response.getMedida());
        assertEquals(Frequencia.A_CADA_8_HORAS, response.getFrequencia());
        assertEquals("foto_antiga", response.getFoto());
        assertEquals(StatusMedicamento.EM_ANDAMENTO, response.getStatusMedicamento());
        verify(medicamentoRepository).save(entity);
    }

    @Test
    void deveEditarMedicamentoAtualizandoFotoQuandoNovaFotoForInformada() throws Exception {
        Dependente dep = criarDependente(1L);
        Medicamento entity = criarMedicamento(
                10L,
                dep,
                criarMedicamentoDTO("Antigo", "Velha", "Contra", "Efeito", 1, Medida.MG,
                        LocalDateTime.now().minusDays(2), LocalDateTime.now().minusDays(1), Frequencia.A_CADA_12_HORAS, "foto_antiga"),
                StatusMedicamento.ENCERRADO
        );

        LocalDateTime novoInicio = LocalDateTime.now();
        LocalDateTime novoFim = LocalDateTime.now().plusDays(10);
        MedicamentoDTO dto = criarMedicamentoDTO(
                "Novo", "Nova função", "Sem", "Sem", 2, Medida.COMPRIMIDOS,
                novoInicio, novoFim, Frequencia.A_CADA_8_HORAS, "foto_nova"
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(medicamentoRepository.save(entity)).thenAnswer(invocation -> invocation.getArgument(0));

        MedicamentoResponseDTO response = medicamentoService.editar(10L, dto);

        assertEquals("Novo", response.getNomeMedicamento());
        assertEquals("foto_nova", entity.getFoto());
        assertEquals("foto_nova", response.getFoto());
        verify(medicamentoRepository).save(entity);
    }

    @Test
    void deveDeletarMedicamentoComSucesso() {
        Dependente dep = criarDependente(1L);
        Medicamento entity = criarMedicamento(
                10L,
                dep,
                criarMedicamentoDTO("Donepezila", null, null, null, 1, Medida.MG,
                        LocalDateTime.now(), LocalDateTime.now().plusDays(1), Frequencia.DIARIA, null),
                StatusMedicamento.EM_ANDAMENTO
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(medicamentoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        medicamentoService.deletar(10L);

        verify(medicamentoRepository).delete(entity);
    }

    @Test
    void deveEncerrarMedicamentosVencidosEmSegundoPlano() {
        medicamentoService.encerrarMedicamentosVencidosEmSegundoPlano();

        verify(medicamentoRepository).encerrarMedicamentosVencidos(
                eq(StatusMedicamento.EM_ANDAMENTO),
                eq(StatusMedicamento.ENCERRADO),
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

    private MedicamentoDTO criarMedicamentoDTO(String nome,
                                               String funcao,
                                               String contraIndicacoes,
                                               String efeitosColaterais,
                                               Integer quantidade,
                                               Medida medida,
                                               LocalDateTime inicio,
                                               LocalDateTime fim,
                                               Frequencia frequencia,
                                               String foto) {
        MedicamentoDTO dto = new MedicamentoDTO();
        dto.setNomeMedicamento(nome);
        dto.setFuncao(funcao);
        dto.setContraIndicacoes(contraIndicacoes);
        dto.setEfeitosColaterais(efeitosColaterais);
        dto.setQuantidade(quantidade);
        dto.setMedida(medida);
        dto.setDataHoraInicial(inicio);
        dto.setDataHoraFinal(fim);
        dto.setFrequencia(frequencia);
        dto.setFoto(foto);
        return dto;
    }

    private Medicamento criarMedicamento(Long id,
                                         Dependente dependente,
                                         MedicamentoDTO dto,
                                         StatusMedicamento status) {
        Medicamento entity = new Medicamento();
        entity.setId(id);
        entity.setDependente(dependente);
        entity.setNomeMedicamento(dto.getNomeMedicamento());
        entity.setFuncao(dto.getFuncao());
        entity.setContraIndicacoes(dto.getContraIndicacoes());
        entity.setEfeitosColaterais(dto.getEfeitosColaterais());
        entity.setQuantidade(dto.getQuantidade());
        entity.setMedida(dto.getMedida());
        entity.setDataHoraInicial(dto.getDataHoraInicial());
        entity.setDataHoraFinal(dto.getDataHoraFinal());
        entity.setFrequencia(dto.getFrequencia());
        entity.setStatusMedicamento(status);
        entity.setFoto(dto.getFoto() != null && !dto.getFoto().isBlank() ? dto.getFoto() : null);
        return entity;
    }
}