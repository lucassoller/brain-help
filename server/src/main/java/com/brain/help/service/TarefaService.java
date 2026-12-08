package com.brain.help.service;

import com.brain.help.dto.tarefa.TarefaDTO;
import com.brain.help.dto.tarefa.TarefaResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Tarefa;
import com.brain.help.enums.StatusTarefa;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.TarefaRepository;
import com.brain.help.security.UsuarioLogadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TarefaService {

	private final TarefaRepository tarefaRepository;
	private final UsuarioLogadoService usuarioLogadoService;

	@Transactional
	public TarefaResponseDTO cadastrar(TarefaDTO dto) {
		Dependente dependenteLogado = usuarioLogadoService.getDependenteLogado();
		Tarefa entity = toEntity(dto, dependenteLogado);
		Tarefa salva = tarefaRepository.save(entity);
		return toDTO(salva);
	}

	@Transactional(readOnly = true)
	public List<TarefaResponseDTO> buscarTodosDoLogado() {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return tarefaRepository.findByDependenteIdOrderByDataCriacaoDesc(dependenteId)
				.stream()
				.map(this::toDTO)
				.toList();
	}

	@Transactional(readOnly = true)
	public TarefaResponseDTO buscarPorId(Long id) {
		Tarefa entity = buscarTarefaDoDependente(id);
		return toDTO(entity);
	}

	@Transactional
	public TarefaResponseDTO editar(Long id, TarefaDTO dto) {
		Tarefa entity = buscarTarefaDoDependente(id);
		if (entity.getStatusTarefa() == StatusTarefa.CONCLUIDA) {
			throw new BusinessException("Reabra a tarefa antes de editá-la");
		}
		entity.setTarefa(dto.getTarefa());
		entity.setDataPrevista(dto.getDataPrevista());
		entity.setDescricao(dto.getDescricao());

		Tarefa atualizada = tarefaRepository.save(entity);
		return toDTO(atualizada);
	}

	@Transactional
	public TarefaResponseDTO finalizar(Long id) {
		Tarefa entity = buscarTarefaDoDependente(id);

		if (entity.getStatusTarefa() == StatusTarefa.CONCLUIDA) {
			throw new BusinessException("Esta tarefa já foi finalizada");
		}

		entity.setStatusTarefa(StatusTarefa.CONCLUIDA);
		entity.setDataFinalizacao(LocalDateTime.now());

		Tarefa finalizada = tarefaRepository.save(entity);
		return toDTO(finalizada);
	}

	@Transactional
	public TarefaResponseDTO reabrir(Long id) {
		Tarefa entity = buscarTarefaDoDependente(id);

		if (entity.getStatusTarefa() == StatusTarefa.NAO_CONCLUIDA) {
			throw new BusinessException("Esta tarefa não foi finalizada");
		}

		entity.setStatusTarefa(StatusTarefa.NAO_CONCLUIDA);
		entity.setDataFinalizacao(null);

		Tarefa finalizada = tarefaRepository.save(entity);
		return toDTO(finalizada);
	}

	@Transactional
	public void deletar(Long id) {
		Tarefa entity = buscarTarefaDoDependente(id);
		tarefaRepository.delete(entity);
	}

	private Tarefa buscarTarefaDoDependente(Long tarefaId) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return tarefaRepository.findByIdAndDependenteId(tarefaId, dependenteId)
				.orElseThrow(() -> new NotFoundException("Tarefa não encontrada"));
	}

	private Tarefa toEntity(TarefaDTO dto, Dependente dependente) {
		Tarefa entity = new Tarefa();
		entity.setTarefa(dto.getTarefa());
		entity.setDescricao(dto.getDescricao());
		entity.setDataPrevista(dto.getDataPrevista());
		entity.setDataCriacao(LocalDateTime.now());
		entity.setStatusTarefa(StatusTarefa.NAO_CONCLUIDA);
		entity.setDependente(dependente);
		return entity;
	}

	private TarefaResponseDTO toDTO(Tarefa entity) {
		TarefaResponseDTO dto = new TarefaResponseDTO();
		dto.setId(entity.getId());
		dto.setTarefa(entity.getTarefa());
		dto.setDescricao(entity.getDescricao());
		dto.setDataCriacao(entity.getDataCriacao());
		dto.setDataPrevista(entity.getDataPrevista());
		dto.setDataFinalizacao(entity.getDataFinalizacao());
		dto.setStatusTarefa(entity.getStatusTarefa());
		return dto;
	}
}