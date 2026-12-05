package com.brain.help.model;

import com.brain.help.model.dto.dependente.DependenteDTO;

import java.io.Serializable;

public class Musica implements Serializable {

    private Integer codMusica;

    private String nome;

    private String cantor;

    private String lembrancas;

    private DependenteDTO dependenteDto;

    public Integer getCodMusica() {
        return codMusica;
    }

    public void setCodMusica(Integer codMusica) {
        this.codMusica = codMusica;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCantor() {
        return cantor;
    }

    public void setCantor(String cantor) {
        this.cantor = cantor;
    }

    public String getLembrancas() {
        return lembrancas;
    }

    public void setLembrancas(String lembrancas) {
        this.lembrancas = lembrancas;
    }

    public DependenteDTO getDependente() {
        return dependenteDto;
    }

    public void setDependente(DependenteDTO dependenteDto) {
        this.dependenteDto = dependenteDto;
    }

    public Musica(Integer codMusica, String nome, String cantor, String lembrancas,
                  DependenteDTO dependenteDto) {
        super();
        this.codMusica = codMusica;
        this.nome = nome;
        this.cantor = cantor;
        this.lembrancas = lembrancas;
        this.dependenteDto = dependenteDto;
    }

    public Musica() {
        super();
        // TODO Auto-generated constructor stub
    }
}
