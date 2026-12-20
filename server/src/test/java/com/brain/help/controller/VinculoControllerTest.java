package com.brain.help.controller;

import com.brain.help.dto.vinculo.VinculoDTO;
import com.brain.help.dto.vinculo.VinculoResponseDTO;
import com.brain.help.enums.Sexo;
import com.brain.help.service.VinculoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VinculoControllerTest {

    @Mock
    private VinculoService vinculoService;

    @InjectMocks
    private VinculoController controller;

    @Test
    void deveCadastrarVinculoComStatusCreated() throws Exception {
        LocalDate nascimento = LocalDate.of(1975, 4, 12);
        VinculoDTO req = criarVinculoDTO(
                "Ana", "Silva", "51999991111", nascimento, true, "Filha", Sexo.FEMININO, "Sempre presente", "base64foto"
        );
        VinculoResponseDTO resp = criarVinculoResponseDTO(
                10L, "Ana", "Silva", "51999991111", nascimento, true, "Filha", Sexo.FEMININO, "Sempre presente", "base64foto"
        );

        when(vinculoService.cadastrar(req)).thenReturn(resp);

        ResponseEntity<VinculoResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Ana", response.getBody().getNome());
        assertEquals(Sexo.FEMININO, response.getBody().getSexo());
        assertTrue(response.getBody().isContatoEmergencia());
        assertEquals("base64foto", response.getBody().getFoto());
        verify(vinculoService).cadastrar(req);
    }

    @Test
    void deveBuscarMeusVinculos() {
        VinculoResponseDTO v1 = criarVinculoResponseDTO(10L, "Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null);
        VinculoResponseDTO v2 = criarVinculoResponseDTO(11L, "Bruno", "Lima", "51999992222", null, false, "Primo", Sexo.MASCULINO, null, null);

        when(vinculoService.buscarVinculosDoLogado()).thenReturn(List.of(v1, v2));

        ResponseEntity<List<VinculoResponseDTO>> response = controller.buscarMeusVinculos();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        assertEquals(11L, response.getBody().get(1).getId());
        verify(vinculoService).buscarVinculosDoLogado();
    }

    @Test
    void deveBuscarPorId() {
        VinculoResponseDTO resp = criarVinculoResponseDTO(10L, "Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null);

        when(vinculoService.buscarPorId(10L)).thenReturn(resp);

        ResponseEntity<VinculoResponseDTO> response = controller.buscarPorId(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Ana", response.getBody().getNome());
        verify(vinculoService).buscarPorId(10L);
    }

    @Test
    void deveBuscarPorNomeOuVinculoComTermo() {
        VinculoResponseDTO resp = criarVinculoResponseDTO(10L, "Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null);

        when(vinculoService.buscarPorNomeOuVinculo("Filha")).thenReturn(List.of(resp));

        ResponseEntity<List<VinculoResponseDTO>> response = controller.buscarPorNomeOuVinculo("Filha");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Filha", response.getBody().get(0).getVinculo());
        verify(vinculoService).buscarPorNomeOuVinculo("Filha");
    }

    @Test
    void deveBuscarPorNomeOuVinculoSemTermo() {
        VinculoResponseDTO resp = criarVinculoResponseDTO(10L, "Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null);

        when(vinculoService.buscarPorNomeOuVinculo(null)).thenReturn(List.of(resp));

        ResponseEntity<List<VinculoResponseDTO>> response = controller.buscarPorNomeOuVinculo(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(vinculoService).buscarPorNomeOuVinculo(null);
    }

    @Test
    void deveEditarVinculo() throws Exception {
        VinculoDTO req = criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, "Atualizada", "foto_nova");
        VinculoResponseDTO resp = criarVinculoResponseDTO(10L, "Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, "Atualizada", "foto_nova");

        when(vinculoService.editar(10L, req)).thenReturn(resp);

        ResponseEntity<VinculoResponseDTO> response = controller.editar(10L, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Atualizada", response.getBody().getLembrancas());
        assertEquals("foto_nova", response.getBody().getFoto());
        verify(vinculoService).editar(10L, req);
    }

    @Test
    void deveDeletarVinculoComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletar(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(vinculoService).deletar(10L);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private VinculoDTO criarVinculoDTO(String nome,
                                       String sobrenome,
                                       String telefone,
                                       LocalDate dataNascimento,
                                       boolean contatoEmergencia,
                                       String vinculo,
                                       Sexo sexo,
                                       String lembrancas,
                                       String foto) {
        VinculoDTO dto = new VinculoDTO();
        dto.setNome(nome);
        dto.setSobrenome(sobrenome);
        dto.setTelefone(telefone);
        dto.setDataNascimento(dataNascimento);
        dto.setContatoEmergencia(contatoEmergencia);
        dto.setVinculo(vinculo);
        dto.setSexo(sexo);
        dto.setLembrancas(lembrancas);
        dto.setFoto(foto);
        return dto;
    }

    private VinculoResponseDTO criarVinculoResponseDTO(Long id,
                                                       String nome,
                                                       String sobrenome,
                                                       String telefone,
                                                       LocalDate dataNascimento,
                                                       boolean contatoEmergencia,
                                                       String vinculo,
                                                       Sexo sexo,
                                                       String lembrancas,
                                                       String foto) {
        VinculoResponseDTO dto = new VinculoResponseDTO();
        dto.setId(id);
        dto.setNome(nome);
        dto.setSobrenome(sobrenome);
        dto.setTelefone(telefone);
        dto.setDataNascimento(dataNascimento);
        dto.setContatoEmergencia(contatoEmergencia);
        dto.setVinculo(vinculo);
        dto.setSexo(sexo);
        dto.setLembrancas(lembrancas);
        dto.setFoto(foto);
        return dto;
    }
}