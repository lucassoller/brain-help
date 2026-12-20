package com.brain.help.controller;

import com.brain.help.dto.TelefoneResponseDTO;
import com.brain.help.dto.dependente.DependenteCardResponseDTO;
import com.brain.help.dto.dependente.DependenteEdicaoDTO;
import com.brain.help.dto.dependente.DependenteResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.service.DependenteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DependenteControllerTest {

    @Mock
    private DependenteService dependenteService;

    @InjectMocks
    private DependenteController controller;

    @Test
    void deveBuscarLogado() {
        DependenteResponseDTO dto = new DependenteResponseDTO();
        dto.setId(1L);
        dto.setNome("Helena");
        when(dependenteService.buscarPerfilLogado()).thenReturn(dto);

        ResponseEntity<DependenteResponseDTO> response = controller.buscarLogado();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Helena", response.getBody().getNome());
    }

    @Test
    void deveBuscarVinculadoPorId() {
        DependenteResponseDTO dto = new DependenteResponseDTO();
        dto.setId(5L);
        when(dependenteService.buscarVinculadoPorId(5L)).thenReturn(dto);

        ResponseEntity<DependenteResponseDTO> response = controller.buscarVinculadoPorId(5L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5L, response.getBody().getId());
    }

    @Test
    void deveBuscarDisponiveisPaginado() {
        Pageable pageable = PageRequest.of(0, 12);
        DependenteCardResponseDTO card = new DependenteCardResponseDTO();
        card.setId(2L);
        when(dependenteService.buscarDisponiveis(pageable))
                .thenReturn(new PageImpl<>(List.of(card), pageable, 1));

        ResponseEntity<Page<DependenteCardResponseDTO>> response = controller.buscarDisponiveis(pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getTotalElements());
    }

    @Test
    void deveBuscarDisponiveisPorTermo() {
        Pageable pageable = PageRequest.of(0, 12);
        when(dependenteService.buscarDisponiveisPorNomeOuEmail("helena", pageable))
                .thenReturn(Page.empty(pageable));

        ResponseEntity<Page<DependenteCardResponseDTO>> response =
                controller.buscarDisponiveisPorNomeOuEmail("helena", pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(dependenteService).buscarDisponiveisPorNomeOuEmail("helena", pageable);
    }

    @Test
    void deveBuscarVinculadosPaginado() {
        Pageable pageable = PageRequest.of(0, 12);
        when(dependenteService.buscarVinculados(pageable)).thenReturn(Page.empty(pageable));

        ResponseEntity<Page<DependenteCardResponseDTO>> response = controller.buscarVinculados(pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(dependenteService).buscarVinculados(pageable);
    }

    @Test
    void deveBuscarVinculadosPorTermo() {
        Pageable pageable = PageRequest.of(0, 12);
        when(dependenteService.buscarVinculadosPorNomeOuEmail("rosa", pageable))
                .thenReturn(Page.empty(pageable));

        ResponseEntity<Page<DependenteCardResponseDTO>> response =
                controller.buscarVinculadosPorNomeOuEmail("rosa", pageable);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(dependenteService).buscarVinculadosPorNomeOuEmail("rosa", pageable);
    }

    @Test
    void deveListarTelefonesEmergencia() {
        TelefoneResponseDTO tel = new TelefoneResponseDTO();
        tel.setNome("Ana");
        when(dependenteService.listarTelefonesEmergencia()).thenReturn(List.of(tel));

        ResponseEntity<List<TelefoneResponseDTO>> response = controller.listarTelefonesEmergencia();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void deveEditarPerfil() throws Exception {
        DependenteEdicaoDTO req = new DependenteEdicaoDTO();
        DependenteResponseDTO resp = new DependenteResponseDTO();
        resp.setId(1L);
        when(dependenteService.atualizarPerfilLogado(req)).thenReturn(resp);

        ResponseEntity<DependenteResponseDTO> response = controller.editar(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void deveEditarSenha() {
        MudancaSenhaDTO req = new MudancaSenhaDTO();
        DependenteResponseDTO resp = new DependenteResponseDTO();
        resp.setId(1L);
        when(dependenteService.atualizarSenhaLogado(req)).thenReturn(resp);

        ResponseEntity<DependenteResponseDTO> response = controller.editarSenha(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void deveDeletarLogado() {
        ResponseEntity<Void> response = controller.deletarLogado();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(dependenteService).deletarContaLogada();
    }
}