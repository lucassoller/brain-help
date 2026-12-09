package com.brain.help.service;

import com.brain.help.dto.medicamento.MedicamentoDTO;
import com.brain.help.dto.medicamento.MedicamentoResponseDTO;
import com.brain.help.entity.Dependente;
import com.brain.help.entity.Medicamento;
import com.brain.help.enums.StatusMedicamento;
import com.brain.help.exception.BusinessException;
import com.brain.help.exception.NotFoundException;
import com.brain.help.repository.MedicamentoRepository;
import com.brain.help.security.UsuarioLogadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicamentoService {

	private final MedicamentoRepository medicamentoRepository;
	private final UsuarioLogadoService usuarioLogadoService;

	@Transactional
	public MedicamentoResponseDTO cadastrar(MedicamentoDTO dto) throws Exception {
		validarEPrepararDatas(dto);
		Dependente dependenteLogado = usuarioLogadoService.getDependenteLogado();
		Medicamento entity = toEntity(dto, dependenteLogado);
		Medicamento salvo = medicamentoRepository.save(entity);
		return toDTO(salvo);
	}

	@Transactional
	public List<MedicamentoResponseDTO> buscarTodosDoLogado() {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return medicamentoRepository.findByDependenteIdOrderByNomeMedicamentoAsc(dependenteId)
				.stream()
				.map(this::sincronizarESerializar)
				.toList();
	}

	@Transactional
	public MedicamentoResponseDTO buscarPorId(Long id) {
		Medicamento entity = buscarMedicamentoDoDependente(id);
		return sincronizarESerializar(entity);
	}

	@Transactional
	public List<MedicamentoResponseDTO> buscarPorNome(String termo) {
		if (termo == null || termo.isBlank()) {
			return buscarTodosDoLogado();
		}

		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return medicamentoRepository.buscarPorDependenteENome(dependenteId, termo.trim())
				.stream()
				.map(this::sincronizarESerializar)
				.toList();
	}

	@Transactional
	public MedicamentoResponseDTO editar(Long id, MedicamentoDTO dto) throws Exception {
		validarEPrepararDatas(dto);
		Medicamento entity = buscarMedicamentoDoDependente(id);

		entity.setNomeMedicamento(dto.getNomeMedicamento());
		entity.setFuncao(dto.getFuncao());
		entity.setContraIndicacoes(dto.getContraIndicacoes());
		entity.setEfeitosColaterais(dto.getEfeitosColaterais());
		entity.setQuantidade(dto.getQuantidade());
		entity.setMedida(dto.getMedida());
		entity.setDataHoraInicial(dto.getDataHoraInicial());
		entity.setDataHoraFinal(dto.getDataHoraFinal());
		entity.setFrequencia(dto.getFrequencia());
		entity.setStatusMedicamento(calcularStatus(dto.getDataHoraFinal()));

		if (dto.getFoto() != null && !dto.getFoto().isBlank()) {
			entity.setFoto(dto.getFoto());
		}

		Medicamento atualizado = medicamentoRepository.save(entity);
		return toDTO(atualizado);
	}

	@Transactional
	public void deletar(Long id) {
		Medicamento entity = buscarMedicamentoDoDependente(id);
		medicamentoRepository.delete(entity);
	}

	@Transactional
	@Scheduled(fixedDelay = 60_000)
	public void encerrarMedicamentosVencidosEmSegundoPlano() {
		medicamentoRepository.encerrarMedicamentosVencidos(
				StatusMedicamento.EM_ANDAMENTO,
				StatusMedicamento.ENCERRADO,
				LocalDateTime.now()
		);
	}

	private Medicamento buscarMedicamentoDoDependente(Long medicamentoId) {
		Long dependenteId = usuarioLogadoService.getDependenteIdLogado();
		return medicamentoRepository.findByIdAndDependenteId(medicamentoId, dependenteId)
				.orElseThrow(() -> new NotFoundException("Medicamento não encontrado"));
	}

	private void validarEPrepararDatas(MedicamentoDTO dto) {
		if (dto.getDataHoraInicial() == null) {
			throw new BusinessException("A data e hora inicial são obrigatórias");
		}

		if (dto.getDataHoraFinal() == null) {
			dto.setDataHoraFinal(dto.getDataHoraInicial());
		}

		if (dto.getDataHoraFinal().isBefore(dto.getDataHoraInicial())) {
			throw new BusinessException("A data final não pode ser anterior à data inicial");
		}
	}

	private StatusMedicamento calcularStatus(LocalDateTime dataHoraFinal) {
		if (dataHoraFinal != null && dataHoraFinal.isBefore(LocalDateTime.now())) {
			return StatusMedicamento.ENCERRADO;
		}
		return StatusMedicamento.EM_ANDAMENTO;
	}

	private MedicamentoResponseDTO sincronizarESerializar(Medicamento entity) {
		StatusMedicamento statusCalculado = calcularStatus(entity.getDataHoraFinal());
		if (entity.getStatusMedicamento() != statusCalculado) {
			entity.setStatusMedicamento(statusCalculado);
			entity = medicamentoRepository.save(entity);
		}
		return toDTO(entity);
	}

	private Medicamento toEntity(MedicamentoDTO dto, Dependente dependente) {
		Medicamento entity = new Medicamento();

		entity.setNomeMedicamento(dto.getNomeMedicamento());
		entity.setFuncao(dto.getFuncao());
		entity.setContraIndicacoes(dto.getContraIndicacoes());
		entity.setEfeitosColaterais(dto.getEfeitosColaterais());
		entity.setQuantidade(dto.getQuantidade());
		entity.setMedida(dto.getMedida());
		entity.setDataHoraInicial(dto.getDataHoraInicial());
		entity.setDataHoraFinal(dto.getDataHoraFinal());
		entity.setFrequencia(dto.getFrequencia());
		entity.setStatusMedicamento(calcularStatus(dto.getDataHoraFinal()));
		entity.setDependente(dependente);

		if (dto.getFoto() != null && !dto.getFoto().isBlank()) {
			entity.setFoto(dto.getFoto());
		}

		return entity;
	}

	private MedicamentoResponseDTO toDTO(Medicamento entity) {
		MedicamentoResponseDTO dto = new MedicamentoResponseDTO();

		dto.setId(entity.getId());
		dto.setNomeMedicamento(entity.getNomeMedicamento());
		dto.setFuncao(entity.getFuncao());
		dto.setContraIndicacoes(entity.getContraIndicacoes());
		dto.setEfeitosColaterais(entity.getEfeitosColaterais());
		dto.setQuantidade(entity.getQuantidade());
		dto.setMedida(entity.getMedida());
		dto.setDataHoraInicial(entity.getDataHoraInicial());
		dto.setDataHoraFinal(entity.getDataHoraFinal());
		dto.setFrequencia(entity.getFrequencia());
		dto.setStatusMedicamento(entity.getStatusMedicamento());
		dto.setFoto(entity.getFoto());

		return dto;
	}
}