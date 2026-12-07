package com.brain.help.model.dto.vinculo;

import com.brain.help.model.enumerated.Sexo;
import java.io.Serializable;

public class VinculoResponseDTO implements Serializable {

    private Long id;
    private String nome;
    private String telefone;
    private String sobrenome;
    private String vinculo;
    private String lembrancas;
    private Sexo sexo;
    private String dataNascimento;
    private boolean contatoEmergencia;
    private String foto;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getSobrenome() {
        return sobrenome;
    }

    public void setSobrenome(String sobrenome) {
        this.sobrenome = sobrenome;
    }

    public String getVinculo() {
        return vinculo;
    }

    public void setVinculo(String vinculo) {
        this.vinculo = vinculo;
    }

    public Sexo getSexo() {
        return sexo;
    }

    public void setSexo(Sexo sexo) {
        this.sexo = sexo;
    }
    public String getLembrancas() {
        return lembrancas;
    }

    public void setLembrancas(String lembrancas) {
        this.lembrancas = lembrancas;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public VinculoResponseDTO() {
        super();
        // TODO Auto-generated constructor stub
    }

    public String getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(String dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isContatoEmergencia() {
        return contatoEmergencia;
    }

    public void setContatoEmergencia(boolean contatoEmergencia) {
        this.contatoEmergencia = contatoEmergencia;
    }
}
