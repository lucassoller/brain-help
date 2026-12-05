package com.brain.help.model;


import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.dto.endereco.EnderecoDTO;

import java.io.Serializable;
import java.util.List;

public class Medico implements Serializable {

    private String nome;

    private String sobrenome;

    private String email;

    private String senha;

    private boolean google;

    private String telefone;

    private String foto;

    private EnderecoDTO enderecoDTO;

    private String especializacao;

    private List<DependenteDTO> dependenteDTOS;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }


    public void setEmail(String email) {
        this.email = email;
    }


    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public List<DependenteDTO> getDependentes() {
        return dependenteDTOS;
    }

    public void setDependentes(List<DependenteDTO> dependenteDTOS) {
        this.dependenteDTOS = dependenteDTOS;
    }

    public boolean isGoogle() {
        return google;
    }

    public void setGoogle(boolean google) {
        this.google = google;
    }


    public String getSobrenome() {
        return sobrenome;
    }


    public void setSobrenome(String sobrenome) {
        this.sobrenome = sobrenome;
    }


    public EnderecoDTO getEndereco() {
        return enderecoDTO;
    }


    public void setEndereco(EnderecoDTO enderecoDTO) {
        this.enderecoDTO = enderecoDTO;
    }


    public String getEspecializacao() {
        return especializacao;
    }


    public void setEspecializacao(String especializacao) {
        this.especializacao = especializacao;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public Medico(String email, String senha, String nome, String sobrenome,
                  boolean google, String telefone, EnderecoDTO enderecoDTO, String especializacao,
                  List<DependenteDTO> dependenteDTOS, String foto) {
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.email = email;
        this.senha = senha;
        this.google = google;
        this.telefone = telefone;
        this.enderecoDTO = enderecoDTO;
        this.especializacao = especializacao;
        this.dependenteDTOS = dependenteDTOS;
        this.foto = foto;
    }

    public Medico() {
        super();
        // TODO Auto-generated constructor stub
    }
}