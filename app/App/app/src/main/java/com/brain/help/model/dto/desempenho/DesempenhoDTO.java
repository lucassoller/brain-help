package com.brain.help.model.dto.desempenho;

import com.brain.help.model.enumerated.AvaliacaoDesempenho;
import java.io.Serializable;

public class DesempenhoDTO implements Serializable {

    private String atividade;
    private int pontuacao;
    private Integer tempoSegundos;
    private AvaliacaoDesempenho avaliacaoDesempenho;
    public DesempenhoDTO() {}

    public String getAtividade() { return atividade; }
    public void setAtividade(String atividade) { this.atividade = atividade; }

    public int getPontuacao() { return pontuacao; }
    public void setPontuacao(int pontuacao) { this.pontuacao = pontuacao; }

    public AvaliacaoDesempenho getAvaliacaoDesempenho() { return avaliacaoDesempenho; }
    public void setAvaliacaoDesempenho(AvaliacaoDesempenho avaliacaoDesempenho) { this.avaliacaoDesempenho = avaliacaoDesempenho; }

    public Integer getTempoSegundos() {
        return tempoSegundos;
    }

    public void setTempoSegundos(Integer tempoSegundos) {
        this.tempoSegundos = tempoSegundos;
    }
}