package com.brain.help.model.dto.desempenho;

import com.brain.help.model.enumerated.AvaliacaoDesempenho;
import java.io.Serializable;

public class DesempenhoResponseDTO implements Serializable {

    private Long id;
    private String atividade;
    private int pontuacao;
    private Integer tempoSegundos;
    private String dataRealizacao;
    private AvaliacaoDesempenho avaliacaoDesempenho;

    public DesempenhoResponseDTO() {}

    public DesempenhoResponseDTO(String atividade, int pontuacao, String dataRealizacao, AvaliacaoDesempenho avaliacaoDesempenho) {
        this.atividade = atividade;
        this.pontuacao = pontuacao;
        this.dataRealizacao = dataRealizacao;
        this.avaliacaoDesempenho = avaliacaoDesempenho;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAtividade() { return atividade; }
    public void setAtividade(String atividade) { this.atividade = atividade; }

    public int getPontuacao() { return pontuacao; }
    public void setPontuacao(int pontuacao) { this.pontuacao = pontuacao; }

    public String getDataRealizacao() { return dataRealizacao; }
    public void setDataRealizacao(String dataRealizacao) { this.dataRealizacao = dataRealizacao; }

    public AvaliacaoDesempenho getAvaliacaoDesempenho() { return avaliacaoDesempenho; }
    public void setAvaliacaoDesempenho(AvaliacaoDesempenho avaliacaoDesempenho) { this.avaliacaoDesempenho = avaliacaoDesempenho; }

    public Integer getTempoSegundos() {
        return tempoSegundos;
    }

    public void setTempoSegundos(Integer tempoSegundos) {
        this.tempoSegundos = tempoSegundos;
    }
}