package com.brain.help.service;

import com.brain.help.dto.fotografia.FotografiaDTO;
import com.brain.help.dto.fotografia.FotografiaResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Fotografia;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.FotografiaRepository;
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
class FotografiaServiceTest {

    @Mock
    private FotografiaRepository fotografiaRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @InjectMocks
    private FotografiaService fotografiaService;

    // -------------------------------------------------------------------------
    // CADASTRAR
    // -------------------------------------------------------------------------

    @Test
    void deveCadastrarFotografiaComSucesso() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 5, 10);
        FotografiaDTO dto = criarFotografiaDTO("Parque Redenção", data, "Passeio de domingo", "base64foto");
        Fotografia salva = criarFotografia(10L, dep, "Parque Redenção", data, "Passeio de domingo", "base64foto");

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(fotografiaRepository.save(any(Fotografia.class))).thenReturn(salva);

        FotografiaResponseDTO response = fotografiaService.cadastrar(dto);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Parque Redenção", response.getLugar());
        assertEquals(data, response.getData());
        assertEquals("Passeio de domingo", response.getLembrancas());
        assertEquals("base64foto", response.getFoto());

        ArgumentCaptor<Fotografia> captor = ArgumentCaptor.forClass(Fotografia.class);
        verify(fotografiaRepository).save(captor.capture());
        assertEquals(dep, captor.getValue().getDependente());
        assertEquals("base64foto", captor.getValue().getFoto());
    }

    @Test
    void deveConverterFotoEmBrancoParaNullAoCadastrar() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 5, 10);
        FotografiaDTO dto = criarFotografiaDTO("Praia", data, "Férias", "   ");
        Fotografia salva = criarFotografia(11L, dep, "Praia", data, "Férias", null);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(fotografiaRepository.save(any(Fotografia.class))).thenReturn(salva);

        FotografiaResponseDTO response = fotografiaService.cadastrar(dto);

        assertNull(response.getFoto());

        ArgumentCaptor<Fotografia> captor = ArgumentCaptor.forClass(Fotografia.class);
        verify(fotografiaRepository).save(captor.capture());
        assertNull(captor.getValue().getFoto());
    }

    // -------------------------------------------------------------------------
    // BUSCAS
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarTodasDoLogado() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 5, 10);
        Fotografia f1 = criarFotografia(10L, dep, "Parque", data, "Lembrança 1", "foto1");
        Fotografia f2 = criarFotografia(11L, dep, "Praia", data.minusDays(1), "Lembrança 2", "foto2");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByDependenteIdOrderByDataDesc(1L)).thenReturn(List.of(f1, f2));

        List<FotografiaResponseDTO> resultado = fotografiaService.buscarTodosDoLogado();

        assertEquals(2, resultado.size());
        assertEquals(10L, resultado.get(0).getId());
        assertEquals(11L, resultado.get(1).getId());
        verify(fotografiaRepository).findByDependenteIdOrderByDataDesc(1L);
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 5, 10);
        Fotografia entity = criarFotografia(10L, dep, "Parque", data, "Lembrança", "foto");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        FotografiaResponseDTO response = fotografiaService.buscarPorId(10L);

        assertEquals(10L, response.getId());
        assertEquals("Parque", response.getLugar());
    }

    @Test
    void deveLancarNotFoundAoBuscarPorIdInexistenteOuDeOutroDependente() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByIdAndDependenteId(99L, 1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> fotografiaService.buscarPorId(99L));
        assertEquals("Fotografia não encontrada", ex.getMessage());
    }

    @Test
    void deveBuscarPorLugarComTermoLimpo() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 5, 10);
        Fotografia entity = criarFotografia(10L, dep, "Gramado", data, "Inverno", "foto");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.buscarPorDependenteELugar(1L, "Gramado")).thenReturn(List.of(entity));

        List<FotografiaResponseDTO> resultado = fotografiaService.buscarPorLugar("  Gramado  ");

        assertEquals(1, resultado.size());
        assertEquals("Gramado", resultado.get(0).getLugar());
        verify(fotografiaRepository).buscarPorDependenteELugar(1L, "Gramado");
    }

    @Test
    void deveRetornarTodasQuandoTermoDeBuscaPorLugarForNuloOuEmBranco() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 5, 10);
        Fotografia entity = criarFotografia(10L, dep, "Gramado", data, "Inverno", "foto");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByDependenteIdOrderByDataDesc(1L)).thenReturn(List.of(entity));

        List<FotografiaResponseDTO> porNulo = fotografiaService.buscarPorLugar(null);
        List<FotografiaResponseDTO> porBranco = fotografiaService.buscarPorLugar("   ");

        assertEquals(1, porNulo.size());
        assertEquals(1, porBranco.size());
        verify(fotografiaRepository, never()).buscarPorDependenteELugar(any(), any());
    }

    // -------------------------------------------------------------------------
    // EDITAR / DELETAR
    // -------------------------------------------------------------------------

    @Test
    void deveEditarFotografiaAtualizandoFoto() {
        Dependente dep = criarDependente(1L);
        LocalDate dataAntiga = LocalDate.of(2025, 1, 1);
        LocalDate dataNova = LocalDate.of(2025, 6, 15);
        Fotografia entity = criarFotografia(10L, dep, "Antigo", dataAntiga, "Velha", "foto_antiga");
        FotografiaDTO dto = criarFotografiaDTO("Novo", dataNova, "Nova", "foto_nova");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(fotografiaRepository.save(entity)).thenReturn(entity);

        FotografiaResponseDTO response = fotografiaService.editar(10L, dto);

        assertEquals("Novo", response.getLugar());
        assertEquals(dataNova, response.getData());
        assertEquals("Nova", response.getLembrancas());
        assertEquals("foto_nova", response.getFoto());
        verify(fotografiaRepository).save(entity);
    }

    @Test
    void deveLimparFotoQuandoEditarReceberFotoEmBranco() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 6, 15);
        Fotografia entity = criarFotografia(10L, dep, "Lugar", data, "Nota", "foto_antiga");
        FotografiaDTO dto = criarFotografiaDTO("Lugar", data, "Nota", "   ");

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(fotografiaRepository.save(entity)).thenReturn(entity);

        FotografiaResponseDTO response = fotografiaService.editar(10L, dto);

        assertNull(response.getFoto());
        verify(fotografiaRepository).save(entity);
    }

    @Test
    void deveManterFotoAtualQuandoEditarReceberFotoNula() {
        Dependente dep = criarDependente(1L);
        LocalDate data = LocalDate.of(2025, 6, 15);
        Fotografia entity = criarFotografia(10L, dep, "Lugar", data, "Nota", "foto_existente");
        FotografiaDTO dto = criarFotografiaDTO("Lugar Atualizado", data, "Nota Atualizada", null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));
        when(fotografiaRepository.save(entity)).thenReturn(entity);

        FotografiaResponseDTO response = fotografiaService.editar(10L, dto);

        assertEquals("Lugar Atualizado", response.getLugar());
        assertEquals("foto_existente", response.getFoto());
        verify(fotografiaRepository).save(entity);
    }

    @Test
    void deveDeletarFotografiaComSucesso() {
        Dependente dep = criarDependente(1L);
        Fotografia entity = criarFotografia(10L, dep, "Lugar", LocalDate.now(), "Nota", null);

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(fotografiaRepository.findByIdAndDependenteId(10L, 1L)).thenReturn(Optional.of(entity));

        fotografiaService.deletar(10L);

        verify(fotografiaRepository).delete(entity);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Dependente criarDependente(Long id) {
        Dependente d = new Dependente();
        d.setId(id);
        return d;
    }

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

    private Fotografia criarFotografia(Long id,
                                       Dependente dependente,
                                       String lugar,
                                       LocalDate data,
                                       String lembrancas,
                                       String foto) {
        Fotografia entity = new Fotografia();
        entity.setId(id);
        entity.setDependente(dependente);
        entity.setLugar(lugar);
        entity.setData(data);
        entity.setLembrancas(lembrancas);
        entity.setFoto(foto);
        return entity;
    }
}