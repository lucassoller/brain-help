package com.brain.help.controller;

import com.brain.help.dto.desempenho.DesempenhoDTO;
import com.brain.help.dto.desempenho.DesempenhoResponseDTO;
import com.brain.help.service.DesempenhoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/desempenhos")
@RequiredArgsConstructor
public class DesempenhoController {

	private final DesempenhoService desempenhoService;

	@PreAuthorize("hasRole('DEPENDENTE')")
	@PostMapping("/cadastrar")
	public ResponseEntity<DesempenhoResponseDTO> cadastrar(@Valid @RequestBody DesempenhoDTO dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(desempenhoService.cadastrar(dto));
	}

	@PreAuthorize("hasRole('DEPENDENTE')")
	@GetMapping("/buscar/todos")
	public ResponseEntity<List<DesempenhoResponseDTO>> buscarTodos() {
		return ResponseEntity.ok(desempenhoService.buscarTodosDoLogado());
	}

	@PreAuthorize("hasRole('MEDICO')")
	@GetMapping("/buscar/dependente/{dependenteId}")
	public ResponseEntity<List<DesempenhoResponseDTO>> buscarPorDependente(
			@PathVariable Long dependenteId,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
		return ResponseEntity.ok(desempenhoService.buscarDesempenhosDoVinculadoPorData(dependenteId, dataInicio, dataFim));
	}

	@PreAuthorize("hasRole('DEPENDENTE')")
	@PutMapping("/editar/{id}")
	public ResponseEntity<DesempenhoResponseDTO> editar(@PathVariable Long id,
														@Valid @RequestBody DesempenhoDTO dto) {
		return ResponseEntity.ok(desempenhoService.editar(id, dto));
	}

	@PreAuthorize("hasRole('DEPENDENTE')")
	@DeleteMapping("/deletar/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		desempenhoService.deletar(id);
		return ResponseEntity.noContent().build();
	}
}