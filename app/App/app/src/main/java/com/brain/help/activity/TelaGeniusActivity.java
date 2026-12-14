package com.brain.help.activity;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.model.dto.atividade.Atividade;
import com.brain.help.model.dto.desempenho.DesempenhoDTO;
import com.brain.help.model.enumerated.AvaliacaoDesempenho;
import com.brain.help.service.DesempenhoService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaGeniusActivity extends BaseActivity {

    private static final int PONTUACAO_MAXIMA_PADRAO = 100;
    private static final int PONTOS_POR_ACERTO = 4;
    private static final int BONUS_RODADA = 8;
    private static final int TOTAL_BOTOES = 4;
    private static final long DURACAO_DESTAQUE_MS = 550L;
    private static final long INTERVALO_PASSOS_MS = 250L;

    private final Button[] botoes = new Button[TOTAL_BOTOES];
    private final int[] coresNormais = {
            0xFF4CAF50, // Verde
            0xFFE53935, // Vermelho
            0xFFFDD835, // Amarelo
            0xFF1E88E5  // Azul
    };
    private final int[] coresDestaque = {
            0xFFA5D6A7, // Verde claro
            0xFFEF9A9A, // Vermelho claro
            0xFFFFF59D, // Amarelo claro
            0xFF90CAF9  // Azul claro
    };

    private final List<Integer> sequencia = new ArrayList<>();
    private final Random random = new Random();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private Atividade atividade;
    private DesempenhoDTO desempenhoDTO;

    private TextView tvRodada;
    private TextView tvInstrucao;
    private TextView tvPontuacaoAtual;
    private Button btIniciarReiniciar;

    private int pontuacaoMaxima = PONTUACAO_MAXIMA_PADRAO;
    private int indiceRespostaUsuario = 0;
    private int rodadaAtual = 0;
    private int pontuacao = 0;
    private long tempoInicioMs = 0L;

    private boolean reproduzindoSequencia = false;
    private boolean jogoAtivo = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_genius);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
    }

    private void inicializaComponentes() {
        this.atividade = (Atividade) getIntent().getSerializableExtra("atividade");
        if (this.atividade != null && this.atividade.getPontuacaoTotal() > 0) {
            this.pontuacaoMaxima = this.atividade.getPontuacaoTotal();
        } else {
            this.pontuacaoMaxima = PONTUACAO_MAXIMA_PADRAO;
        }

        tvRodada = findViewById(R.id.tv_rodada);
        tvInstrucao = findViewById(R.id.tv_instrucao_genius);
        tvPontuacaoAtual = findViewById(R.id.tv_pontuacao_atual);
        btIniciarReiniciar = findViewById(R.id.bt_iniciar_reiniciar);

        botoes[0] = findViewById(R.id.bt_genius_0);
        botoes[1] = findViewById(R.id.bt_genius_1);
        botoes[2] = findViewById(R.id.bt_genius_2);
        botoes[3] = findViewById(R.id.bt_genius_3);

        for (int i = 0; i < TOTAL_BOTOES; i++) {
            final int indiceBotao = i;
            botoes[i].setBackgroundTintList(ColorStateList.valueOf(coresNormais[i]));
            botoes[i].setEnabled(false);
            botoes[i].setOnClickListener(v -> onBotaoGeniusClicado(indiceBotao));
        }

        btIniciarReiniciar.setOnClickListener(v -> iniciarNovoJogo());
        atualizarPlacar();
    }

    private void iniciarNovoJogo() {
        handler.removeCallbacksAndMessages(null);
        sequencia.clear();
        rodadaAtual = 0;
        pontuacao = 0;
        jogoAtivo = true;
        tempoInicioMs = SystemClock.elapsedRealtime();

        btIniciarReiniciar.setText("Reiniciar jogo");
        atualizarPlacar();
        proximaRodada();
    }

    private void proximaRodada() {
        rodadaAtual++;
        indiceRespostaUsuario = 0;
        sequencia.add(random.nextInt(TOTAL_BOTOES));
        tvRodada.setText("Rodada: " + rodadaAtual);
        reproduzirSequencia();
    }

    private void reproduzirSequencia() {
        reproduzindoSequencia = true;
        definirBotoesHabilitados(false);
        tvInstrucao.setText("Observe a sequência...");

        long atrasoAcumulado = 300L;

        for (int i = 0; i < sequencia.size(); i++) {
            final int indiceBotao = sequencia.get(i);
            final boolean ultimoPasso = (i == sequencia.size() - 1);

            handler.postDelayed(() -> destacarBotao(indiceBotao, true), atrasoAcumulado);
            atrasoAcumulado += DURACAO_DESTAQUE_MS;

            handler.postDelayed(() -> {
                destacarBotao(indiceBotao, false);
                if (ultimoPasso) {
                    reproduzindoSequencia = false;
                    if (jogoAtivo) {
                        definirBotoesHabilitados(true);
                        tvInstrucao.setText("Sua vez! Repita a sequência.");
                    }
                }
            }, atrasoAcumulado);

            atrasoAcumulado += INTERVALO_PASSOS_MS;
        }
    }

    private void adicionarPontos(int delta) {
        pontuacao = Math.min(pontuacaoMaxima, Math.max(0, pontuacao + delta));
        atualizarPlacar();
    }

    private void onBotaoGeniusClicado(int indiceBotao) {
        if (!jogoAtivo || reproduzindoSequencia) {
            return;
        }
        flashRapidoBotao(indiceBotao);

        int esperado = sequencia.get(indiceRespostaUsuario);
        if (indiceBotao == esperado) {

            indiceRespostaUsuario++;
            adicionarPontos(PONTOS_POR_ACERTO);

            if (indiceRespostaUsuario == sequencia.size()) {
                definirBotoesHabilitados(false);
                adicionarPontos(BONUS_RODADA);
                tvInstrucao.setText("Muito bem! Preparando próxima rodada...");
                handler.postDelayed(this::proximaRodada, 900L);
            }
        } else {
            encerrarJogo();
        }
    }

    private void flashRapidoBotao(int indiceBotao) {
        destacarBotao(indiceBotao, true);
        handler.postDelayed(() -> destacarBotao(indiceBotao, false), 180L);
    }

    private void destacarBotao(int indiceBotao, boolean destacar) {
        int cor = destacar ? coresDestaque[indiceBotao] : coresNormais[indiceBotao];
        botoes[indiceBotao].setBackgroundTintList(ColorStateList.valueOf(cor));
    }

    private void definirBotoesHabilitados(boolean habilitado) {
        for (Button botao : botoes) {
            botao.setEnabled(habilitado);
        }
    }

    private void atualizarPlacar() {
        tvPontuacaoAtual.setText("Pontos: " + pontuacao + "/" + pontuacaoMaxima);
    }

    private void calcularDesempenho() {
        desempenhoDTO = new DesempenhoDTO();

        String nomeAtividade = (atividade != null && atividade.getNome() != null)
                ? atividade.getNome()
                : "Genius";
        desempenhoDTO.setAtividade(nomeAtividade);

        long segundos = Math.max(1L, (SystemClock.elapsedRealtime() - tempoInicioMs) / 1000L);
        desempenhoDTO.setTempoSegundos((int) Math.min(Integer.MAX_VALUE, segundos));

        pontuacao = Math.min(pontuacaoMaxima, Math.max(0, pontuacao));
        desempenhoDTO.setPontuacao(pontuacao);

        int percentualPontuacao = pontuacaoMaxima > 0
                ? Math.round((pontuacao * 100f) / pontuacaoMaxima)
                : 0;

        if (percentualPontuacao <= 25) {
            desempenhoDTO.setAvaliacaoDesempenho(AvaliacaoDesempenho.RUIM);
        } else if (percentualPontuacao <= 50) {
            desempenhoDTO.setAvaliacaoDesempenho(AvaliacaoDesempenho.REGULAR);
        } else if (percentualPontuacao <= 75) {
            desempenhoDTO.setAvaliacaoDesempenho(AvaliacaoDesempenho.BOA);
        } else {
            desempenhoDTO.setAvaliacaoDesempenho(AvaliacaoDesempenho.EXCELENTE);
        }

        cadastrarDesempenho();
    }

    private void encerrarJogo() {
        jogoAtivo = false;
        reproduzindoSequencia = false;
        definirBotoesHabilitados(false);
        tvInstrucao.setText("Fim de jogo!");

        calcularDesempenho();

        new AlertDialog.Builder(this)
                .setTitle("Desempenho")
                .setMessage("Você obteve " + pontuacao + " de " + pontuacaoMaxima + " pontos em "
                        + AppUtils.formatarTempoExtenso(desempenhoDTO.getTempoSegundos())
                        + " e uma avaliação " + desempenhoDTO.getAvaliacaoDesempenho().toString()
                        + " (Rodadas concluídas: " + Math.max(0, rodadaAtual - 1) + ")")
                .setPositiveButton("Jogar novamente", (dialog, which) -> iniciarNovoJogo())
                .setNegativeButton("Fechar", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void cadastrarDesempenho() {
        DesempenhoService desempenhoService = RetrofitUtils.retrofit.create(DesempenhoService.class);
        desempenhoService.cadastrarDesempenho(desempenhoDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (!response.isSuccessful()) {
                    AppUtils.exibirErroApi(TelaGeniusActivity.this, response, "Erro ao salvar desempenho");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}