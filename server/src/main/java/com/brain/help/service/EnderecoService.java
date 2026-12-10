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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnderecoService {

	private final EnderecoRepository enderecoRepository;
	private final UsuarioLogadoService usuarioLogadoService;
	private final EnderecoMapper enderecoMapper;

	@Transactional
	public EnderecoResponseDTO cadastrar(EnderecoDTO dto) throws Exception {
		Dependente dependenteLogado = usuarioLogadoService.getDependenteLogado();

		Endereco entity = enderecoMapper.toEntity(dto, dependenteLogado);
		entity.setPrincipal(false);

		return enderecoMapper.toDTO(enderecoRepository.save(entity));
	}

	@Transactional(readOnly = true)
	public List<EnderecoResponseDTO> buscarTodosDoLogado() {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return enderecoRepository.findByDependenteIdOrderByPrincipalDescTituloAsc(dependenteId)
				.stream()
				.map(enderecoMapper::toDTO)
				.toList();
	}

	@Transactional(readOnly = true)
	public EnderecoResponseDTO buscarDoLogodaPorId(Long id) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return enderecoMapper.toDTO(buscarEnderecoDoDependente(id, dependenteId));
	}

	@Transactional(readOnly = true)
	public List<EnderecoResponseDTO> buscarPorTitulo(String termo) {
		if (termo == null || termo.isBlank()) {
			return buscarTodosDoLogado();
		}

		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return enderecoRepository.buscarPorDependenteETitulo(dependenteId, termo.trim())
				.stream()
				.map(enderecoMapper::toDTO)
				.toList();
	}

	@Transactional
	public EnderecoResponseDTO editarDoLogado(Long id, EnderecoDTO dto) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		Endereco entity = buscarEnderecoDoDependente(id, dependenteId);

		enderecoMapper.atualizarEntity(entity, dto);

		if (entity.isPrincipal() && (entity.getTitulo() == null || entity.getTitulo().isBlank())) {
			entity.setTitulo("Meu endereço");
		}

		return enderecoMapper.toDTO(enderecoRepository.save(entity));
	}

	@Transactional
	public void deletarDoLogado(Long id) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		Endereco entity = buscarEnderecoDoDependente(id, dependenteId);

		if (entity.isPrincipal()) {
			throw new BusinessException("Não é possível excluir o endereço principal");
		}

		enderecoRepository.delete(entity);
	}

	private Endereco buscarEnderecoDoDependente(Long enderecoId, Long dependenteId) {
		return enderecoRepository.findByIdAndDependenteId(enderecoId, dependenteId)
				.orElseThrow(() -> new NotFoundException("Endereço não encontrado"));
	}
}