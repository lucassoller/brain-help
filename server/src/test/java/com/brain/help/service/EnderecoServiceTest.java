package com.brain.help.service;

import com.brain.help.dto.endereco.EnderecoDTO;
import com.brain.help.dto.endereco.EnderecoResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Endereco;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.mapper.EnderecoMapper;
import com.brain.help.repository.EnderecoRepository;
import com.brain.help.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceTest {

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @Mock
    private EnderecoMapper enderecoMapper;

    @InjectMocks
    private EnderecoService enderecoService;

    // -------------------------------------------------------------------------
    // CADASTRAR
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarEnderecoComoNaoPrincipal() throws Exception {
        Dependente dep = criarDependente(1L);
        EnderecoDTO dto = criarEnderecoDTO("Casa", "Rua A", 100, "Centro", "Sapucaia do Sul", "RS", "93200-000");
        Endereco entity = criarEndereco(null, "Casa", "Rua A", 100, "Centro", "Sapucaia do Sul", "RS", "93200-000", true, dep);
        Endereco salvo = criarEndereco(10L, "Casa", "Rua A", 100, "Centro", "Sapucaia do Sul", "RS", "93200-000", false, dep);
        EnderecoResponseDTO responseDTO = criarEnderecoResponseDTO(10L, "Casa", false);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(enderecoMapper.toEntity(dto, dep)).thenReturn(entity);
        when(enderecoRepository.save(entity)).thenReturn(salvo);
        when(enderecoMapper.toDTO(salvo)).thenReturn(responseDTO);

        EnderecoResponseDTO response = enderecoService.cadastrar(dto);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertFalse(entity.isPrincipal());
        assertFalse(response.isPrincipal());
        verify(enderecoRepository).save(entity);
    }

    // -------------------------------------------------------------------------
    // BUSCAS
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarTodosDoLogadoOrdenado() {
        Endereco e1 = criarEndereco(10L, "Meu endereço", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", true, null);
        Endereco e2 = criarEndereco(11L, "Trabalho", "Rua B", 20, "Centro", "Porto Alegre", "RS", "90000-000", false, null);
        EnderecoResponseDTO dto1 = criarEnderecoResponseDTO(10L, "Meu endereço", true);
        EnderecoResponseDTO dto2 = criarEnderecoResponseDTO(11L, "Trabalho", false);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByDependenteIdOrderByPrincipalDescTituloAsc(1L))
                .thenReturn(List.of(e1, e2));
        when(enderecoMapper.toDTO(e1)).thenReturn(dto1);
        when(enderecoMapper.toDTO(e2)).thenReturn(dto2);

        List<EnderecoResponseDTO> resultado = enderecoService.buscarTodosDoLogado();

        assertEquals(2, resultado.size());
        assertEquals(10L, resultado.get(0).getId());
        assertEquals(11L, resultado.get(1).getId());
        verify(enderecoRepository).findByDependenteIdOrderByPrincipalDescTituloAsc(1L);
    }

    @Test
    void deveBuscarDoLogadoPorIdComSucesso() {
        Endereco entity = criarEndereco(10L, "Casa", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", false, null);
        EnderecoResponseDTO dto = criarEnderecoResponseDTO(10L, "Casa", false);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(enderecoMapper.toDTO(entity)).thenReturn(dto);

        EnderecoResponseDTO response = enderecoService.buscarDoLogadoPorId(10L);

        assertEquals(10L, response.getId());
        assertEquals("Casa", response.getTitulo());
    }

    @Test
    void deveLancarNotFoundAoBuscarEnderecoInexistenteOuDeOutroDependente() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByIdAndDependenteId(99L, 1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> enderecoService.buscarDoLogadoPorId(99L));
        assertEquals("Endereço não encontrado", ex.getMessage());
    }

    @Test
    void deveBuscarPorTituloComTermoLimpo() {
        Endereco entity = criarEndereco(10L, "Consultório", "Av. Assis Brasil", 500, "Jardim", "Porto Alegre", "RS", "91000-000", false, null);
        EnderecoResponseDTO dto = criarEnderecoResponseDTO(10L, "Consultório", false);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.buscarPorDependenteETitulo(1L, "Consultório")).thenReturn(List.of(entity));
        when(enderecoMapper.toDTO(entity)).thenReturn(dto);

        List<EnderecoResponseDTO> resultado = enderecoService.buscarPorTitulo("  Consultório  ");

        assertEquals(1, resultado.size());
        assertEquals("Consultório", resultado.get(0).getTitulo());
        verify(enderecoRepository).buscarPorDependenteETitulo(1L, "Consultório");
    }

    @Test
    void deveRetornarTodosQuandoTermoDeBuscaPorTituloForNuloOuEmBranco() {
        Endereco entity = criarEndereco(10L, "Casa", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", true, null);
        EnderecoResponseDTO dto = criarEnderecoResponseDTO(10L, "Casa", true);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByDependenteIdOrderByPrincipalDescTituloAsc(1L)).thenReturn(List.of(entity));
        when(enderecoMapper.toDTO(entity)).thenReturn(dto);

        List<EnderecoResponseDTO> porNulo = enderecoService.buscarPorTitulo(null);
        List<EnderecoResponseDTO> porBranco = enderecoService.buscarPorTitulo("   ");

        assertEquals(1, porNulo.size());
        assertEquals(1, porBranco.size());
        verify(enderecoRepository, never()).buscarPorDependenteETitulo(any(), any());
    }

    // -------------------------------------------------------------------------
    // EDITAR
    // -------------------------------------------------------------------------

    @Test
    void deveEditarEnderecoSecundarioComSucesso() {
        Endereco entity = criarEndereco(10L, "Antigo", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", false, null);
        EnderecoDTO dto = criarEnderecoDTO("Novo", "Rua B", 20, "Centro", "Sapucaia do Sul", "RS", "93200-000");
        EnderecoResponseDTO responseDTO = criarEnderecoResponseDTO(10L, "Novo", false);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(enderecoRepository.save(entity)).thenReturn(entity);
        when(enderecoMapper.toDTO(entity)).thenReturn(responseDTO);

        EnderecoResponseDTO response = enderecoService.editarDoLogado(10L, dto);

        assertEquals("Novo", response.getTitulo());
        verify(enderecoMapper).atualizarEntity(entity, dto);
        verify(enderecoRepository).save(entity);
    }

    @Test
    void deveDefinirTituloPadraoQuandoEnderecoPrincipalFicarSemTituloNaEdicao() {
        Endereco entity = criarEndereco(10L, "   ", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", true, null);
        EnderecoDTO dto = criarEnderecoDTO(null, "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000");
        EnderecoResponseDTO responseDTO = criarEnderecoResponseDTO(10L, "Meu endereço", true);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(enderecoRepository.save(entity)).thenReturn(entity);
        when(enderecoMapper.toDTO(entity)).thenReturn(responseDTO);

        enderecoService.editarDoLogado(10L, dto);

        assertEquals("Meu endereço", entity.getTitulo());
        verify(enderecoRepository).save(entity);
    }

    @Test
    void devePreservarTituloQuandoEnderecoPrincipalJaTiverTituloNaEdicao() {
        Endereco entity = criarEndereco(10L, "Casa Principal", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", true, null);
        EnderecoDTO dto = criarEnderecoDTO("Casa Principal", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000");
        EnderecoResponseDTO responseDTO = criarEnderecoResponseDTO(10L, "Casa Principal", true);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(enderecoRepository.save(entity)).thenReturn(entity);
        when(enderecoMapper.toDTO(entity)).thenReturn(responseDTO);

        enderecoService.editarDoLogado(10L, dto);

        assertEquals("Casa Principal", entity.getTitulo());
        verify(enderecoRepository).save(entity);
    }

    // -------------------------------------------------------------------------
    // DELETAR
    // -------------------------------------------------------------------------

    @Test
    void deveDeletarEnderecoSecundarioComSucesso() {
        Endereco entity = criarEndereco(10L, "Secundário", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", false, null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        enderecoService.deletarDoLogado(10L);

        verify(enderecoRepository).delete(entity);
    }

    @Test
    void deveLancarBusinessExceptionAoTentarDeletarEnderecoPrincipal() {
        Endereco entity = criarEndereco(10L, "Meu endereço", "Rua A", 10, "Centro", "Sapucaia do Sul", "RS", "93200-000", true, null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(enderecoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> enderecoService.deletarDoLogado(10L));
        assertEquals("Não é possível excluir o endereço principal", ex.getMessage());
        verify(enderecoRepository, never()).delete(any());
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Dependente criarDependente(Long id) {
        Dependente d = new Dependente();
        d.setId(id);
        return d;
    }

    private Endereco criarEndereco(Long id,
                                   String titulo,
                                   String logradouro,
                                   Integer numero,
                                   String bairro,
                                   String cidade,
                                   String estado,
                                   String cep,
                                   boolean principal,
                                   Dependente dependente) {
        Endereco e = new Endereco();
        e.setId(id);
        e.setTitulo(titulo);
        e.setLogradouro(logradouro);
        e.setNumero(numero);
        e.setBairro(bairro);
        e.setCidade(cidade);
        e.setEstado(estado);
        e.setCep(cep);
        e.setPrincipal(principal);
        e.setDependente(dependente);
        return e;
    }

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