package com.brain.help.service;

import com.brain.help.dto.TelefoneResponseDTO;
import com.brain.help.dto.dependente.DependenteCardResponseDTO;
import com.brain.help.dto.dependente.DependenteDTO;
import com.brain.help.dto.dependente.DependenteEdicaoDTO;
import com.brain.help.dto.dependente.DependenteResponseDTO;
import com.brain.help.dto.endereco.EnderecoDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Endereco;
import com.brain.help.entity.Medico;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.ConflictException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.mapper.EnderecoMapper;
import com.brain.help.repository.DependenteRepository;
import com.brain.help.repository.EnderecoRepository;
import com.brain.help.repository.MedicoRepository;
import com.brain.help.security.UsuarioLogadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class DependenteService {

    private final DependenteRepository dependenteRepository;
    private final EnderecoRepository enderecoRepository;
    private final EnderecoMapper enderecoMapper;
    private final UsuarioLogadoService usuarioLogadoService;
    private final PasswordEncoder passwordEncoder;
    private final MedicoRepository medicoRepository;

    @Transactional
    public DependenteResponseDTO criar(DependenteDTO dto) {
        if (dto.getSenha() == null || dto.getSenha().isBlank()) {
            throw new BusinessException("A senha é obrigatória no cadastro");
        }

        validarSenhas(dto);
        validarDuplicidadeCreate(dto);

        Dependente salvo = dependenteRepository.save(toEntity(dto));
        atualizarOuCriarEnderecoPrincipal(salvo, dto.getEnderecoDTO());

        return toDTO(salvo);
    }

    @Transactional(readOnly = true)
    public List<DependenteResponseDTO> buscarTodos() {
        return dependenteRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public DependenteResponseDTO buscarPerfilLogado() {
        return toDTO(usuarioLogadoService.getDependenteLogado());
    }

    @Transactional(readOnly = true)
    public DependenteResponseDTO buscarVinculadoPorId(Long id) {
        Medico medicoLogado = usuarioLogadoService.getMedicoLogado();
        Dependente entity = dependenteRepository.findByIdAndMedicoId(id, medicoLogado.getId());
        return toDTO(entity);
    }

    @Transactional(readOnly = true)
    public DependenteResponseDTO buscarPorId(Long id) {
        Dependente entity = buscarDependentePorId(id);
        return toDTO(entity);
    }

    @Transactional(readOnly = true)
    public DependenteResponseDTO buscarPorEmail(String email) {
        Dependente entity = dependenteRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Dependente não encontrado com o e-mail: " + email));
        return toDTO(entity);
    }

    @Transactional
    public DependenteResponseDTO atualizarPerfilLogado(DependenteEdicaoDTO dto){
        Dependente entity = usuarioLogadoService.getDependenteLogado();
        return executarAtualizacao(entity, dto);
    }

    @Transactional
    public DependenteResponseDTO atualizarPorId(Long id, DependenteEdicaoDTO dto){
        Dependente entity = buscarDependentePorId(id);
        return executarAtualizacao(entity, dto);
    }

    @Transactional
    public DependenteResponseDTO atualizarSenhaLogado(MudancaSenhaDTO dto) {
        Dependente entity = usuarioLogadoService.getDependenteLogado();
        return executarAtualizacaoSenhaLogado(entity, dto);
    }

    @Transactional
    public void vincularAoMedicoLogado(Long dependenteId) {
        Medico medicoLogado = usuarioLogadoService.getMedicoLogado();
        Dependente dependente = buscarDependentePorId(dependenteId);

        if (dependente.getMedico() != null) {
            if (Objects.equals(dependente.getMedico().getId(), medicoLogado.getId())) {
                throw new BusinessException("Este dependente já está vinculado a você");
            }
            throw new ConflictException("Este dependente já está vinculado a outro médico");
        }

        dependente.setMedico(medicoLogado);
        dependenteRepository.save(dependente);
    }

    @Transactional
    public void desvincularAoMedicoLogado(Long dependenteId) {
        Medico medicoLogado = usuarioLogadoService.getMedicoLogado();
        Dependente dependente = buscarDependentePorId(dependenteId);

        if (dependente.getMedico() != null) {
            if (!Objects.equals(dependente.getMedico().getId(), medicoLogado.getId())) {
                throw new ConflictException("Este dependente está vinculado a outro médico");
            }
        }

        dependente.setMedico(null);
        dependenteRepository.save(dependente);
    }

    @Transactional(readOnly = true)
    public MedicoResponseDTO buscarMeuMedico() {
        Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
        Dependente dependenteLogado = dependenteRepository.buscarComMedicoPorId(dependenteId)
                .orElseThrow(() -> new NotFoundException("Dependente não encontrado"));

        Medico medico = dependenteLogado.getMedico();
        if (medico == null) {
            return null;
        }

        MedicoResponseDTO dto = new MedicoResponseDTO();
        dto.setId(medico.getId());
        dto.setNome(medico.getNome());
        dto.setSobrenome(medico.getSobrenome());
        dto.setEmail(medico.getEmail());
        dto.setTelefone(medico.getTelefone());
        dto.setEspecializacao(medico.getEspecializacao());
        dto.setFoto(medico.getFoto());
        dto.setEnderecoConsultorio(enderecoMapper.toConsultorioDTO(medico.getEnderecoConsultorio()));

        return dto;
    }

    @Transactional(readOnly = true)
    public Page<DependenteCardResponseDTO> buscarDisponiveis(Pageable pageable) {
        return dependenteRepository.buscarDisponiveis(pageable)
                .map(this::toShortDTO);
    }

    @Transactional(readOnly = true)
    public Page<DependenteCardResponseDTO> buscarDisponiveisPorNomeOuEmail(String termo, Pageable pageable) {
        if (termo == null || termo.trim().length() < 2) {
            throw new BusinessException("Informe pelo menos 2 caracteres para a busca");
        }

        return dependenteRepository.buscarDisponiveisPorNomeOuEmail(termo.trim(), pageable)
                .map(this::toShortDTO);
    }

    @Transactional(readOnly = true)
    public Page<DependenteCardResponseDTO> buscarVinculados(Pageable pageable) {
        Medico medicoLogado = usuarioLogadoService.getMedicoLogado();
        return dependenteRepository.findByMedicoId(medicoLogado.getId(), pageable)
                .map(this::toShortDTO);
    }

    @Transactional(readOnly = true)
    public Page<DependenteCardResponseDTO> buscarVinculadosPorNomeOuEmail(String termo, Pageable pageable) {
        Medico medicoLogado = usuarioLogadoService.getMedicoLogado();
        if (termo == null || termo.trim().length() < 2) {
            throw new BusinessException("Informe pelo menos 2 caracteres para a busca");
        }

        return dependenteRepository.buscarVinculadosPorNomeOuEmail(medicoLogado.getId(), termo.trim(), pageable)
                .map(this::toShortDTO);
    }

    @Transactional(readOnly = true)
    public List<TelefoneResponseDTO> listarTelefonesEmergencia() {
        Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
        return dependenteRepository.buscarTelefonesEmergencia(dependenteId)
                .stream()
                .map(p -> {
                    TelefoneResponseDTO dto = new TelefoneResponseDTO();
                    dto.setNome(p.getNome());
                    dto.setSobrenome(p.getSobrenome());
                    dto.setTelefone(p.getTelefone());
                    dto.setVinculo(p.getVinculo());
                    return dto;
                })
                .toList();
    }

    @Transactional
    public void deletarContaLogada() {
        Dependente entity = usuarioLogadoService.getDependenteLogado();
        dependenteRepository.delete(entity);
    }

    @Transactional
    public void deletar(Long id) {
        Dependente entity = buscarDependentePorId(id);
        dependenteRepository.delete(entity);
    }

    private DependenteResponseDTO executarAtualizacao(Dependente entity, DependenteEdicaoDTO dto) {
        entity.setNome(dto.getNome());
        entity.setSobrenome(dto.getSobrenome());
        entity.setTelefone(dto.getTelefone());
        entity.setDataNascimento(dto.getDataNascimento());
        entity.setDataDiagnostico(dto.getDataDiagnostico());
        entity.setSexo(dto.getSexo());
        entity.setEstagioAlzheimer(dto.getEstagioAlzheimer());
        entity.setChaveSeguranca(dto.getChaveSeguranca());

        if (dto.getFoto() != null) {
            entity.setFoto(dto.getFoto().isBlank() ? null : dto.getFoto());
        }

        Dependente atualizado = dependenteRepository.save(entity);
        atualizarOuCriarEnderecoPrincipal(atualizado, dto.getEnderecoDTO());

        return toDTO(atualizado);
    }

    private void atualizarOuCriarEnderecoPrincipal(Dependente dependente, EnderecoDTO enderecoDTO) {
        if (enderecoDTO == null) {
            return;
        }

        Endereco endereco = enderecoRepository.findByDependenteIdAndPrincipalTrue(dependente.getId())
                .orElseGet(Endereco::new);

        enderecoMapper.atualizarEntity(endereco, enderecoDTO);
        endereco.setDependente(dependente);
        endereco.setPrincipal(true);

        if (endereco.getTitulo() == null || endereco.getTitulo().isBlank()) {
            endereco.setTitulo("Meu endereço");
        }

        enderecoRepository.save(endereco);
    }

    private DependenteResponseDTO executarAtualizacaoSenhaLogado(Dependente entity, MudancaSenhaDTO dto) {
        validarSenhas(dto, entity.getSenhaHash());
        entity.setSenhaHash(passwordEncoder.encode(dto.getNovaSenha()));
        Dependente atualizado = dependenteRepository.save(entity);
        return toDTO(atualizado);
    }

    private void validarSenhas(DependenteDTO dto) {
        if (!Objects.equals(dto.getSenha(), dto.getConfirmarSenha())) {
            throw new BusinessException("As senhas não coincidem");
        }
    }

    private void validarSenhas(MudancaSenhaDTO dto, String senhaHash) {
        if (!passwordEncoder.matches(dto.getSenhaAtual(), senhaHash)) {
            throw new BusinessException("Senha atual inválida");
        }

        if (!Objects.equals(dto.getNovaSenha(), dto.getConfirmarSenha())) {
            throw new BusinessException("As senhas não coincidem");
        }

        if (Objects.equals(dto.getSenhaAtual(), dto.getNovaSenha())) {
            throw new BusinessException("A nova senha deve ser diferente da senha atual");
        }
    }

    private void validarDuplicidadeCreate(DependenteDTO dto) {
        if (dependenteRepository.existsByEmail(dto.getEmail()) || medicoRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email já cadastrado");
        }
    }

    private Dependente buscarDependentePorId(Long id) {
        return dependenteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Dependente não encontrado"));
    }

    private Dependente toEntity(DependenteDTO dto) {
        Dependente entity = new Dependente();

        entity.setNome(dto.getNome());
        entity.setSobrenome(dto.getSobrenome());
        entity.setEmail(dto.getEmail());
        entity.setTelefone(dto.getTelefone());
        entity.setSenhaHash(passwordEncoder.encode(dto.getSenha()));
        entity.setDataNascimento(dto.getDataNascimento());
        entity.setDataDiagnostico(dto.getDataDiagnostico());
        entity.setSexo(dto.getSexo());
        entity.setEstagioAlzheimer(dto.getEstagioAlzheimer());
        entity.setChaveSeguranca(dto.getChaveSeguranca());

        if (dto.getFoto() != null) {
            entity.setFoto(dto.getFoto().isBlank() ? null : dto.getFoto());
        }

        return entity;
    }

    private DependenteResponseDTO toDTO(Dependente entity) {
        DependenteResponseDTO dto = new DependenteResponseDTO();

        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setSobrenome(entity.getSobrenome());
        dto.setEmail(entity.getEmail());
        dto.setTelefone(entity.getTelefone());
        dto.setDataNascimento(entity.getDataNascimento());
        dto.setDataDiagnostico(entity.getDataDiagnostico());
        dto.setSexo(entity.getSexo());
        dto.setEstagioAlzheimer(entity.getEstagioAlzheimer());
        dto.setFoto(entity.getFoto());

        if (entity.getId() != null) {
            enderecoRepository.findByDependenteIdAndPrincipalTrue(entity.getId())
                    .ifPresent(end -> dto.setEndereco(enderecoMapper.toDTO(end)));
        }

        return dto;
    }

    private DependenteCardResponseDTO toShortDTO(Dependente entity) {
        DependenteCardResponseDTO dto = new DependenteCardResponseDTO();

        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setSobrenome(entity.getSobrenome());
        dto.setEmail(entity.getEmail());
        dto.setTelefone(entity.getTelefone());
        dto.setDataNascimento(entity.getDataNascimento());
        dto.setSexo(entity.getSexo());
        dto.setEstagioAlzheimer(entity.getEstagioAlzheimer());
        dto.setFoto(entity.getFoto());

        return dto;
    }
}