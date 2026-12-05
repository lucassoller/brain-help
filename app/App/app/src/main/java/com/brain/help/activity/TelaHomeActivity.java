package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import com.brain.help.R;
import com.brain.help.util.RetrofitUtils;

public class TelaHomeActivity extends BaseActivity {

    private ImageView ivContatos;
    private ImageView ivJogos;
    private ImageView ivChatbot;
    private ImageView ivTarefas;
    private ImageView ivMusicas;
    private ImageView ivFotos;
    private ImageView ivMedicamentos;
    private ImageView ivEnderecos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RetrofitUtils.init(this);

        // Se não estiver logado, manda para a tela inicial de login/cadastro
        if (RetrofitUtils.getToken() == null || RetrofitUtils.getDependenteLogado() == null) {
            Intent itTelaInicial = new Intent(TelaHomeActivity.this, TelaInicialActivity.class);
            startActivity(itTelaInicial);
            finish();
            return;
        }

        setContentView(R.layout.activity_tela_home);
        this.inicializaComponenetes();

        this.ivContatos.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaContatosActivity.class));
        });

        this.ivJogos.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaJogosActivity.class));
        });

        this.ivChatbot.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaChatbotActivity.class));
        });

        this.ivTarefas.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaTarefasActivity.class));
        });

        this.ivMusicas.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaMusicasActivity.class));
        });

        this.ivFotos.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaFotosActivity.class));
        });

        this.ivMedicamentos.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaMedicamentosActivity.class));
        });

        this.ivEnderecos.setOnClickListener(view -> {
            startActivity(new Intent(TelaHomeActivity.this, TelaEnderecosActivity.class));
        });
    }

    private void inicializaComponenetes() {
        this.ivContatos = findViewById(R.id.iv_contatos);
        this.ivJogos = findViewById(R.id.iv_jogos);
        this.ivChatbot = findViewById(R.id.iv_chatbot);
        this.ivTarefas = findViewById(R.id.iv_tarefas);
        this.ivMusicas = findViewById(R.id.iv_musicas);
        this.ivFotos = findViewById(R.id.iv_fotos);
        this.ivMedicamentos = findViewById(R.id.iv_medicamentos);
        this.ivEnderecos = findViewById(R.id.iv_enderecos);
    }
}