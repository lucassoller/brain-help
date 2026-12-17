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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
	public ResponseEntity<Page<DependenteCardResponseDTO>> buscarDisponiveis(
			@PageableDefault(sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
		return ResponseEntity.ok(dependenteService.buscarDisponiveis(pageable));
	}

	@GetMapping("/buscar/disponiveis")
	public ResponseEntity<Page<DependenteCardResponseDTO>> buscarDisponiveisPorNomeOuEmail(
			@RequestParam String termo, @PageableDefault(sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
		return ResponseEntity.ok(dependenteService.buscarDisponiveisPorNomeOuEmail(termo, pageable));
	}

	@GetMapping("/buscar/vinculados/todos")
	public ResponseEntity<Page<DependenteCardResponseDTO>> buscarVinculados(
			@PageableDefault(sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
		return ResponseEntity.ok(dependenteService.buscarVinculados(pageable));
	}

	@GetMapping("/buscar/vinculados")
	public ResponseEntity<Page<DependenteCardResponseDTO>> buscarVinculadosPorNomeOuEmail(
			@RequestParam String termo, @PageableDefault(sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
		return ResponseEntity.ok(dependenteService.buscarVinculadosPorNomeOuEmail(termo, pageable));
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