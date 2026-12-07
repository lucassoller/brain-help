package com.brain.help.entity;

import jakarta.persistence.*;
import com.brain.help.enums.Sexo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "vinculo")
public class Vinculo {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 100)
	private String nome;
	
	@Column(nullable = false, length = 100)
	private String sobrenome;

	@Column(length = 20)
	private String telefone;
	
	@Column(nullable = false, length = 100)
	private String vinculo;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private Sexo sexo;

	private LocalDate dataNascimento;

	private boolean contatoEmergencia;
	
	@Column(length = 2000)
	private String lembrancas;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "dependente_id", nullable = false)
	private Dependente dependente;

	@Column(columnDefinition = "TEXT")
	private String foto;
}
