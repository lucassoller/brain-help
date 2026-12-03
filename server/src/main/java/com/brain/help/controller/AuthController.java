package com.brain.help.controller;

import com.brain.help.dto.dependente.DependenteDTO;
import com.brain.help.dto.dependente.DependenteResponseDTO;
import com.brain.help.dto.login.LoginRequestDTO;
import com.brain.help.dto.login.LoginResponseDTO;
import com.brain.help.dto.medico.MedicoDTO;
import com.brain.help.dto.medico.MedicoResponseDTO;
import com.brain.help.dto.senha.RecuperarSenhaDTO;
import com.brain.help.dto.senha.RedefinirSenhaDTO;
import com.brain.help.service.DependenteService;
import com.brain.help.service.LoginService;
import com.brain.help.service.MedicoService;
import com.brain.help.service.RecuperacaoSenhaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class AuthController {

	private final LoginService loginService;
	private final RecuperacaoSenhaService recuperacaoSenhaService;
	private final MedicoService medicoService;
	private final DependenteService dependenteService;

	@PostMapping("/login/medico")
	public ResponseEntity<LoginResponseDTO> loginMedico(@Valid @RequestBody LoginRequestDTO dto) {
		return ResponseEntity.ok(loginService.loginMedico(dto));
	}

	@PostMapping("/cadastrar/medico")
	public ResponseEntity<MedicoResponseDTO> cadastrar(@Valid @RequestBody MedicoDTO dto) throws Exception {
		return ResponseEntity.status(HttpStatus.CREATED).body(medicoService.criar(dto));
	}

	@PostMapping("/cadastrar/dependente")
	public ResponseEntity<DependenteResponseDTO> cadastrar(@Valid @RequestBody DependenteDTO dto) throws Exception {
		return ResponseEntity.status(HttpStatus.CREATED).body(dependenteService.criar(dto));
	}

	@PostMapping("/login/dependente")
	public ResponseEntity<LoginResponseDTO> loginDependente(@Valid @RequestBody LoginRequestDTO dto) {
		return ResponseEntity.ok(loginService.loginDependente(dto));
	}

	@PostMapping("/recuperar-senha/medico")
	public ResponseEntity<Void> recuperarSenhaMedico(@Valid @RequestBody RecuperarSenhaDTO dto){
		recuperacaoSenhaService.solicitarRecuperacaoMedico(dto);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/recuperar-senha/dependente")
	public ResponseEntity<Void> recuperarSenhaDependente(@Valid @RequestBody RecuperarSenhaDTO dto){
		recuperacaoSenhaService.solicitarRecuperacaoDependente(dto);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/redefinir-senha")
	public ResponseEntity<Void> redefinirSenha(@Valid @RequestBody RedefinirSenhaDTO dto) {
		recuperacaoSenhaService.redefinirSenha(dto);
		return ResponseEntity.noContent().build();
	}
}