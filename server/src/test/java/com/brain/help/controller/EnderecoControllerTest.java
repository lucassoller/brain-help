package com.brain.help.controller;

import com.brain.help.dto.endereco.EnderecoDTO;
import com.brain.help.dto.endereco.EnderecoResponseDTO;
import com.brain.help.service.EnderecoService;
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
class EnderecoControllerTest {

    @Mock
    private EnderecoService enderecoService;

    @InjectMocks
    private EnderecoController controller;

    @Test
    void deveCadastrarEnderecoComStatusCreated() throws Exception {
        EnderecoDTO req = criarEnderecoDTO("Casa", "Rua A", 100, "Centro", "Sapucaia do Sul", "RS", "93200-000");
        EnderecoResponseDTO resp = criarEnderecoResponseDTO(10L, "Casa", false);

        when(enderecoService.cadastrar(req)).thenReturn(resp);

        ResponseEntity<EnderecoResponseDTO> response = controller.cadastrar(req);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Casa", response.getBody().getTitulo());
        assertFalse(response.getBody().isPrincipal());
        verify(enderecoService).cadastrar(req);
    }

    @Test
    void deveBuscarTodos() {
        EnderecoResponseDTO e1 = criarEnderecoResponseDTO(10L, "Meu endereço", true);
        EnderecoResponseDTO e2 = criarEnderecoResponseDTO(11L, "Trabalho", false);

        when(enderecoService.buscarTodosDoLogado()).thenReturn(List.of(e1, e2));

        ResponseEntity<List<EnderecoResponseDTO>> response = controller.buscarTodos();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(10L, response.getBody().get(0).getId());
        assertEquals(11L, response.getBody().get(1).getId());
        verify(enderecoService).buscarTodosDoLogado();
    }

    @Test
    void deveBuscarPorId() {
        EnderecoResponseDTO resp = criarEnderecoResponseDTO(10L, "Casa", false);

        when(enderecoService.buscarDoLogadoPorId(10L)).thenReturn(resp);

        ResponseEntity<EnderecoResponseDTO> response = controller.buscarPorId(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Casa", response.getBody().getTitulo());
        verify(enderecoService).buscarDoLogadoPorId(10L);
    }

    @Test
    void deveBuscarPorTituloComTermo() {
        EnderecoResponseDTO resp = criarEnderecoResponseDTO(10L, "Consultório", false);

        when(enderecoService.buscarPorTitulo("Consultório")).thenReturn(List.of(resp));

        ResponseEntity<List<EnderecoResponseDTO>> response = controller.buscarPorTitulo("Consultório");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Consultório", response.getBody().get(0).getTitulo());
        verify(enderecoService).buscarPorTitulo("Consultório");
    }

    @Test
    void deveBuscarPorTituloSemTermo() {
        EnderecoResponseDTO resp = criarEnderecoResponseDTO(10L, "Meu endereço", true);

        when(enderecoService.buscarPorTitulo(null)).thenReturn(List.of(resp));

        ResponseEntity<List<EnderecoResponseDTO>> response = controller.buscarPorTitulo(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(enderecoService).buscarPorTitulo(null);
    }

    @Test
    void deveEditarEndereco() throws Exception {
        EnderecoDTO req = criarEnderecoDTO("Novo", "Rua B", 20, "Centro", "Sapucaia do Sul", "RS", "93200-000");
        EnderecoResponseDTO resp = criarEnderecoResponseDTO(10L, "Novo", true);

        when(enderecoService.editarDoLogado(10L, req)).thenReturn(resp);

        ResponseEntity<EnderecoResponseDTO> response = controller.editar(10L, req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        assertEquals("Novo", response.getBody().getTitulo());
        assertTrue(response.getBody().isPrincipal());
        verify(enderecoService).editarDoLogado(10L, req);
    }

    @Test
    void deveDeletarEnderecoComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletar(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(enderecoService).deletarDoLogado(10L);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private EnderecoDTO criarEnderecoDTO(String titulo,
                                         String logradouro,
                                         Integer numero,
                                         String bairro,
                                         String cidade,
                                         String estado,
                                         String cep) {
        EnderecoDTO dto = new EnderecoDTO();
        dto.setTitulo(titulo);
        dto.setLogradouro(logradouro);
        dto.setNumero(numero);
        dto.setBairro(bairro);
        dto.setCidade(cidade);
        dto.setEstado(estado);
        dto.setCep(cep);
        return dto;
    }

    private EnderecoResponseDTO criarEnderecoResponseDTO(Long id, String titulo, boolean principal) {
        EnderecoResponseDTO dto = new EnderecoResponseDTO();
        dto.setId(id);
        dto.setTitulo(titulo);
        dto.setPrincipal(principal);
        return dto;
    }
}