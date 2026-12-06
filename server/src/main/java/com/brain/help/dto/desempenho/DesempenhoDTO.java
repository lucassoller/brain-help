package com.brain.help.dto.desempenho;

import com.brain.help.enums.AvaliacaoDesempenho;
import jakarta.validation.constraints.*;
import lombok.Data;


@Data
public class DesempenhoDTO {

    @NotBlank(message = "A atividade é obrigatória")
    @Size(max = 100, message = "A atividade deve ter no máximo 100 caracteres")
    private String atividade;

    @NotNull(message = "A pontuação é obrigatória")
    @PositiveOrZero(message = "A pontuação não pode ser negativa")
    private Integer pontuacao;

    @NotNull(message = "O tempo é obrigatório")
    @PositiveOrZero(message = "O tempo não pode ser negativo")
    private Integer tempoSegundos;

    @NotNull(message = "A avaliação de desempenho é obrigatória")
    private AvaliacaoDesempenho avaliacaoDesempenho;
}