package com.brain.help.controller;

import com.brain.help.dto.fotografia.FotografiaDTO;
import com.brain.help.dto.fotografia.FotografiaResponseDTO;
import com.brain.help.service.FotografiaService;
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
class FotografiaControllerTest {

    @Mock
    private FotografiaService fotografiaService;

    @InjectMocks
    private FotografiaController controller;

    @Test
    void deveCadastrarFotografiaComStatusCreated() throws Exception {
        LocalDate data = LocalDate.of(2025, 5, 10);
        FotografiaDTO req = criarFotografiaDTO("Parque Redenção", data, "Passeio de domingo", "base64foto");
        FotografiaResponseDTO resp = criarFotografiaResponseDTO(10L, "Parque Redenção", data, "Passeio de domingo", "base64foto");

        when(fotografiaService.cadastrar(req)).thenReturn(resp);

        ResponseEntity<FotografiaResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Parque Redenção", response.getBody().getLugar());
        assertEquals(data, response.getBody().getData());
        assertEquals("Passeio de domingo", response.getBody().getLembrancas());
        assertEquals("base64foto", response.getBody().getFoto());
        verify(fotografiaService).cadastrar(req);
    }

    @Test
    void deveBuscarTodas() {
        LocalDate data = LocalDate.of(2025, 5, 10);
        FotografiaResponseDTO f1 = criarFotografiaResponseDTO(10L, "Parque", data, "Lembrança 1", "foto1");
        FotografiaResponseDTO f2 = criarFotografiaResponseDTO(11L, "Praia", data.minusDays(1), "Lembrança 2", "foto2");

        when(fotografiaService.buscarTodosDoLogado()).thenReturn(List.of(f1, f2));

        ResponseEntity<List<FotografiaResponseDTO>> response = controller.buscarTodas();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        assertEquals(11L, response.getBody().get(1).getId());
        verify(fotografiaService).buscarTodosDoLogado();
    }

    @Test
    void deveBuscarPorId() {
        LocalDate data = LocalDate.of(2025, 5, 10);
        FotografiaResponseDTO resp = criarFotografiaResponseDTO(10L, "Parque", data, "Lembrança", "foto");

        when(fotografiaService.buscarPorId(10L)).thenReturn(resp);

        ResponseEntity<FotografiaResponseDTO> response = controller.buscarPorId(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Parque", response.getBody().getLugar());
        verify(fotografiaService).buscarPorId(10L);
    }

    @Test
    void deveBuscarPorLugarComTermo() {
        LocalDate data = LocalDate.of(2025, 5, 10);
        FotografiaResponseDTO resp = criarFotografiaResponseDTO(10L, "Gramado", data, "Inverno", "foto");

        when(fotografiaService.buscarPorLugar("Gramado")).thenReturn(List.of(resp));

        ResponseEntity<List<FotografiaResponseDTO>> response = controller.buscarPorLugar("Gramado");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Gramado", response.getBody().get(0).getLugar());
        verify(fotografiaService).buscarPorLugar("Gramado");
    }

    @Test
    void deveBuscarPorLugarSemTermo() {
        LocalDate data = LocalDate.of(2025, 5, 10);
        FotografiaResponseDTO resp = criarFotografiaResponseDTO(10L, "Gramado", data, "Inverno", "foto");

        when(fotografiaService.buscarPorLugar(null)).thenReturn(List.of(resp));

        ResponseEntity<List<FotografiaResponseDTO>> response = controller.buscarPorLugar(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(fotografiaService).buscarPorLugar(null);
    }

    @Test
    void deveEditarFotografia() throws Exception {
        LocalDate data = LocalDate.of(2025, 6, 15);
        FotografiaDTO req = criarFotografiaDTO("Novo", data, "Nova", "foto_nova");
        FotografiaResponseDTO resp = criarFotografiaResponseDTO(10L, "Novo", data, "Nova", "foto_nova");

        when(fotografiaService.editar(10L, req)).thenReturn(resp);

        ResponseEntity<FotografiaResponseDTO> response = controller.editar(10L, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Novo", response.getBody().getLugar());
        assertEquals("foto_nova", response.getBody().getFoto());
        verify(fotografiaService).editar(10L, req);
    }

    @Test
    void deveDeletarFotografiaComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletar(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(fotografiaService).deletar(10L);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private FotografiaDTO criarFotografiaDTO(String lugar,
                                           LocalDate data,
                                           String lembrancas,
                                           String foto) {
        FotografiaDTO dto = new FotografiaDTO();
        dto.setLugar(lugar);
        dto.setData(data);
        dto.setLembrancas(lembrancas);
        dto.setFoto(foto);
        return dto;
    }

    private FotografiaResponseDTO criarFotografiaResponseDTO(Long id,
                                                             String lugar,
                                                             LocalDate data,
                                                             String lembrancas,
                                                             String foto) {
        FotografiaResponseDTO dto = new FotografiaResponseDTO();
        dto.setId(id);
        dto.setLugar(lugar);
        dto.setData(data);
        dto.setLembrancas(lembrancas);
        dto.setFoto(foto);
        return dto;
    }
}