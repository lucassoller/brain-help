package com.brain.help.controller;

import com.brain.help.dto.medico.MedicoEdicaoDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.service.DependenteService;
import com.brain.help.service.MedicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/medicos")
@RequiredArgsConstructor
public class MedicoController {

	private final MedicoService medicoService;
	private final DependenteService dependenteService;

	@PreAuthorize("hasRole('MEDICO')")
	@GetMapping("/buscar/logado")
	public ResponseEntity<MedicoResponseDTO> buscarLogado() {
		return ResponseEntity.ok(medicoService.buscarPerfilLogado());
	}

	@PreAuthorize("hasRole('MEDICO')")
	@PutMapping("/editar/logado")
	public ResponseEntity<MedicoResponseDTO> editar(@Valid @RequestBody MedicoEdicaoDTO dto) throws Exception {
		return ResponseEntity.ok(medicoService.atualizarPerfilLogado(dto));
	}

	@PreAuthorize("hasRole('MEDICO')")
	@PutMapping("/editar/senha")
	public ResponseEntity<MedicoResponseDTO> editarSenha(@Valid @RequestBody MudancaSenhaDTO dto) {
		return ResponseEntity.ok(medicoService.atualizarSenhaLogado(dto));
	}

	@PreAuthorize("hasRole('MEDICO')")
	@PatchMapping("/vincular/{dependenteId}")
	public ResponseEntity<Void> vincularDependente(@PathVariable Long dependenteId) {
		dependenteService.vincularAoMedicoLogado(dependenteId);
		return ResponseEntity.noContent().build();
	}

	@PreAuthorize("hasRole('MEDICO')")
	@PatchMapping("/desvincular/{dependenteId}")
	public ResponseEntity<Void> desvincularDependente(@PathVariable Long dependenteId) {
		dependenteService.desvincularAoMedicoLogado(dependenteId);
		return ResponseEntity.noContent().build();
	}

	@PreAuthorize("hasRole('DEPENDENTE')")
	@GetMapping("/buscar/meu-medico")
	public ResponseEntity<MedicoResponseDTO> buscarMeuMedico() {
		return ResponseEntity.ok(dependenteService.buscarMeuMedico());
	}

	@PreAuthorize("hasRole('MEDICO')")
	@DeleteMapping("/deletar")
	public ResponseEntity<Void> deletarLogado() {
		medicoService.deletarContaLogada();
		return ResponseEntity.noContent().build();
	}
}