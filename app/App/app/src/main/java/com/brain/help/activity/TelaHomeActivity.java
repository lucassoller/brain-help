package com.brain.help.activity;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.ImageView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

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
    private ImageView ivMedico;
    private ImageView ivPerfil;
    private ImageView ivDesempenhos;
    private ImageView ivEmergencia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RetrofitUtils.init(this);

        if (!RetrofitUtils.isSessaoValida() || RetrofitUtils.getDependenteLogado() == null) {
            Intent itTelaInicial = new Intent(TelaHomeActivity.this, TelaInicialActivity.class);
            itTelaInicial.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(itTelaInicial);
            finish();
            return;
        }

        setContentView(R.layout.activity_tela_home);
        this.inicializaComponentes();

        this.ivContatos.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaContatosActivity.class)));
        this.ivJogos.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaJogosActivity.class)));
        this.ivChatbot.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaChatbotActivity.class)));
        this.ivTarefas.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaTarefasActivity.class)));
        this.ivMusicas.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaMusicasActivity.class)));
        this.ivFotos.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaFotosActivity.class)));
        this.ivMedicamentos.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaMedicamentosActivity.class)));
        this.ivEnderecos.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaEnderecosActivity.class)));

        this.ivMedico.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaMedicoActivity.class)));
        this.ivPerfil.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaPerfilActivity.class)));
        this.ivDesempenhos.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaDesempenhosActivity.class)));
        this.ivEmergencia.setOnClickListener(view -> startActivity(new Intent(TelaHomeActivity.this, TelaEmergenciaActivity.class)));
        solicitarPermissaoNotificacao(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!RetrofitUtils.isSessaoValida() || RetrofitUtils.getDependenteLogado() == null) {
            Intent itTelaInicial = new Intent(TelaHomeActivity.this, TelaInicialActivity.class);
            itTelaInicial.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(itTelaInicial);
            finish();
        }
    }

    private void inicializaComponentes() {
        this.ivContatos = findViewById(R.id.iv_contatos);
        this.ivJogos = findViewById(R.id.iv_jogos);
        this.ivChatbot = findViewById(R.id.iv_chatbot);
        this.ivTarefas = findViewById(R.id.iv_tarefas);
        this.ivMusicas = findViewById(R.id.iv_musicas);
        this.ivFotos = findViewById(R.id.iv_fotos);
        this.ivMedicamentos = findViewById(R.id.iv_medicamentos);
        this.ivEnderecos = findViewById(R.id.iv_enderecos);
        this.ivMedico = findViewById(R.id.iv_medico);
        this.ivPerfil = findViewById(R.id.iv_perfil);
        this.ivDesempenhos = findViewById(R.id.iv_desempenhos);
        this.ivEmergencia = findViewById(R.id.iv_emergencia);
    }

    public static void solicitarPermissaoNotificacao(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        activity,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
                return;
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            NotificationManager nm = activity.getSystemService(NotificationManager.class);
            if (nm != null && !nm.canUseFullScreenIntent()) {
                Intent intent = new Intent(
                        Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                        Uri.parse("package:" + activity.getPackageName())
                );
                activity.startActivity(intent);
            }
        }
    }
}