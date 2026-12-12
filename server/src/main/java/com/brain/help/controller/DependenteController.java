package com.brain.help.controller;

import java.util.List;

import com.brain.help.dto.TelefoneResponseDTO;
import com.brain.help.dto.dependente.DependenteCardResponseDTO;
import com.brain.help.dto.dependente.DependenteDTO;
import com.brain.help.dto.dependente.DependenteEdicaoDTO;
import com.brain.help.dto.dependente.DependenteResponseDTO;
import com.brain.help.dto.senha.MudancaSenhaDTO;
import com.brain.help.service.DependenteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/dependentes")
public class DependenteController {

	private final DependenteService dependenteService;

    @GetMapping("/buscar/todos")
	public ResponseEntity<List<DependenteResponseDTO>> buscarTodos(){
		return ResponseEntity.ok(dependenteService.buscarTodos());
	}
	
	@GetMapping("/buscar/email")
	public ResponseEntity<DependenteResponseDTO> buscarPorEmail(@RequestParam String email){
		return ResponseEntity.ok(dependenteService.buscarPorEmail(email));
	}

	@GetMapping("/buscar/logado")
	public ResponseEntity<DependenteResponseDTO> buscarLogado(){
		return ResponseEntity.ok(dependenteService.buscarPerfilLogado());
	}

	@GetMapping("/buscar/vinculado/{id}")
	public ResponseEntity<DependenteResponseDTO> buscarVinculadoPorId(@PathVariable Long id){
		return ResponseEntity.ok(dependenteService.buscarVinculadoPorId(id));
	}

	@GetMapping("/buscar/disponiveis/todos")
	public ResponseEntity<List<DependenteCardResponseDTO>> buscarDisponiveis() {
		return ResponseEntity.ok(dependenteService.buscarDisponiveis());
	}

	@GetMapping("/buscar/disponiveis")
	public ResponseEntity<List<DependenteCardResponseDTO>> buscarDisponiveisPorNomeOuEmail(@RequestParam String termo) {
		return ResponseEntity.ok(dependenteService.buscarDisponiveisPorNomeOuEmail(termo));
	}

	@GetMapping("/buscar/vinculados/todos")
	public ResponseEntity<List<DependenteCardResponseDTO>> buscarVinculados() {
		return ResponseEntity.ok(dependenteService.buscarVinculados());
	}

	@GetMapping("/buscar/vinculados")
	public ResponseEntity<List<DependenteCardResponseDTO>> buscarVinculadosPorNomeOuEmail(@RequestParam String termo) {
		return ResponseEntity.ok(dependenteService.buscarVinculadosPorNomeOuEmail(termo));
	}

	@GetMapping("/buscar/telefones")
	public ResponseEntity<List<TelefoneResponseDTO>> listarTelefonesEmergencia(){
		return ResponseEntity.ok(dependenteService.listarTelefonesEmergencia());
	}
	
	@PutMapping("/editar")
	public ResponseEntity<DependenteResponseDTO> editar(@Valid @RequestBody DependenteEdicaoDTO dto) throws Exception {
		return ResponseEntity.ok(dependenteService.atualizarPerfilLogado(dto));
	}

	@PutMapping("/editar/{id}")
	public ResponseEntity<DependenteResponseDTO> editarPorId(@Valid @RequestBody DependenteEdicaoDTO dto,
															 @PathVariable Long id) {
		return ResponseEntity.ok(dependenteService.atualizarPorId(id, dto));
	}
	
	
	@PutMapping("/editar/senha")
	public ResponseEntity<DependenteResponseDTO> editarSenha(@Valid @RequestBody MudancaSenhaDTO dto) {
		return ResponseEntity.ok(dependenteService.atualizarSenhaLogado(dto));
	}
	
	@DeleteMapping("/deletar")
	public ResponseEntity<Void> deletarLogado(){
		dependenteService.deletarContaLogada();
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/deletar/{id}")
	public ResponseEntity<Void> deletarPorId(@PathVariable Long id) {
		dependenteService.deletar(id);
		return ResponseEntity.noContent().build();
	}
}