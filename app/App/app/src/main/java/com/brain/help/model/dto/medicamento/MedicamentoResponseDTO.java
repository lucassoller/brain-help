package com.brain.help.model.dto.medicamento;

import com.brain.help.model.enumerated.Frequencia;
import com.brain.help.model.enumerated.Medida;
import java.io.Serializable;

public class MedicamentoResponseDTO implements Serializable {

    private Long id;
    private String nomeMedicamento;
    private String funcao;
    private String contraIndicacoes;
    private String efeitosColaterais;
    private int quantidade;
    private Medida medida;
    private String dataHoraInicial;
    private String dataHoraFinal;
    private Frequencia frequencia;
    private String foto;

    public MedicamentoResponseDTO() {
        super();
    }

    public MedicamentoResponseDTO(Long id, String nomeMedicamento, String funcao, String contraIndicacoes, String efeitosColaterais, int quantidade, Medida medida, String dataHoraInicial, String dataHoraFinal, Frequencia frequencia, String foto) {
        this.id = id;
        this.nomeMedicamento = nomeMedicamento;
        this.funcao = funcao;
        this.contraIndicacoes = contraIndicacoes;
        this.efeitosColaterais = efeitosColaterais;
        this.quantidade = quantidade;
        this.medida = medida;
        this.dataHoraInicial = dataHoraInicial;
        this.dataHoraFinal = dataHoraFinal;
        this.frequencia = frequencia;
        this.foto = foto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeMedicamento() {
        return nomeMedicamento;
    }

    public void setNomeMedicamento(String nomeMedicamento) {
        this.nomeMedicamento = nomeMedicamento;
    }

    public String getFuncao() {
        return funcao;
    }

    public void setFuncao(String funcao) {
        this.funcao = funcao;
    }

    public String getContraIndicacoes() {
        return contraIndicacoes;
    }

    public void setContraIndicacoes(String contraIndicacoes) {
        this.contraIndicacoes = contraIndicacoes;
    }

    public String getEfeitosColaterais() {
        return efeitosColaterais;
    }

    public void setEfeitosColaterais(String efeitosColaterais) {
        this.efeitosColaterais = efeitosColaterais;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public Medida getMedida() {
        return medida;
    }

    public void setMedida(Medida medida) {
        this.medida = medida;
    }

    public String getDataHoraInicial() {
        return dataHoraInicial;
    }

    public void setDataHoraInicial(String dataHoraInicial) {
        this.dataHoraInicial = dataHoraInicial;
    }

    public String getDataHoraFinal() {
        return dataHoraFinal;
    }

    public void setDataHoraFinal(String dataHoraFinal) {
        this.dataHoraFinal = dataHoraFinal;
    }

    public Frequencia getFrequencia() {
        return frequencia;
    }

    public void setFrequencia(Frequencia frequencia) {
        this.frequencia = frequencia;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }
}