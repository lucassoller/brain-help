package com.brain.help.controller;

import com.brain.help.dto.dependente.DependenteResponseDTO;
import com.brain.help.dto.medico.MedicoDTO;
import com.brain.help.dto.medico.MedicoEdicaoDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.service.DependenteService;
import com.brain.help.service.MedicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicos")
@RequiredArgsConstructor
public class MedicoController {

	private final MedicoService medicoService;
	private final DependenteService dependenteService;


	@GetMapping("/buscar/todos")
	public ResponseEntity<List<MedicoResponseDTO>> buscarTodos() {
		return ResponseEntity.ok(medicoService.buscarTodos());
	}

	@GetMapping("/buscar/email")
	public ResponseEntity<MedicoResponseDTO> buscarPorEmail(@RequestParam String email) {
		return ResponseEntity.ok(medicoService.buscarPorEmail(email));
	}

	@GetMapping("/buscar/{id}")
	public ResponseEntity<MedicoResponseDTO> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(medicoService.buscarPorId(id));
	}

	@GetMapping("/buscar/logado")
	public ResponseEntity<MedicoResponseDTO> buscarLogado() {
		return ResponseEntity.ok(medicoService.buscarPerfilLogado());
	}

	@PutMapping("/editar/logado")
	public ResponseEntity<MedicoResponseDTO> editar(@Valid @RequestBody MedicoEdicaoDTO dto) throws Exception {
		return ResponseEntity.ok(medicoService.atualizarPerfilLogado(dto));
	}

	@PutMapping("/editar/{id}")
	public ResponseEntity<MedicoResponseDTO> editarPorId(@Valid @RequestBody MedicoEdicaoDTO dto,
														 @PathVariable Long id) throws Exception {
		return ResponseEntity.ok(medicoService.atualizar(id, dto));
	}

	@PutMapping("/editar/senha")
	public ResponseEntity<MedicoResponseDTO> editarSenha(@Valid @RequestBody MudancaSenhaDTO dto) {
		return ResponseEntity.ok(medicoService.atualizarSenhaLogado(dto));
	}

	@PatchMapping("/vincular/{dependenteId}")
	public ResponseEntity<Void> vincularDependente(@PathVariable Long dependenteId) {
		dependenteService.vincularAoMedicoLogado(dependenteId);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/desvincular/{dependenteId}")
	public ResponseEntity<Void> desvincularDependente(@PathVariable Long dependenteId) {
		dependenteService.desvincularAoMedicoLogado(dependenteId);
		return ResponseEntity.noContent().build();
	}


	@GetMapping("/dependentes/disponiveis")
	public ResponseEntity<List<DependenteResponseDTO>> buscarDisponiveis() {
		return ResponseEntity.ok(dependenteService.buscarDisponiveis());
	}

	@GetMapping("/dependentes/disponiveis/buscar")
	public ResponseEntity<List<DependenteResponseDTO>> buscarDisponiveisPorNomeOuEmail(@RequestParam String termo) {
		return ResponseEntity.ok(dependenteService.buscarDisponiveisPorNomeOuEmail(termo));
	}


	@GetMapping("/dependentes/vinculados")
	public ResponseEntity<List<DependenteResponseDTO>> buscarVinculados() {
		return ResponseEntity.ok(dependenteService.buscarVinculados());
	}

	@GetMapping("/dependentes/vinculados/buscar")
	public ResponseEntity<List<DependenteResponseDTO>> buscarVinculadosPorNomeOuEmail(@RequestParam String termo) {
		return ResponseEntity.ok(dependenteService.buscarVinculadosPorNomeOuEmail(termo));
	}

	@DeleteMapping("/deletar")
	public ResponseEntity<Void> deletarLogado() {
		medicoService.deletarContaLogada();
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/deletar/{id}")
	public ResponseEntity<Void> deletarPorId(@PathVariable Long id) {
		medicoService.deletar(id);
		return ResponseEntity.noContent().build();
	}
}