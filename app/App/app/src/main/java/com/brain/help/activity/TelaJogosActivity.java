package com.brain.help.activity;

import android.content.Intent;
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
        Atividade memoria = new Atividade();
        memoria.setNome("Jogo da Memória");
        memoria.setPontuacaoTotal(100);
        memoria.setTipoAtividade(TipoAtividade.PUZZLE);
        memoria.setDescricao("Um jogo em que devem ser encontradas todas as peças iguais.");
        jogos.add(memoria);

        Atividade genius = new Atividade();
        genius.setNome("Genius");
        genius.setPontuacaoTotal(100);
        genius.setTipoAtividade(TipoAtividade.PUZZLE); // ajuste se houver enum específico para sequência/memória
        genius.setDescricao("Observe a sequência de botões e repita na mesma ordem.");
        jogos.add(genius);
    }

    private void inicializaComponentes() {
        this.lvJogos = findViewById(R.id.lv_jogos);
        this.jogosAdapter = new JogosAdapter(this, R.layout.list_jogos, jogos);
        this.lvJogos.setAdapter(jogosAdapter);

        // Se o clique do item não for tratado dentro do JogosAdapter, abre a tela correspondente:
        this.lvJogos.setOnItemClickListener((parent, view, position, id) -> {
            Atividade selecionada = jogos.get(position);
            if ("Genius".equalsIgnoreCase(selecionada.getNome())) {
                startActivity(new Intent(this, TelaGeniusActivity.class));
            }
        });
    }
}