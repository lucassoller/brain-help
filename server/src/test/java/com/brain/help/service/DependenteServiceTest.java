package com.brain.help.service;

import com.brain.help.dto.TelefoneResponseDTO;
import com.brain.help.dto.dependente.DependenteCardResponseDTO;
import com.brain.help.dto.dependente.DependenteDTO;
import com.brain.help.dto.dependente.DependenteEdicaoDTO;
import com.brain.help.dto.dependente.DependenteResponseDTO;
import com.brain.help.dto.endereco.EnderecoDTO;
import com.brain.help.dto.endereco.EnderecoResponseDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Endereco;
import com.brain.help.entity.Medico;
import com.brain.help.enums.EstagioAlzheimer;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.ConflictException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.mapper.EnderecoMapper;
import com.brain.help.projection.TelefoneProjection;
import com.brain.help.repository.DependenteRepository;
import com.brain.help.repository.EnderecoRepository;
import com.brain.help.repository.MedicoRepository;
import com.brain.help.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DependenteServiceTest {

    @Mock
    private DependenteRepository dependenteRepository;

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private EnderecoMapper enderecoMapper;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MedicoRepository medicoRepository;

    @InjectMocks
    private DependenteService dependenteService;

    // -------------------------------------------------------------------------
    // CRIAR
    // -------------------------------------------------------------------------

    @Test
    void deveCriarDependenteComSucesso() {
        DependenteDTO dto = new DependenteDTO();
        dto.setNome("Helena");
        dto.setSobrenome("Silva");
        dto.setEstagioAlzheimer(EstagioAlzheimer.INICIAL);
        dto.setEmail("helena@exemplo.com");
        dto.setTelefone("51999990001");
        dto.setSenha("123456");
        dto.setConfirmarSenha("123456");
        dto.setDataNascimento(LocalDate.of(1945, 3, 12));
        dto.setDataDiagnostico(LocalDate.of(2023, 5, 14));
        dto.setFoto("   ");
        dto.setEnderecoDTO(criarEnderecoDTO(
                "Meu endereço",
                "Rua das Flores",
                123,
                "Apto 202",
                "Centro",
                "Sapucaia do Sul",
                "RS",
                "93200-000",
                "foto-endereco"
        ));

        Dependente salvo = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );

        when(dependenteRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(medicoRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash_123456");
        when(dependenteRepository.save(any(Dependente.class))).thenReturn(salvo);
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(1L)).thenReturn(Optional.empty());

        DependenteResponseDTO response = dependenteService.criar(dto);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Helena", response.getNome());
        assertEquals("helena@exemplo.com", response.getEmail());
        assertEquals(EstagioAlzheimer.INICIAL, response.getEstagioAlzheimer());

        ArgumentCaptor<Dependente> captor = ArgumentCaptor.forClass(Dependente.class);
        verify(dependenteRepository).save(captor.capture());
        assertEquals("hash_123456", captor.getValue().getSenhaHash());
        assertEquals(EstagioAlzheimer.INICIAL, captor.getValue().getEstagioAlzheimer());
        assertNull(captor.getValue().getFoto());

        ArgumentCaptor<Endereco> enderecoCaptor = ArgumentCaptor.forClass(Endereco.class);
        verify(enderecoRepository).save(enderecoCaptor.capture());
        assertTrue(enderecoCaptor.getValue().isPrincipal());
        assertEquals("Meu endereço", enderecoCaptor.getValue().getTitulo());
        verify(enderecoMapper).atualizarEntity(any(Endereco.class), eq(dto.getEnderecoDTO()));
    }

    @Test
    void deveLancarExcecaoAoCriarComSenhaEmBranco() {
        DependenteDTO dto = new DependenteDTO();
        dto.setSenha("   ");

        BusinessException ex = assertThrows(BusinessException.class, () -> dependenteService.criar(dto));
        assertEquals("A senha é obrigatória no cadastro", ex.getMessage());
        verifyNoInteractions(dependenteRepository, medicoRepository);
    }

    @Test
    void deveLancarExcecaoAoCriarComSenhasDiferentes() {
        DependenteDTO dto = new DependenteDTO();
        dto.setSenha("123456");
        dto.setConfirmarSenha("654321");

        BusinessException ex = assertThrows(BusinessException.class, () -> dependenteService.criar(dto));
        assertEquals("As senhas não coincidem", ex.getMessage());
        verifyNoInteractions(dependenteRepository, medicoRepository);
    }

    @Test
    void deveLancarConflictAoCriarComEmailJaExistente() {
        DependenteDTO dto = new DependenteDTO();
        dto.setEmail("jaexiste@exemplo.com");
        dto.setSenha("123456");
        dto.setConfirmarSenha("123456");

        when(dependenteRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> dependenteService.criar(dto));
        assertEquals("Email já cadastrado", ex.getMessage());
        verify(dependenteRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // BUSCAS DE PERFIL / ID
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarPerfilLogado() {
        Dependente dep = criarDependente(
                1L, "Maria", "Oliveira", "maria@exemplo.com", null, EstagioAlzheimer.INTERMEDIARIO
        );
        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(1L)).thenReturn(Optional.empty());

        DependenteResponseDTO response = dependenteService.buscarPerfilLogado();

        assertEquals(1L, response.getId());
        assertEquals("Maria", response.getNome());
        assertEquals(EstagioAlzheimer.INTERMEDIARIO, response.getEstagioAlzheimer());
    }

    @Test
    void devePreencherEnderecoNoDtoQuandoEnderecoPrincipalExistir() {
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        Endereco endereco = criarEndereco(
                10L,
                "Meu endereço",
                "Rua das Flores",
                123,
                "Apto 202",
                "Centro",
                "Sapucaia do Sul",
                "RS",
                "93200-000",
                true,
                dep
        );
        EnderecoResponseDTO enderecoResponseDTO = criarEnderecoResponseDTO(
                10L,
                "Meu endereço",
                "Rua das Flores",
                123,
                "Apto 202",
                "Centro",
                "Sapucaia do Sul",
                "RS",
                "93200-000",
                "foto-endereco",
                true
        );

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(1L)).thenReturn(Optional.of(endereco));
        when(enderecoMapper.toDTO(endereco)).thenReturn(enderecoResponseDTO);

        DependenteResponseDTO response = dependenteService.buscarPerfilLogado();

        assertNotNull(response);
        assertSame(enderecoResponseDTO, response.getEndereco());
        assertEquals(10L, response.getEndereco().getId());
        assertEquals("Meu endereço", response.getEndereco().getTitulo());
        assertEquals("Rua das Flores", response.getEndereco().getLogradouro());
        assertEquals(123, response.getEndereco().getNumero());
        assertEquals("Apto 202", response.getEndereco().getComplemento());
        assertEquals("Sapucaia do Sul", response.getEndereco().getCidade());
        assertEquals("foto-endereco", response.getEndereco().getFoto());
        assertTrue(response.getEndereco().isPrincipal());
        verify(enderecoMapper).toDTO(endereco);
    }

    @Test
    void deveBuscarVinculadoPorId() {
        Medico medico = criarMedico(10L, "Dr. João", "Souza");
        Dependente dep = criarDependente(
                2L, "Carlos", "Pereira", "carlos@exemplo.com", medico, EstagioAlzheimer.AVANCADO
        );

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(medico);
        when(dependenteRepository.findByIdAndMedicoId(2L, 10L)).thenReturn(dep);
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(2L)).thenReturn(Optional.empty());

        DependenteResponseDTO response = dependenteService.buscarVinculadoPorId(2L);

        assertEquals(2L, response.getId());
        assertEquals("Carlos", response.getNome());
        assertEquals(EstagioAlzheimer.AVANCADO, response.getEstagioAlzheimer());
        verify(dependenteRepository).findByIdAndMedicoId(2L, 10L);
    }

    @Test
    void deveBuscarPorIdComSucesso() {
        Dependente dep = criarDependente(
                3L, "Rosa", "Ferreira", "rosa@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        when(dependenteRepository.findById(3L)).thenReturn(Optional.of(dep));
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(3L)).thenReturn(Optional.empty());

        DependenteResponseDTO response = dependenteService.buscarPorId(3L);

        assertEquals(3L, response.getId());
        assertEquals("Rosa", response.getNome());
        assertEquals(EstagioAlzheimer.INICIAL, response.getEstagioAlzheimer());
    }

    @Test
    void deveLancarNotFoundAoBuscarPorIdInexistente() {
        when(dependenteRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> dependenteService.buscarPorId(99L));
        assertEquals("Dependente não encontrado", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // ATUALIZAR PERFIL E SENHA
    // -------------------------------------------------------------------------

    @Test
    void deveAtualizarPerfilLogado() {
        Dependente entity = criarDependente(
                1L, "Antigo", "Nome", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        DependenteEdicaoDTO dto = new DependenteEdicaoDTO();
        dto.setNome("Novo");
        dto.setSobrenome("Sobrenome");
        dto.setTelefone("51988887777");
        dto.setEstagioAlzheimer(EstagioAlzheimer.INTERMEDIARIO);
        dto.setFoto("base64img");
        dto.setEnderecoDTO(criarEnderecoDTO(
                null,
                "Av. Paulista",
                1000,
                null,
                "Bela Vista",
                "Porto Alegre",
                "RS",
                "90000-000",
                null
        ));

        Endereco enderecoExistente = criarEndereco(
                10L,
                null,
                "Rua Antiga",
                1,
                null,
                "Centro",
                "Porto Alegre",
                "RS",
                "90000-000",
                true,
                entity
        );

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(entity);
        when(dependenteRepository.save(any(Dependente.class))).thenAnswer(inv -> inv.getArgument(0));
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(1L))
                .thenReturn(Optional.of(enderecoExistente))
                .thenReturn(Optional.of(enderecoExistente));

        DependenteResponseDTO response = dependenteService.atualizarPerfilLogado(dto);

        assertEquals("Novo", response.getNome());
        assertEquals("Sobrenome", response.getSobrenome());
        assertEquals("51988887777", response.getTelefone());
        assertEquals(EstagioAlzheimer.INTERMEDIARIO, response.getEstagioAlzheimer());
        assertEquals("base64img", response.getFoto());
        assertEquals("Meu endereço", enderecoExistente.getTitulo());
        verify(enderecoMapper).atualizarEntity(enderecoExistente, dto.getEnderecoDTO());
        verify(enderecoRepository).save(enderecoExistente);
        verify(dependenteRepository).save(entity);
    }

    @Test
    void deveAtualizarSenhaLogadoComSucesso() {
        Dependente entity = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        entity.setSenhaHash("hash_atual");

        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmarSenha("novaSenha");

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(entity);
        when(passwordEncoder.matches("senhaAtual", "hash_atual")).thenReturn(true);
        when(passwordEncoder.encode("novaSenha")).thenReturn("hash_nova");
        when(dependenteRepository.save(entity)).thenReturn(entity);
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(1L)).thenReturn(Optional.empty());

        dependenteService.atualizarSenhaLogado(dto);

        assertEquals("hash_nova", entity.getSenhaHash());
        verify(dependenteRepository).save(entity);
    }

    @Test
    void deveLancarExcecaoQuandoSenhaAtualForInvalida() {
        Dependente entity = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        entity.setSenhaHash("hash_atual");

        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("errada");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmarSenha("novaSenha");

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(entity);
        when(passwordEncoder.matches("errada", "hash_atual")).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> dependenteService.atualizarSenhaLogado(dto));
        assertEquals("Senha atual inválida", ex.getMessage());
        verify(dependenteRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoNovaSenhaEConfirmacaoNaoCoincidirem() {
        Dependente entity = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        entity.setSenhaHash("hash_atual");

        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha1");
        dto.setConfirmarSenha("novaSenha2");

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(entity);
        when(passwordEncoder.matches("senhaAtual", "hash_atual")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> dependenteService.atualizarSenhaLogado(dto));
        assertEquals("As senhas não coincidem", ex.getMessage());
        verify(dependenteRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoNovaSenhaForIgualAAtual() {
        Dependente entity = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        entity.setSenhaHash("hash_atual");

        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("mesmaSenha");
        dto.setNovaSenha("mesmaSenha");
        dto.setConfirmarSenha("mesmaSenha");

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(entity);
        when(passwordEncoder.matches("mesmaSenha", "hash_atual")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> dependenteService.atualizarSenhaLogado(dto));
        assertEquals("A nova senha deve ser diferente da senha atual", ex.getMessage());
        verify(dependenteRepository, never()).save(any());
    }

    @Test
    void deveIgnorarEnderecoQuandoEnderecoDtoForNuloNaAtualizacao() {
        Dependente entity = criarDependente(
                1L, "Antigo", "Nome", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        DependenteEdicaoDTO dto = new DependenteEdicaoDTO();
        dto.setNome("Novo");
        dto.setSobrenome("Sobrenome");
        dto.setTelefone("51988887777");
        dto.setEnderecoDTO(null);

        when(usuarioLogadoService.getDependenteLogado()).thenReturn(entity);
        when(dependenteRepository.save(any(Dependente.class))).thenAnswer(inv -> inv.getArgument(0));
        when(enderecoRepository.findByDependenteIdAndPrincipalTrue(1L)).thenReturn(Optional.empty());

        DependenteResponseDTO response = dependenteService.atualizarPerfilLogado(dto);

        assertEquals("Novo", response.getNome());
        assertNull(response.getEndereco());
        verify(enderecoRepository, times(1)).findByDependenteIdAndPrincipalTrue(1L);
        verify(enderecoMapper, never()).atualizarEntity(any(), any());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    // -------------------------------------------------------------------------
    // VINCULAR / DESVINCULAR
    // -------------------------------------------------------------------------

    @Test
    void deveVincularDependenteAoMedicoLogado() {
        Medico medico = criarMedico(10L, "Dr. João", "Souza");
        Dependente dependente = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(medico);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dependente));

        dependenteService.vincularAoMedicoLogado(1L);

        assertEquals(medico, dependente.getMedico());
        verify(dependenteRepository).save(dependente);
    }

    @Test
    void deveLancarBusinessExceptionAoVincularDependenteJaVinculadoAoMesmoMedico() {
        Medico medico = criarMedico(10L, "Dr. João", "Souza");
        Dependente dependente = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", medico, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(medico);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dependente));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> dependenteService.vincularAoMedicoLogado(1L));
        assertEquals("Este dependente já está vinculado a você", ex.getMessage());
        verify(dependenteRepository, never()).save(any());
    }

    @Test
    void deveLancarConflictAoVincularDependenteVinculadoAOutroMedico() {
        Medico medicoLogado = criarMedico(10L, "Dr. João", "Souza");
        Medico outroMedico = criarMedico(20L, "Dra. Ana", "Lima");
        Dependente dependente = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", outroMedico, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(medicoLogado);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dependente));

        ConflictException ex = assertThrows(ConflictException.class,
                () -> dependenteService.vincularAoMedicoLogado(1L));
        assertEquals("Este dependente já está vinculado a outro médico", ex.getMessage());
        verify(dependenteRepository, never()).save(any());
    }

    @Test
    void deveDesvincularDependenteDoMedicoLogado() {
        Medico medico = criarMedico(10L, "Dr. João", "Souza");
        Dependente dependente = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", medico, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dependente));

        dependenteService.desvincularAoMedicoLogado(1L);

        assertNull(dependente.getMedico());
        verify(dependenteRepository).save(dependente);
    }

    @Test
    void deveLancarConflictAoDesvincularDependenteDeOutroMedico() {
        Medico outroMedico = criarMedico(20L, "Dra. Ana", "Lima");
        Dependente dependente = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", outroMedico, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dependente));

        ConflictException ex = assertThrows(ConflictException.class,
                () -> dependenteService.desvincularAoMedicoLogado(1L));
        assertEquals("Este dependente está vinculado a outro médico", ex.getMessage());
        verify(dependenteRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // BUSCAR MEU MEDICO
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarMeuMedicoComSucesso() {
        Medico medico = criarMedico(10L, "Dr. João", "Souza");
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", medico, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(dependenteRepository.buscarComMedicoPorId(1L)).thenReturn(Optional.of(dep));

        MedicoResponseDTO response = dependenteService.buscarMeuMedico();

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Dr. João", response.getNome());
    }

    @Test
    void deveRetornarNullQuandoDependenteNaoTiverMedico() {
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(dependenteRepository.buscarComMedicoPorId(1L)).thenReturn(Optional.of(dep));

        assertNull(dependenteService.buscarMeuMedico());
    }

    @Test
    void deveLancarNotFoundAoBuscarMeuMedicoQuandoDependenteNaoExistir() {
        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(99L);
        when(dependenteRepository.buscarComMedicoPorId(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> dependenteService.buscarMeuMedico());
        assertEquals("Dependente não encontrado", ex.getMessage());
        verify(dependenteRepository).buscarComMedicoPorId(99L);
    }

    // -------------------------------------------------------------------------
    // PAGINAÇÃO (DISPONÍVEIS E VINCULADOS)
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarDisponiveisPaginado() {
        Pageable pageable = PageRequest.of(0, 12, Sort.by("nome").ascending());
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );

        when(dependenteRepository.buscarDisponiveis(pageable))
                .thenReturn(new PageImpl<>(List.of(dep), pageable, 1));

        Page<DependenteCardResponseDTO> resultado = dependenteService.buscarDisponiveis(pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals("Helena", resultado.getContent().get(0).getNome());
        verify(dependenteRepository).buscarDisponiveis(pageable);
    }

    @Test
    void deveBuscarDisponiveisPorNomeOuEmailComTermoLimpo() {
        Pageable pageable = PageRequest.of(0, 12);
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );

        when(dependenteRepository.buscarDisponiveisPorNomeOuEmail("helena", pageable))
                .thenReturn(new PageImpl<>(List.of(dep), pageable, 1));

        Page<DependenteCardResponseDTO> resultado =
                dependenteService.buscarDisponiveisPorNomeOuEmail("  helena  ", pageable);

        assertEquals(1, resultado.getTotalElements());
        verify(dependenteRepository).buscarDisponiveisPorNomeOuEmail("helena", pageable);
    }

    @Test
    void deveLancarExcecaoAoBuscarDisponiveisComTermoCurto() {
        Pageable pageable = PageRequest.of(0, 12);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> dependenteService.buscarDisponiveisPorNomeOuEmail("a", pageable));
        assertEquals("Informe pelo menos 2 caracteres para a busca", ex.getMessage());
        verifyNoInteractions(dependenteRepository);
    }

    @Test
    void deveBuscarVinculadosDoMedicoLogadoPaginado() {
        Pageable pageable = PageRequest.of(0, 12);
        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.findByMedicoId(10L, pageable))
                .thenReturn(Page.empty(pageable));

        Page<DependenteCardResponseDTO> resultado = dependenteService.buscarVinculados(pageable);

        assertEquals(0, resultado.getTotalElements());
        verify(dependenteRepository).findByMedicoId(10L, pageable);
    }

    @Test
    void deveBuscarVinculadosPorNomeOuEmailComTermoLimpo() {
        Pageable pageable = PageRequest.of(0, 12);
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );

        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);
        when(dependenteRepository.buscarVinculadosPorNomeOuEmail(10L, "helena", pageable))
                .thenReturn(new PageImpl<>(List.of(dep), pageable, 1));

        Page<DependenteCardResponseDTO> resultado =
                dependenteService.buscarVinculadosPorNomeOuEmail("  helena  ", pageable);

        assertEquals(1, resultado.getTotalElements());
        verify(dependenteRepository).buscarVinculadosPorNomeOuEmail(10L, "helena", pageable);
    }

    @Test
    void deveLancarExcecaoAoBuscarVinculadosComTermoCurto() {
        Pageable pageable = PageRequest.of(0, 12);
        when(usuarioLogadoService.getMedicoIdLogado()).thenReturn(10L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> dependenteService.buscarVinculadosPorNomeOuEmail(" ", pageable));
        assertEquals("Informe pelo menos 2 caracteres para a busca", ex.getMessage());
        verify(dependenteRepository, never()).buscarVinculadosPorNomeOuEmail(any(), any(), any());
    }

    // -------------------------------------------------------------------------
    // TELEFONES DE EMERGÊNCIA
    // -------------------------------------------------------------------------

    @Test
    void deveListarTelefonesEmergencia() {
        TelefoneProjection proj = new TelefoneProjection() {
            @Override
            public String getNome() {
                return "Ana";
            }

            @Override
            public String getSobrenome() {
                return "Silva";
            }

            @Override
            public String getTelefone() {
                return "51999991111";
            }

            @Override
            public String getVinculo() {
                return "filha";
            }
        };

        when(usuarioLogadoService.getDependenteIdLogado()).thenReturn(1L);
        when(dependenteRepository.buscarTelefonesEmergencia(1L)).thenReturn(List.of(proj));

        List<TelefoneResponseDTO> telefones = dependenteService.listarTelefonesEmergencia();

        assertEquals(1, telefones.size());
        assertEquals("Ana", telefones.get(0).getNome());
        assertEquals("filha", telefones.get(0).getVinculo());
    }

    // -------------------------------------------------------------------------
    // DELETAR
    // -------------------------------------------------------------------------

    @Test
    void deveDeletarContaLogada() {
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        when(usuarioLogadoService.getDependenteLogado()).thenReturn(dep);

        dependenteService.deletarContaLogada();

        verify(dependenteRepository).delete(dep);
    }

    @Test
    void deveDeletarPorId() {
        Dependente dep = criarDependente(
                1L, "Helena", "Silva", "helena@exemplo.com", null, EstagioAlzheimer.INICIAL
        );
        when(dependenteRepository.findById(1L)).thenReturn(Optional.of(dep));

        dependenteService.deletar(1L);

        verify(dependenteRepository).delete(dep);
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Dependente criarDependente(Long id,
                                       String nome,
                                       String sobrenome,
                                       String email,
                                       Medico medico,
                                       EstagioAlzheimer estagioAlzheimer) {
        Dependente d = new Dependente();
        d.setId(id);
        d.setNome(nome);
        d.setSobrenome(sobrenome);
        d.setEmail(email);
        d.setMedico(medico);
        d.setEstagioAlzheimer(estagioAlzheimer);
        return d;
    }

    private Medico criarMedico(Long id, String nome, String sobrenome) {
        Medico m = new Medico();
        m.setId(id);
        m.setNome(nome);
        m.setSobrenome(sobrenome);
        m.setEmail("medico@exemplo.com");
        return m;
    }

    private Endereco criarEndereco(Long id,
                                   String titulo,
                                   String logradouro,
                                   Integer numero,
                                   String complemento,
                                   String bairro,
                                   String cidade,
                                   String estado,
                                   String cep,
                                   boolean principal,
                                   Dependente dependente) {
        Endereco endereco = new Endereco();
        endereco.setId(id);
        endereco.setTitulo(titulo);
        endereco.setLogradouro(logradouro);
        endereco.setNumero(numero);
        endereco.setComplemento(complemento);
        endereco.setBairro(bairro);
        endereco.setCidade(cidade);
        endereco.setEstado(estado);
        endereco.setCep(cep);
        endereco.setPrincipal(principal);
        endereco.setDependente(dependente);
        return endereco;
    }

    private EnderecoDTO criarEnderecoDTO(String titulo,
                                         String logradouro,
                                         Integer numero,
                                         String complemento,
                                         String bairro,
                                         String cidade,
                                         String estado,
                                         String cep,
                                         String foto) {
        EnderecoDTO dto = new EnderecoDTO();
        dto.setTitulo(titulo);
        dto.setLogradouro(logradouro);
        dto.setNumero(numero);
        dto.setComplemento(complemento);
        dto.setBairro(bairro);
        dto.setCidade(cidade);
        dto.setEstado(estado);
        dto.setCep(cep);
        dto.setFoto(foto);
        return dto;
    }

    private EnderecoResponseDTO criarEnderecoResponseDTO(Long id,
                                                         String titulo,
                                                         String logradouro,
                                                         Integer numero,
                                                         String complemento,
                                                         String bairro,
                                                         String cidade,
                                                         String estado,
                                                         String cep,
                                                         String foto,
                                                         boolean principal) {
        EnderecoResponseDTO dto = new EnderecoResponseDTO();
        dto.setId(id);
        dto.setTitulo(titulo);
        dto.setLogradouro(logradouro);
        dto.setNumero(numero);
        dto.setComplemento(complemento);
        dto.setBairro(bairro);
        dto.setCidade(cidade);
        dto.setEstado(estado);
        dto.setCep(cep);
        dto.setFoto(foto);
        dto.setPrincipal(principal);
        return dto;
    }
}