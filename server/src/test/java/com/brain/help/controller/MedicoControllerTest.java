package com.brain.help.controller;

import com.brain.help.dto.endereco.EnderecoConsultorioDTO;
import com.brain.help.dto.medico.MedicoEdicaoDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.service.DependenteService;
import com.brain.help.service.MedicoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicoControllerTest {

    @Mock
    private MedicoService medicoService;

    @Mock
    private DependenteService dependenteService;

    @InjectMocks
    private MedicoController controller;

    // -------------------------------------------------------------------------
    // PERFIL DO MÉDICO LOGADO
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarLogado() {
        MedicoResponseDTO resp = criarMedicoResponseDTO(1L, "João", "Souza", "joao@exemplo.com", "Neurologia", "foto");
        when(medicoService.buscarPerfilLogado()).thenReturn(resp);

        ResponseEntity<MedicoResponseDTO> response = controller.buscarLogado();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("João", response.getBody().getNome());
        assertEquals("Neurologia", response.getBody().getEspecializacao());
        verify(medicoService).buscarPerfilLogado();
    }

    @Test
    void deveEditarLogado() throws Exception {
        MedicoEdicaoDTO req = criarMedicoEdicaoDTO("João", "Silva", "51988887777", "Geriatria", "foto_nova");
        MedicoResponseDTO resp = criarMedicoResponseDTO(1L, "João", "Silva", "joao@exemplo.com", "Geriatria", "foto_nova");

        when(medicoService.atualizarPerfilLogado(req)).thenReturn(resp);

        ResponseEntity<MedicoResponseDTO> response = controller.editar(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Silva", response.getBody().getSobrenome());
        assertEquals("Geriatria", response.getBody().getEspecializacao());
        assertEquals("foto_nova", response.getBody().getFoto());
        verify(medicoService).atualizarPerfilLogado(req);
    }

    @Test
    void deveEditarSenha() {
        MudancaSenhaDTO req = new MudancaSenhaDTO();
        req.setSenhaAtual("senhaAtual");
        req.setNovaSenha("novaSenha");
        req.setConfirmarSenha("novaSenha");

        MedicoResponseDTO resp = criarMedicoResponseDTO(1L, "João", "Silva", "joao@exemplo.com", "Geriatria", null);
        when(medicoService.atualizarSenhaLogado(req)).thenReturn(resp);

        ResponseEntity<MedicoResponseDTO> response = controller.editarSenha(req);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(medicoService).atualizarSenhaLogado(req);
    }

    @Test
    void deveDeletarLogadoComStatusNoContent() {
        ResponseEntity<Void> response = controller.deletarLogado();

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(medicoService).deletarContaLogada();
        verifyNoInteractions(dependenteService);
    }

    // -------------------------------------------------------------------------
    // VÍNCULO COM DEPENDENTE
    // -------------------------------------------------------------------------

    @Test
    void deveVincularDependenteComStatusNoContent() {
        ResponseEntity<Void> response = controller.vincularDependente(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(dependenteService).vincularAoMedicoLogado(10L);
        verifyNoInteractions(medicoService);
    }

    @Test
    void deveDesvincularDependenteComStatusNoContent() {
        ResponseEntity<Void> response = controller.desvincularDependente(10L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(dependenteService).desvincularAoMedicoLogado(10L);
        verifyNoInteractions(medicoService);
    }

    // -------------------------------------------------------------------------
    // CONSULTA DO DEPENDENTE
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarMeuMedico() {
        MedicoResponseDTO resp = criarMedicoResponseDTO(2L, "Ana", "Lima", "ana@exemplo.com", "Psiquiatria", null);
        when(dependenteService.buscarMeuMedico()).thenReturn(resp);

        ResponseEntity<MedicoResponseDTO> response = controller.buscarMeuMedico();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().getId());
        assertEquals("Ana", response.getBody().getNome());
        assertEquals("Psiquiatria", response.getBody().getEspecializacao());
        verify(dependenteService).buscarMeuMedico();
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private MedicoEdicaoDTO criarMedicoEdicaoDTO(String nome,
                                                 String sobrenome,
                                                 String telefone,
                                                 String especializacao,
                                                 String foto) {
        EnderecoConsultorioDTO consultorio = new EnderecoConsultorioDTO();
        consultorio.setLogradouro("Av. Borges de Medeiros");
        consultorio.setNumero(500);
        consultorio.setBairro("Centro");
        consultorio.setCidade("Porto Alegre");
        consultorio.setEstado("RS");
        consultorio.setCep("90020-022");

        MedicoEdicaoDTO dto = new MedicoEdicaoDTO();
        dto.setNome(nome);
        dto.setSobrenome(sobrenome);
        dto.setTelefone(telefone);
        dto.setEspecializacao(especializacao);
        dto.setEnderecoConsultorio(consultorio);
        dto.setFoto(foto);
        return dto;
    }

    private MedicoResponseDTO criarMedicoResponseDTO(Long id,
                                                     String nome,
                                                     String sobrenome,
                                                     String email,
                                                     String especializacao,
                                                     String foto) {
        MedicoResponseDTO dto = new MedicoResponseDTO();
        dto.setId(id);
        dto.setNome(nome);
        dto.setSobrenome(sobrenome);
        dto.setEmail(email);
        dto.setEspecializacao(especializacao);
        dto.setFoto(foto);
        return dto;
    }
}