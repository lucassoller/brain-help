package com.brain.help.activity;

import android.os.Bundle;
import android.widget.ListView;
import com.brain.help.R;
import com.brain.help.adapter.JogosAdapter;
import com.brain.help.model.Atividade;
import com.brain.help.model.enumerated.TipoAtividade;
import java.util.ArrayList;

public class TelaJogosActivity extends BaseActivity {

    private ListView lvJogos;
    private ArrayList<Atividade> jogos = new ArrayList<>();
    private JogosAdapter jogosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_jogos);
        this.inicializaComponentes();
        Atividade atividade = new Atividade();
        atividade.setNome("Jogo da Memória");
        atividade.setPontuacaoTotal(100);
        atividade.setTipoAtividade(TipoAtividade.PUZZLE);
        atividade.setDescricao("Um jogo em que deve ser encontradas todas a peças iguais");
        jogos.add(atividade);
    }

    private void inicializaComponentes(){
        this.lvJogos = findViewById(R.id.lv_jogos);
        this.jogosAdapter = new JogosAdapter(this, android.R.layout.simple_list_item_1, jogos);
        this.lvJogos.setAdapter(jogosAdapter);
    }

}
