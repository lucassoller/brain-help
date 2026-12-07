package com.brain.help.service;

import com.brain.help.dto.vinculo.VinculoDTO;
import com.brain.help.dto.vinculo.VinculoResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Vinculo;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.VinculoRepository;
import com.brain.help.security.UsuarioLogadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VinculoService {

	private static final int LIMITE_CONTATOS_EMERGENCIA = 2;

	private final VinculoRepository vinculoRepository;
	private final UsuarioLogadoService usuarioLogadoService;

	@Transactional
	public VinculoResponseDTO cadastrar(VinculoDTO dto) {
		Dependente dependenteLogado = usuarioLogadoService.getDependenteLogado();

		validarLimiteContatoEmergencia(dependenteLogado.getId(), dto.isContatoEmergencia(), false);

		Vinculo entity = toEntity(dto, dependenteLogado);
		Vinculo salvo = vinculoRepository.save(entity);

		return toDTO(salvo);
	}

	@Transactional(readOnly = true)
	public List<VinculoResponseDTO> buscarVinculosDoLogado() {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return vinculoRepository.findByDependenteIdOrderByContatoEmergenciaDescNomeAsc(dependenteId)
				.stream()
				.map(this::toDTO)
				.toList();
	}

	@Transactional(readOnly = true)
	public VinculoResponseDTO buscarPorId(Long id) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		Vinculo entity = buscarVinculoDoDependente(id, dependenteId);
		return toDTO(entity);
	}

	@Transactional(readOnly = true)
	public List<VinculoResponseDTO> buscarPorNome(String nome) {
		if (nome == null || nome.isBlank()) {
			return buscarVinculosDoLogado();
		}

		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return vinculoRepository.buscarPorDependenteENome(dependenteId, nome.trim())
				.stream()
				.map(this::toDTO)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<VinculoResponseDTO> buscarPorTipoVinculo(String vinculo) {
		if (vinculo == null || vinculo.isBlank()) {
			return buscarVinculosDoLogado();
		}

		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return vinculoRepository
				.findByDependenteIdAndVinculoContainingIgnoreCaseOrderByContatoEmergenciaDescNomeAsc(dependenteId, vinculo.trim())
				.stream()
				.map(this::toDTO)
				.toList();
	}

	@Transactional
	public VinculoResponseDTO editar(Long id, VinculoDTO dto) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		Vinculo entity = buscarVinculoDoDependente(id, dependenteId);

		validarLimiteContatoEmergencia(dependenteId, dto.isContatoEmergencia(), entity.isContatoEmergencia());

		preencherDadosBasicos(entity, dto);

		Vinculo atualizado = vinculoRepository.save(entity);
		return toDTO(atualizado);
	}

	@Transactional
	public void deletar(Long id) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		Vinculo entity = buscarVinculoDoDependente(id, dependenteId);
		vinculoRepository.delete(entity);
	}

	private void validarLimiteContatoEmergencia(Long dependenteId, boolean novoStatus, boolean statusAtual) {
		if (novoStatus && !statusAtual
				&& vinculoRepository.countByDependenteIdAndContatoEmergenciaTrue(dependenteId) >= LIMITE_CONTATOS_EMERGENCIA) {
			throw new BusinessException("Você pode ter no máximo " + LIMITE_CONTATOS_EMERGENCIA + " contatos de emergência");
		}
	}

	private Vinculo buscarVinculoDoDependente(Long vinculoId, Long dependenteId) {
		return vinculoRepository.findByIdAndDependenteId(vinculoId, dependenteId)
				.orElseThrow(() -> new NotFoundException("Vínculo não encontrado"));
	}

	private void preencherDadosBasicos(Vinculo entity, VinculoDTO dto) {
		entity.setNome(dto.getNome());
		entity.setSobrenome(dto.getSobrenome());
		entity.setTelefone(dto.getTelefone());
		entity.setDataNascimento(dto.getDataNascimento());
		entity.setContatoEmergencia(dto.isContatoEmergencia());
		entity.setVinculo(dto.getVinculo());
		entity.setSexo(dto.getSexo());
		entity.setLembrancas(dto.getLembrancas());

		if (dto.getFoto() != null) {
			entity.setFoto(dto.getFoto().isBlank() ? null : dto.getFoto());
		}
	}

	private Vinculo toEntity(VinculoDTO dto, Dependente dependente) {
		Vinculo entity = new Vinculo();
		preencherDadosBasicos(entity, dto);
		entity.setDependente(dependente);
		return entity;
	}

	private VinculoResponseDTO toDTO(Vinculo entity) {
		VinculoResponseDTO dto = new VinculoResponseDTO();

		dto.setId(entity.getId());
		dto.setNome(entity.getNome());
		dto.setSobrenome(entity.getSobrenome());
		dto.setTelefone(entity.getTelefone());
		dto.setVinculo(entity.getVinculo());
		dto.setDataNascimento(entity.getDataNascimento());
		dto.setContatoEmergencia(entity.isContatoEmergencia());
		dto.setSexo(entity.getSexo());
		dto.setLembrancas(entity.getLembrancas());
		dto.setFoto(entity.getFoto());
		return dto;
	}
}