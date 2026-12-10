package com.brain.help.activity;

import android.os.Bundle;
import android.widget.ListView;

import com.brain.help.R;
import com.brain.help.adapter.JogosAdapter;
import com.brain.help.model.dto.atividade.Atividade;
import com.brain.help.model.enumerated.TipoAtividade;

import java.util.ArrayList;

public class TelaJogosActivity extends BaseActivity {

    private ListView lvJogos;
    private final ArrayList<Atividade> jogos = new ArrayList<>();
    private JogosAdapter jogosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_jogos);

        this.carregarJogos();
        this.inicializaComponentes();
    }

    private void carregarJogos() {
        Atividade atividade = new Atividade();
        atividade.setNome("Jogo da Memória");
        atividade.setPontuacaoTotal(100);
        atividade.setTipoAtividade(TipoAtividade.PUZZLE);
        atividade.setDescricao("Um jogo em que devem ser encontradas todas as peças iguais.");
        jogos.add(atividade);
    }

    private void inicializaComponentes() {
        this.lvJogos = findViewById(R.id.lv_jogos);
        this.jogosAdapter = new JogosAdapter(this, R.layout.list_jogos, jogos);
        this.lvJogos.setAdapter(jogosAdapter);
    }
}