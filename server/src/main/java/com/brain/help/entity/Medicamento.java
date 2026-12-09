package com.brain.help.entity;

import java.time.LocalDateTime;
import com.brain.help.enums.StatusMedicamento;
import jakarta.persistence.*;
import com.brain.help.enums.Frequencia;
import com.brain.help.enums.Medida;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "medicamento")
public class Medicamento {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 200)
	private String nomeMedicamento;
	
	@Column(length = 1000)
	private String funcao;
	
	@Column(length = 2000)
	private String contraIndicacoes;
	
	@Column(length = 2000)
	private String efeitosColaterais;
	
	@Column(nullable = false)
	private int quantidade;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private Medida medida;

	@Column(nullable = false)
	private LocalDateTime dataHoraInicial;

	@Column(nullable = false)
	private LocalDateTime dataHoraFinal;

	@Enumerated(EnumType.STRING)
	@Column(length = 30)
	private Frequencia frequencia;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private StatusMedicamento statusMedicamento;

	@Column(columnDefinition = "TEXT")
	private String foto;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "dependente_id")
	private Dependente dependente;
}