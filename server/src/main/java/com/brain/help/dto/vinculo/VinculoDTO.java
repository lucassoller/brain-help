package com.brain.help.dto.vinculo;

import com.brain.help.dto.endereco.EnderecoDTO;
import com.brain.help.enums.Sexo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class VinculoDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String nome;

    @NotBlank(message = "O sobrenome é obrigatório")
    @Size(max = 100, message = "O sobrenome deve ter no máximo 100 caracteres")
    private String sobrenome;

    private String telefone;

    @NotBlank(message = "O tipo de vínculo é obrigatório")
    @Size(max = 100, message = "O vínculo deve ter no máximo 100 caracteres")
    private String vinculo;

    @NotNull(message = "O sexo é obrigatório")
    private Sexo sexo;

   private LocalDate dataNascimento;

   private boolean contatoEmergencia;

    @Size(max = 2000, message = "As lembranças devem ter no máximo 2000 caracteres")
    private String lembrancas;

    private String foto;
}