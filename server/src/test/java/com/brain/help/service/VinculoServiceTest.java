package com.brain.help.service;

import com.brain.help.dto.vinculo.VinculoDTO;
import com.brain.help.dto.vinculo.VinculoResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Vinculo;
import com.brain.help.enums.Sexo;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.VinculoRepository;
import com.brain.help.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VinculoServiceTest {

    @Mock
    private VinculoRepository vinculoRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @InjectMocks
    private VinculoService vinculoService;

    // -------------------------------------------------------------------------
    // CADASTRAR
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarVinculoContatoEmergenciaComSucesso() {
        Dependente dep = criarDependente(1L);
        LocalDate nascimento = LocalDate.of(1975, 4, 12);
        VinculoDTO dto = criarVinculoDTO(
                "Ana", "Silva", "51999991111", nascimento, true, "Filha", Sexo.FEMININO, "Sempre presente", "base64foto"
        );
        Vinculo salvo = criarVinculo(10L, dep, dto, "base64foto");

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(vinculoRepository.countByDependenteIdAndContatoEmergenciaTrue(1L)).thenReturn(1L);
        when(vinculoRepository.save(any(Vinculo.class))).thenReturn(salvo);

        VinculoResponseDTO response = vinculoService.cadastrar(dto);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Ana", response.getNome());
        assertEquals("Silva", response.getSobrenome());
        assertEquals("51999991111", response.getTelefone());
        assertEquals(nascimento, response.getDataNascimento());
        assertTrue(response.isContatoEmergencia());
        assertEquals("Filha", response.getVinculo());
        assertEquals(Sexo.FEMININO, response.getSexo());
        assertEquals("Sempre presente", response.getLembrancas());
        assertEquals("base64foto", response.getFoto());

        ArgumentCaptor<Vinculo> captor = ArgumentCaptor.forClass(Vinculo.class);
        verify(vinculoRepository).save(captor.capture());
        assertEquals(dep, captor.getValue().getDependente());
        assertEquals("base64foto", captor.getValue().getFoto());
    }

    @Test
    void deveCadastrarVinculoComFotoEmBrancoConvertendoParaNull() {
        Dependente dep = criarDependente(1L);
        VinculoDTO dto = criarVinculoDTO(
                "Carlos", "Souza", null, null, false, "Amigo", Sexo.MASCULINO, null, "   "
        );
        Vinculo salvo = criarVinculo(11L, dep, dto, null);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(vinculoRepository.save(any(Vinculo.class))).thenReturn(salvo);

        VinculoResponseDTO response = vinculoService.cadastrar(dto);

        assertNull(response.getFoto());

        ArgumentCaptor<Vinculo> captor = ArgumentCaptor.forClass(Vinculo.class);
        verify(vinculoRepository).save(captor.capture());
        assertNull(captor.getValue().getFoto());
        verify(vinculoRepository, never()).countByDependenteIdAndContatoEmergenciaTrue(any());
    }

    @Test
    void deveLancarExcecaoAoCadastrarContatoEmergenciaAcimaDoLimite() {
        Dependente dep = criarDependente(1L);
        VinculoDTO dto = criarVinculoDTO(
                "Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null
        );

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(vinculoRepository.countByDependenteIdAndContatoEmergenciaTrue(1L)).thenReturn(2L);

        BusinessException ex = assertThrows(BusinessException.class, () -> vinculoService.cadastrar(dto));
        assertEquals("Você pode ter no máximo 2 contatos de emergência", ex.getMessage());
        verify(vinculoRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoAoCadastrarContatoEmergenciaSemTelefone() {
        Dependente dep = criarDependente(1L);
        VinculoDTO dto = criarVinculoDTO(
                "Ana", "Silva", "   ", null, true, "Filha", Sexo.FEMININO, null, null
        );

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(vinculoRepository.countByDependenteIdAndContatoEmergenciaTrue(1L)).thenReturn(0L);

        BusinessException ex = assertThrows(BusinessException.class, () -> vinculoService.cadastrar(dto));
        assertEquals("Vinculos sem telefone não podem ser contatos de emergência", ex.getMessage());
        verify(vinculoRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // BUSCAS
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarVinculosDoLogado() {
        Dependente dep = criarDependente(1L);
        Vinculo v1 = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null), null);
        Vinculo v2 = criarVinculo(11L, dep, criarVinculoDTO("Bruno", "Lima", "51999992222", null, false, "Primo", Sexo.MASCULINO, null, null), null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByDependenteIdOrderByContatoEmergenciaDescNomeAsc(1L)).thenReturn(List.of(v1, v2));

        List<VinculoResponseDTO> resultado = vinculoService.buscarVinculosDoLogado();

        assertEquals(2, resultado.size());
        assertEquals(10L, resultado.get(0).getId());
        assertEquals(11L, resultado.get(1).getId());
        verify(vinculoRepository).findByDependenteIdOrderByContatoEmergenciaDescNomeAsc(1L);
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        Dependente dep = criarDependente(1L);
        Vinculo entity = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null), null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        VinculoResponseDTO response = vinculoService.buscarPorId(10L);

        assertEquals(10L, response.getId());
        assertEquals("Ana", response.getNome());
    }

    @Test
    void deveLancarNotFoundAoBuscarPorIdInexistenteOuDeOutroDependente() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByIdAndDependenteId(99L, 1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> vinculoService.buscarPorId(99L));
        assertEquals("Vínculo não encontrado", ex.getMessage());
    }

    @Test
    void deveBuscarPorNomeOuVinculoComTermoLimpo() {
        Dependente dep = criarDependente(1L);
        Vinculo entity = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null), null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.buscarPorDependenteENomeOuVinculo(1L, "Filha")).thenReturn(List.of(entity));

        List<VinculoResponseDTO> resultado = vinculoService.buscarPorNomeOuVinculo("  Filha  ");

        assertEquals(1, resultado.size());
        assertEquals("Filha", resultado.get(0).getVinculo());
        verify(vinculoRepository).buscarPorDependenteENomeOuVinculo(1L, "Filha");
    }

    @Test
    void deveRetornarTodosQuandoTermoDeBuscaForNuloOuEmBranco() {
        Dependente dep = criarDependente(1L);
        Vinculo entity = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null), null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByDependenteIdOrderByContatoEmergenciaDescNomeAsc(1L)).thenReturn(List.of(entity));

        List<VinculoResponseDTO> porNulo = vinculoService.buscarPorNomeOuVinculo(null);
        List<VinculoResponseDTO> porBranco = vinculoService.buscarPorNomeOuVinculo("   ");

        assertEquals(1, porNulo.size());
        assertEquals(1, porBranco.size());
        verify(vinculoRepository, never()).buscarPorDependenteENomeOuVinculo(any(), any());
    }

    // -------------------------------------------------------------------------
    // EDITAR / DELETAR
    // -------------------------------------------------------------------------

    @Test
    void deveEditarVinculoPromovendoParaContatoEmergenciaQuandoAbaixoDoLimite() {
        Dependente dep = criarDependente(1L);
        Vinculo entity = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, false, "Filha", Sexo.FEMININO, "Nota", "foto_antiga"), "foto_antiga");
        VinculoDTO dto = criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, "Nova nota", "foto_nova");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(vinculoRepository.countByDependenteIdAndContatoEmergenciaTrue(1L)).thenReturn(1L);
        when(vinculoRepository.save(entity)).thenReturn(entity);

        VinculoResponseDTO response = vinculoService.editar(10L, dto);

        assertTrue(response.isContatoEmergencia());
        assertEquals("Nova nota", response.getLembrancas());
        assertEquals("foto_nova", response.getFoto());
        verify(vinculoRepository).save(entity);
    }

    @Test
    void deveEditarVinculoQueJaEraContatoEmergenciaSemChecarLimite() {
        Dependente dep = criarDependente(1L);
        Vinculo entity = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, "Nota", "foto_antiga"), "foto_antiga");
        VinculoDTO dto = criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, "Atualizada", null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(vinculoRepository.save(entity)).thenReturn(entity);

        VinculoResponseDTO response = vinculoService.editar(10L, dto);

        assertEquals("Atualizada", response.getLembrancas());
        assertEquals("foto_antiga", response.getFoto());
        verify(vinculoRepository, never()).countByDependenteIdAndContatoEmergenciaTrue(any());
        verify(vinculoRepository).save(entity);
    }

    @Test
    void deveLancarExcecaoAoEditarContatoEmergenciaSemTelefone() {
        Dependente dep = criarDependente(1L);
        Vinculo entity = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null), null);
        VinculoDTO dto = criarVinculoDTO("Ana", "Silva", "", null, true, "Filha", Sexo.FEMININO, null, null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        BusinessException ex = assertThrows(BusinessException.class, () -> vinculoService.editar(10L, dto));
        assertEquals("Vinculos sem telefone não podem ser contatos de emergência", ex.getMessage());
        verify(vinculoRepository, never()).save(any());
    }

    @Test
    void deveDeletarVinculoComSucesso() {
        Dependente dep = criarDependente(1L);
        Vinculo entity = criarVinculo(10L, dep, criarVinculoDTO("Ana", "Silva", "51999991111", null, true, "Filha", Sexo.FEMININO, null, null), null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(vinculoRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        vinculoService.deletar(10L);

        verify(vinculoRepository).delete(entity);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Dependente criarDependente(Long id) {
        Dependente d = new Dependente();
        d.setId(id);
        return d;
    }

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

    private Vinculo criarVinculo(Long id,
                                 Dependente dependente,
                                 VinculoDTO dto,
                                 String foto) {
        Vinculo entity = new Vinculo();
        entity.setId(id);
        entity.setDependente(dependente);
        entity.setNome(dto.getNome());
        entity.setSobrenome(dto.getSobrenome());
        entity.setTelefone(dto.getTelefone());
        entity.setDataNascimento(dto.getDataNascimento());
        entity.setContatoEmergencia(dto.isContatoEmergencia());
        entity.setVinculo(dto.getVinculo());
        entity.setSexo(dto.getSexo());
        entity.setLembrancas(dto.getLembrancas());
        entity.setFoto(foto);
        return entity;
    }
}