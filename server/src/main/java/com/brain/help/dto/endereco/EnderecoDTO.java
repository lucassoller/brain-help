package com.brain.help.dto.endereco;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class EnderecoDTO {

    @Size(max = 100, message = "O título deve ter no máximo 100 caracteres")
    private String titulo;

    @NotBlank(message = "O logradouro é obrigatório")
    @Size(max = 200, message = "O logradouro deve ter no máximo 200 caracteres")
    private String logradouro;

    @Max(value = 999999, message = "O número deve ter no máximo 6 dígitos")
    @NotNull(message = "O número é obrigatório")
    @Positive(message = "O número deve ser maior que zero")
    private Integer numero;

    @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres")
    private String complemento;

    @NotBlank(message = "O bairro é obrigatório")
    @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres")
    private String bairro;

    @NotBlank(message = "A cidade é obrigatória")
    @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
    private String cidade;

    @NotBlank(message = "O estado é obrigatório")
    @Size(max = 100, message = "O estado deve ter no máximo 100 caracteres")
    private String estado;

    @Size(max = 10, message = "O CEP deve ter no máximo 10 caracteres")
    private String cep;

    private String foto;
}