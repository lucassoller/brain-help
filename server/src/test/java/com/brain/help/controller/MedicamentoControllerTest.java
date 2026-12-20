package com.brain.help.controller;

import com.brain.help.dto.medicamento.MedicamentoDTO;
import com.brain.help.dto.medicamento.MedicamentoResponseDTO;
import com.brain.help.enums.Frequencia;
import com.brain.help.enums.Medida;
import com.brain.help.enums.StatusMedicamento;
import com.brain.help.service.MedicamentoService;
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
class MedicamentoControllerTest {

    @Mock
    private MedicamentoService medicamentoService;

    @InjectMocks
    private MedicamentoController controller;

    @Test
    void deveCadastrarMedicamentoComStatusCreated() throws Exception {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 8, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 27, 8, 0);
        MedicamentoDTO req = criarMedicamentoDTO(
                "Donepezila", "Memória", "Alergia", "Náusea",
                1, Medida.COMPRIMIDOS, inicio, fim, Frequencia.DIARIA, "base64foto"
        );
        MedicamentoResponseDTO resp = criarMedicamentoResponseDTO(
                10L, "Donepezila", "Memória", "Alergia", "Náusea",
                1, Medida.COMPRIMIDOS, inicio, fim, Frequencia.DIARIA, StatusMedicamento.EM_ANDAMENTO, "base64foto"
        );

        when(medicamentoService.cadastrar(req)).thenReturn(resp);

        ResponseEntity<MedicamentoResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Donepezila", response.getBody().getNomeMedicamento());
        assertEquals(Medida.COMPRIMIDOS, response.getBody().getMedida());
        assertEquals(Frequencia.DIARIA, response.getBody().getFrequencia());
        assertEquals(StatusMedicamento.EM_ANDAMENTO, response.getBody().getStatusMedicamento());
        assertEquals("base64foto", response.getBody().getFoto());
        verify(medicamentoService).cadastrar(req);
    }

    @Test
    void deveBuscarTodos() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 8, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 27, 8, 0);
        MedicamentoResponseDTO m1 = criarMedicamentoResponseDTO(
                10L, "Donepezila", null, null, null,
                1, Medida.COMPRIMIDOS, inicio, fim, Frequencia.DIARIA, StatusMedicamento.EM_ANDAMENTO, null
        );
        MedicamentoResponseDTO m2 = criarMedicamentoResponseDTO(
                11L, "Dipirona", null, null, null,
                500, Medida.MG, inicio, fim, Frequencia.A_CADA_6_HORAS, StatusMedicamento.ENCERRADO, null
        );

        when(medicamentoService.buscarTodosDoLogado()).thenReturn(List.of(m1, m2));

        ResponseEntity<List<MedicamentoResponseDTO>> response = controller.buscarTodos();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        assertEquals(11L, response.getBody().get(1).getId());
        verify(medicamentoService).buscarTodosDoLogado();
    }

    @Test
    void deveBuscarPorId() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 8, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 27, 8, 0);
        MedicamentoResponseDTO resp = criarMedicamentoResponseDTO(
                10L, "Donepezila", "Memória", null, null,
                1, Medida.COMPRIMIDOS, inicio, fim, Frequencia.DIARIA, StatusMedicamento.EM_ANDAMENTO, null
        );

        when(medicamentoService.buscarPorId(10L)).thenReturn(resp);

        ResponseEntity<MedicamentoResponseDTO> response = controller.buscarPorId(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Donepezila", response.getBody().getNomeMedicamento());
        verify(medicamentoService).buscarPorId(10L);
    }

    @Test
    void deveBuscarPorNomeComTermo() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 8, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 27, 8, 0);
        MedicamentoResponseDTO resp = criarMedicamentoResponseDTO(
                10L, "Donepezila", null, null, null,
                1, Medida.COMPRIMIDOS, inicio, fim, Frequencia.DIARIA, StatusMedicamento.EM_ANDAMENTO, null
        );

        when(medicamentoService.buscarPorNome("Donepezila")).thenReturn(List.of(resp));

        ResponseEntity<List<MedicamentoResponseDTO>> response = controller.buscarPorNome("Donepezila");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Donepezila", response.getBody().get(0).getNomeMedicamento());
        verify(medicamentoService).buscarPorNome("Donepezila");
    }

    @Test
    void deveBuscarPorNomeSemTermo() {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 8, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 27, 8, 0);
        MedicamentoResponseDTO resp = criarMedicamentoResponseDTO(
                10L, "Donepezila", null, null, null,
                1, Medida.COMPRIMIDOS, inicio, fim, Frequencia.DIARIA, StatusMedicamento.EM_ANDAMENTO, null
        );

        when(medicamentoService.buscarPorNome(null)).thenReturn(List.of(resp));

        ResponseEntity<List<MedicamentoResponseDTO>> response = controller.buscarPorNome(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(medicamentoService).buscarPorNome(null);
    }

    @Test
    void deveEditarMedicamento() throws Exception {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 20, 8, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 30, 8, 0);
        MedicamentoDTO req = criarMedicamentoDTO(
                "Novo", "Nova função", "Sem", "Sem",
                2, Medida.CAPSULAS, inicio, fim, Frequencia.A_CADA_8_HORAS, "foto_nova"
        );
        MedicamentoResponseDTO resp = criarMedicamentoResponseDTO(
                10L, "Novo", "Nova função", "Sem", "Sem",
                2, Medida.CAPSULAS, inicio, fim, Frequencia.A_CADA_8_HORAS, StatusMedicamento.EM_ANDAMENTO, "foto_nova"
        );

        when(medicamentoService.editar(10L, req)).thenReturn(resp);

        ResponseEntity<MedicamentoResponseDTO> response = controller.editar(10L, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Novo", response.getBody().getNomeMedicamento());
        assertEquals(Medida.CAPSULAS, response.getBody().getMedida());
        assertEquals(Frequencia.A_CADA_8_HORAS, response.getBody().getFrequencia());
        assertEquals("foto_nova", response.getBody().getFoto());
        verify(medicamentoService).editar(10L, req);
    }

    @Test
    void deveDeletarMedicamentoComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletar(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(medicamentoService).deletar(10L);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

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

    private MedicamentoResponseDTO criarMedicamentoResponseDTO(Long id,
                                                               String nome,
                                                               String funcao,
                                                               String contraIndicacoes,
                                                               String efeitosColaterais,
                                                               Integer quantidade,
                                                               Medida medida,
                                                               LocalDateTime inicio,
                                                               LocalDateTime fim,
                                                               Frequencia frequencia,
                                                               StatusMedicamento status,
                                                               String foto) {
        MedicamentoResponseDTO dto = new MedicamentoResponseDTO();
        dto.setId(id);
        dto.setNomeMedicamento(nome);
        dto.setFuncao(funcao);
        dto.setContraIndicacoes(contraIndicacoes);
        dto.setEfeitosColaterais(efeitosColaterais);
        dto.setQuantidade(quantidade);
        dto.setMedida(medida);
        dto.setDataHoraInicial(inicio);
        dto.setDataHoraFinal(fim);
        dto.setFrequencia(frequencia);
        dto.setStatusMedicamento(status);
        dto.setFoto(foto);
        return dto;
    }
}