package com.brain.help.controller;

import com.brain.help.dto.endereco.EnderecoDTO;
import com.brain.help.dto.endereco.EnderecoResponseDTO;
import com.brain.help.service.EnderecoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enderecos")
@PreAuthorize("hasRole('DEPENDENTE')")
@RequiredArgsConstructor
public class EnderecoController {

	private final EnderecoService enderecoService;

	@PostMapping("/cadastrar")
	public ResponseEntity<EnderecoResponseDTO> cadastrar(@Valid @RequestBody EnderecoDTO dto) throws Exception {
		return ResponseEntity.status(HttpStatus.CREATED).body(enderecoService.cadastrar(dto));
	}

	@GetMapping("/buscar/todos")
	public ResponseEntity<List<EnderecoResponseDTO>> buscarTodos() {
		return ResponseEntity.ok(enderecoService.buscarTodosDoLogado());
	}

	@GetMapping("/buscar/{id}")
	public ResponseEntity<EnderecoResponseDTO> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(enderecoService.buscarDoLogadoPorId(id));
	}

	@GetMapping("/buscar")
	public ResponseEntity<List<EnderecoResponseDTO>> buscarPorTitulo(@RequestParam(required = false) String termo) {
		return ResponseEntity.ok(enderecoService.buscarPorTitulo(termo));
	}

	@PutMapping("/editar/{id}")
	public ResponseEntity<EnderecoResponseDTO> editar(@PathVariable Long id,
													  @Valid @RequestBody EnderecoDTO dto) throws Exception {
		return ResponseEntity.ok(enderecoService.editarDoLogado(id, dto));
	}

	@DeleteMapping("/deletar/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		enderecoService.deletarDoLogado(id);
		return ResponseEntity.noContent().build();
	}
}