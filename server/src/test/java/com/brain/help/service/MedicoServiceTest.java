package com.brain.help.service;

import com.brain.help.dto.endereco.EnderecoConsultorioDTO;
import com.brain.help.dto.medico.MedicoDTO;
import com.brain.help.dto.medico.MedicoEdicaoDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.entity.EnderecoConsultorio;
import com.brain.help.entity.Medico;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.ConflictException;
import com.brain.help.mapper.EnderecoMapper;
import com.brain.help.repository.DependenteRepository;
import com.brain.help.repository.MedicoRepository;
import com.brain.help.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicoServiceTest {

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private EnderecoMapper enderecoMapper;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private DependenteRepository dependenteRepository;

    @InjectMocks
    private MedicoService medicoService;

    // -------------------------------------------------------------------------
    // CRIAR
    // -------------------------------------------------------------------------

    @Test
    void deveCriarMedicoComSucesso() {
        EnderecoConsultorioDTO consultorioDTO = criarConsultorioDTO();
        EnderecoConsultorio consultorioEntity = criarConsultorioEntity();
        EnderecoConsultorioDTO consultorioResponseDTO = criarConsultorioDTO();

        MedicoDTO dto = new MedicoDTO();
        dto.setNome("João");
        dto.setSobrenome("Souza");
        dto.setEmail("joao@exemplo.com");
        dto.setTelefone("51999990001");
        dto.setEspecializacao("Neurologia");
        dto.setSenha("123456");
        dto.setConfirmarSenha("123456");
        dto.setFoto("   ");
        dto.setEnderecoConsultorio(consultorioDTO);

        Medico salvo = criarMedico(1L, "João", "Souza", "joao@exemplo.com", "hash_123456", null, consultorioEntity);

        when(medicoRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(dependenteRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash_123456");
        when(enderecoMapper.toConsultorioEntity(consultorioDTO)).thenReturn(consultorioEntity);
        when(medicoRepository.save(any(Medico.class))).thenReturn(salvo);
        when(enderecoMapper.toConsultorioDTO(consultorioEntity)).thenReturn(consultorioResponseDTO);

        MedicoResponseDTO response = medicoService.criar(dto);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("João", response.getNome());
        assertEquals("joao@exemplo.com", response.getEmail());
        assertSame(consultorioResponseDTO, response.getEnderecoConsultorio());

        ArgumentCaptor<Medico> captor = ArgumentCaptor.forClass(Medico.class);
        verify(medicoRepository).save(captor.capture());
        assertEquals("hash_123456", captor.getValue().getSenha());
        assertNull(captor.getValue().getFoto());
        assertSame(consultorioEntity, captor.getValue().getEnderecoConsultorio());
    }

    @Test
    void deveCriarMedicoPreservandoFotoQuandoInformada() {
        MedicoDTO dto = new MedicoDTO();
        dto.setNome("Ana");
        dto.setSobrenome("Lima");
        dto.setEmail("ana@exemplo.com");
        dto.setSenha("123456");
        dto.setConfirmarSenha("123456");
        dto.setFoto("base64foto");

        Medico salvo = criarMedico(2L, "Ana", "Lima", "ana@exemplo.com", "hash", "base64foto", null);

        when(medicoRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(dependenteRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash");
        when(medicoRepository.save(any(Medico.class))).thenReturn(salvo);

        MedicoResponseDTO response = medicoService.criar(dto);

        assertEquals("base64foto", response.getFoto());

        ArgumentCaptor<Medico> captor = ArgumentCaptor.forClass(Medico.class);
        verify(medicoRepository).save(captor.capture());
        assertEquals("base64foto", captor.getValue().getFoto());
    }

    @Test
    void deveLancarExcecaoAoCriarComSenhaEmBranco() {
        MedicoDTO dto = new MedicoDTO();
        dto.setSenha("   ");

        BusinessException ex = assertThrows(BusinessException.class, () -> medicoService.criar(dto));
        assertEquals("A senha é obrigatória no cadastro", ex.getMessage());
        verifyNoInteractions(medicoRepository, dependenteRepository);
    }

    @Test
    void deveLancarExcecaoAoCriarComSenhasDiferentes() {
        MedicoDTO dto = new MedicoDTO();
        dto.setSenha("123456");
        dto.setConfirmarSenha("654321");

        BusinessException ex = assertThrows(BusinessException.class, () -> medicoService.criar(dto));
        assertEquals("As senhas não coincidem", ex.getMessage());
        verifyNoInteractions(medicoRepository, dependenteRepository);
    }

    @Test
    void deveLancarConflictAoCriarQuandoEmailExisteEmMedico() {
        MedicoDTO dto = new MedicoDTO();
        dto.setEmail("jaexiste@exemplo.com");
        dto.setSenha("123456");
        dto.setConfirmarSenha("123456");

        when(medicoRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> medicoService.criar(dto));
        assertEquals("Email já cadastrado", ex.getMessage());
        verify(medicoRepository, never()).save(any());
    }

    @Test
    void deveLancarConflictAoCriarQuandoEmailExisteEmDependente() {
        MedicoDTO dto = new MedicoDTO();
        dto.setEmail("dependente@exemplo.com");
        dto.setSenha("123456");
        dto.setConfirmarSenha("123456");

        when(medicoRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(dependenteRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class, () -> medicoService.criar(dto));
        assertEquals("Email já cadastrado", ex.getMessage());
        verify(medicoRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // BUSCA DE PERFIL E TO_DTO
    // -------------------------------------------------------------------------

    @Test
    void deveBuscarPerfilLogado() {
        Medico medico = criarMedico(1L, "João", "Souza", "joao@exemplo.com", "hash", "foto", null);
        when(usuarioLogadoService.getMedicoLogado()).thenReturn(medico);

        MedicoResponseDTO response = medicoService.buscarPerfilLogado();

        assertEquals(1L, response.getId());
        assertEquals("João", response.getNome());
        assertEquals("foto", response.getFoto());
    }

    @Test
    void deveRetornarNullQuandoToDtoReceberEntityNula() {
        assertNull(medicoService.toDTO(null));
    }

    // -------------------------------------------------------------------------
    // ATUALIZAÇÃO DE PERFIL E SENHA
    // -------------------------------------------------------------------------

    @Test
    void deveAtualizarPerfilLogadoComConsultorioEFoto() {
        Medico entity = criarMedico(1L, "Antigo", "Nome", "joao@exemplo.com", "hash", "foto_antiga", null);
        EnderecoConsultorioDTO consultorioDTO = criarConsultorioDTO();
        EnderecoConsultorio consultorioEntity = criarConsultorioEntity();

        MedicoEdicaoDTO dto = new MedicoEdicaoDTO();
        dto.setNome("João");
        dto.setSobrenome("Silva");
        dto.setTelefone("51988887777");
        dto.setEspecializacao("Geriatria");
        dto.setEnderecoConsultorio(consultorioDTO);
        dto.setFoto("foto_nova");

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);
        when(enderecoMapper.toConsultorioEntity(consultorioDTO)).thenReturn(consultorioEntity);
        when(medicoRepository.save(entity)).thenReturn(entity);

        MedicoResponseDTO response = medicoService.atualizarPerfilLogado(dto);

        assertEquals("João", response.getNome());
        assertEquals("Silva", response.getSobrenome());
        assertEquals("51988887777", response.getTelefone());
        assertEquals("Geriatria", response.getEspecializacao());
        assertEquals("foto_nova", response.getFoto());
        assertSame(consultorioEntity, entity.getEnderecoConsultorio());
        verify(medicoRepository).save(entity);
    }

    @Test
    void deveLimparFotoAoAtualizarQuandoFotoForEmBranco() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash", "foto_antiga", null);
        MedicoEdicaoDTO dto = new MedicoEdicaoDTO();
        dto.setNome("João");
        dto.setSobrenome("Silva");
        dto.setFoto("   ");

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);
        when(medicoRepository.save(entity)).thenReturn(entity);

        MedicoResponseDTO response = medicoService.atualizarPerfilLogado(dto);

        assertNull(entity.getFoto());
        assertNull(response.getFoto());
        verify(enderecoMapper, never()).toConsultorioEntity(any());
    }

    @Test
    void deveAtualizarSenhaLogadoComSucesso() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash_atual", null, null);
        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmarSenha("novaSenha");

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);
        when(passwordEncoder.matches("senhaAtual", "hash_atual")).thenReturn(true);
        when(passwordEncoder.encode("novaSenha")).thenReturn("hash_nova");
        when(medicoRepository.save(entity)).thenReturn(entity);

        MedicoResponseDTO response = medicoService.atualizarSenhaLogado(dto);

        assertNotNull(response);
        assertEquals("hash_nova", entity.getSenha());
        verify(medicoRepository).save(entity);
    }

    @Test
    void deveLancarExcecaoQuandoSenhaAtualForInvalida() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash_atual", null, null);
        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("errada");
        dto.setNovaSenha("novaSenha");
        dto.setConfirmarSenha("novaSenha");

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);
        when(passwordEncoder.matches("errada", "hash_atual")).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> medicoService.atualizarSenhaLogado(dto));
        assertEquals("Senha atual inválida", ex.getMessage());
        verify(medicoRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoNovaSenhaEConfirmacaoNaoCoincidirem() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash_atual", null, null);
        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("senhaAtual");
        dto.setNovaSenha("novaSenha1");
        dto.setConfirmarSenha("novaSenha2");

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);
        when(passwordEncoder.matches("senhaAtual", "hash_atual")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> medicoService.atualizarSenhaLogado(dto));
        assertEquals("As senhas não coincidem", ex.getMessage());
        verify(medicoRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoNovaSenhaForIgualAAtual() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash_atual", null, null);
        MudancaSenhaDTO dto = new MudancaSenhaDTO();
        dto.setSenhaAtual("mesmaSenha");
        dto.setNovaSenha("mesmaSenha");
        dto.setConfirmarSenha("mesmaSenha");

        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);
        when(passwordEncoder.matches("mesmaSenha", "hash_atual")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> medicoService.atualizarSenhaLogado(dto));
        assertEquals("A nova senha deve ser diferente da senha atual", ex.getMessage());
        verify(medicoRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // DELETAR
    // -------------------------------------------------------------------------

    @Test
    void deveDeletarContaLogada() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash", null, null);
        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);

        medicoService.deletarContaLogada();

        verify(medicoRepository).delete(entity);
    }

    @Test
    void deveDeletarProprioPerfilPorId() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash", null, null);
        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);

        medicoService.deletar(1L);

        verify(medicoRepository).delete(entity);
    }

    @Test
    void deveLancarExcecaoAoTentarDeletarPerfilDeOutroMedico() {
        Medico entity = criarMedico(1L, "João", "Silva", "joao@exemplo.com", "hash", null, null);
        when(usuarioLogadoService.getMedicoLogado()).thenReturn(entity);

        BusinessException ex = assertThrows(BusinessException.class, () -> medicoService.deletar(99L));
        assertEquals("Você não tem permissão para excluir o perfil de outro médico", ex.getMessage());
        verify(medicoRepository, never()).delete(any());
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private Medico criarMedico(Long id,
                               String nome,
                               String sobrenome,
                               String email,
                               String senha,
                               String foto,
                               EnderecoConsultorio consultorio) {
        Medico m = new Medico();
        m.setId(id);
        m.setNome(nome);
        m.setSobrenome(sobrenome);
        m.setEmail(email);
        m.setSenha(senha);
        m.setFoto(foto);
        m.setEnderecoConsultorio(consultorio);
        return m;
    }

    private EnderecoConsultorioDTO criarConsultorioDTO() {
        EnderecoConsultorioDTO dto = new EnderecoConsultorioDTO();
        dto.setLogradouro("Av. Borges de Medeiros");
        dto.setNumero(500);
        dto.setBairro("Centro");
        dto.setCidade("Porto Alegre");
        dto.setEstado("RS");
        dto.setCep("90020-022");
        return dto;
    }

    private EnderecoConsultorio criarConsultorioEntity() {
        EnderecoConsultorio entity = new EnderecoConsultorio();
        entity.setLogradouro("Av. Borges de Medeiros");
        entity.setNumero(500);
        entity.setBairro("Centro");
        entity.setCidade("Porto Alegre");
        entity.setEstado("RS");
        entity.setCep("90020-022");
        return entity;
    }
}