package com.brain.help.model.dto.tarefa;

import java.io.Serializable;

public class TarefaDTO implements Serializable {

    private String tarefa;
    private String descricao;
    private String dataPrevista;

    public TarefaDTO() {
    }

    public String getTarefa() {
        return tarefa;
    }

    public void setTarefa(String tarefa) {
        this.tarefa = tarefa;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getDataPrevista() {
        return dataPrevista;
    }

    public void setDataPrevista(String dataPrevista) {
        this.dataPrevista = dataPrevista;
    }
}