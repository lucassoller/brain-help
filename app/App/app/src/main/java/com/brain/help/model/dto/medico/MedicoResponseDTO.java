package com.brain.help.model.dto.medico;

import com.brain.help.model.dto.endereco.EnderecoConsultorioDTO;
import java.io.Serializable;

public class MedicoResponseDTO implements Serializable {

    private Long id;
    private String nome;
    private String sobrenome;
    private String email;
    private String telefone;
    private String especializacao;
    private String foto;
    private EnderecoConsultorioDTO enderecoConsultorio;

    public MedicoResponseDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSobrenome() {
        return sobrenome;
    }

    public void setSobrenome(String sobrenome) {
        this.sobrenome = sobrenome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEspecializacao() {
        return especializacao;
    }

    public void setEspecializacao(String especializacao) {
        this.especializacao = especializacao;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public EnderecoConsultorioDTO getEnderecoConsultorio() {
        return enderecoConsultorio;
    }

    public void setEnderecoConsultorio(EnderecoConsultorioDTO enderecoConsultorio) {
        this.enderecoConsultorio = enderecoConsultorio;
    }
}