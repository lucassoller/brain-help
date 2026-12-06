package com.brain.help.model.dto.fotografia;

import java.io.Serializable;

public class FotografiaDTO implements Serializable {

    private String lugar;

    private String data;

    private String lembrancas;

    private String foto;

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public String getLembrancas() {
        return lembrancas;
    }

    public void setLembrancas(String lembrancas) {
        this.lembrancas = lembrancas;
    }

    public FotografiaDTO() {
        super();
        // TODO Auto-generated constructor stub
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
