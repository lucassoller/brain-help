package com.brain.help.model;

import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.enumerated.StatusTarefa;
import java.io.Serializable;
import java.util.Date;

public class Tarefa implements Serializable {

    private Integer codTarefa;
    private String tarefa;
    private String descricao;
    private Date dataRealizacao;
    private StatusTarefa statusTarefa;
    private DependenteDTO dependenteDto;

    public Integer getCodTarefa() {
        return codTarefa;
    }

    public void setCodTarefa(Integer codTarefa) {
        this.codTarefa = codTarefa;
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

    public Date getDataRealizacao() {
        return dataRealizacao;
    }

    public void setDataRealizacao(Date dataRealizacao) {
        this.dataRealizacao = dataRealizacao;
    }

    public DependenteDTO getDependente() {
        return dependenteDto;
    }

    public void setDependente(DependenteDTO dependenteDto) {
        this.dependenteDto = dependenteDto;
    }

    public StatusTarefa getStatusTarefa() {
        return statusTarefa;
    }

    public void setStatusTarefa(StatusTarefa statusTarefa) {
        this.statusTarefa = statusTarefa;
    }

    public Tarefa(Integer codTarefa, String tarefa, String descricao, Date dataRealizacao, StatusTarefa statusTarefa,
                  DependenteDTO dependenteDto) {
        super();
        this.codTarefa = codTarefa;
        this.tarefa = tarefa;
        this.descricao = descricao;
        this.dataRealizacao = dataRealizacao;
        this.statusTarefa = statusTarefa;
        this.dependenteDto = dependenteDto;
    }

    public Tarefa() {
        super();
        // TODO Auto-generated constructor stub
    }
}
