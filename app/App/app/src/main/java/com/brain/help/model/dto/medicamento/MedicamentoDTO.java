package com.brain.help.model.dto.medicamento;

import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.enumerated.Frequencia;
import com.brain.help.model.enumerated.Medida;
import java.io.Serializable;
import java.util.Date;

public class MedicamentoDTO implements Serializable {
    private String nomeMedicamento;
    private String funcao;
    private String contraIndicacoes;
    private String efeitosColaterais;
    private Integer quantidade;
    private Medida medida;
    private String dataHoraInicial;
    private String dataHoraFinal;
    private Frequencia frequencia;
    private String foto;

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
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

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public Medida getMedida() {
        return medida;
    }

    public void setMedida(Medida medida) {
        this.medida = medida;
    }
    public Frequencia getFrequencia() {
        return frequencia;
    }

    public void setFrequencia(Frequencia frequencia) {
        this.frequencia = frequencia;
    }

    public MedicamentoDTO() {
        super();
        // TODO Auto-generated constructor stub
    }

    public String getDataHoraFinal() {
        return dataHoraFinal;
    }

    public void setDataHoraFinal(String dataHoraFinal) {
        this.dataHoraFinal = dataHoraFinal;
    }

    public String getDataHoraInicial() {
        return dataHoraInicial;
    }

    public void setDataHoraInicial(String dataHoraInicial) {
        this.dataHoraInicial = dataHoraInicial;
    }

    public MedicamentoDTO(String nomeMedicamento, String funcao, String contraIndicacoes, String efeitosColaterais, Integer quantidade, Medida medida, String dataHoraInicial, String dataHoraFinal, Frequencia frequencia, String foto) {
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
}
