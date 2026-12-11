package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.util.AlarmSoundService;

public class TelaAlarmeActivity extends AppCompatActivity {

    private int tela;
    private long tarefaId;
    private long medicamentoId;

    private TextView tvTitulo;
    private TextView tvTexto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_alarme);

        tvTitulo = findViewById(R.id.tv_alarme_titulo);
        tvTexto = findViewById(R.id.tv_alarme_texto);
        Button btParar = findViewById(R.id.bt_parar_alarme);
        Button btVerDetalhes = findViewById(R.id.bt_abrir_detalhes);

        carregarExtrasEAtualizarTela(getIntent());

        btParar.setOnClickListener(v -> {
            pararAlarme();
            finish();
        });

        btVerDetalhes.setOnClickListener(v -> {
            pararAlarme();
            abrirTelaDestino();
            finish();
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        carregarExtrasEAtualizarTela(intent);
    }

    private void carregarExtrasEAtualizarTela(Intent intent) {
        String titulo = intent != null ? intent.getStringExtra("titulo") : null;
        String texto = intent != null ? intent.getStringExtra("texto") : null;
        this.tela = intent != null ? intent.getIntExtra("tela", 0) : 0;
        this.tarefaId = intent != null ? intent.getLongExtra("tarefaId", -1L) : -1L;
        this.medicamentoId = intent != null ? intent.getLongExtra("medicamentoId", -1L) : -1L;

        tvTitulo.setText(titulo != null ? titulo : "Alarme Brain Help");
        tvTexto.setText(texto != null ? texto : "");
    }

    private void pararAlarme() {
        Intent stopIntent = new Intent(this, AlarmSoundService.class);
        stopIntent.setAction(AlarmSoundService.ACTION_STOP);
        startService(stopIntent);
    }

    private void abrirTelaDestino() {
        Intent intent;
        if (tela == 1) {
            if (medicamentoId != -1L) {
                intent = new Intent(this, TelaMedicamentoCardActivity.class);
                intent.putExtra("medicamentoId", medicamentoId);
            } else {
                intent = new Intent(this, TelaMedicamentosActivity.class);
            }
        } else if (tela == 2) {
            if (tarefaId != -1L) {
                intent = new Intent(this, TelaTarefaCardActivity.class);
                intent.putExtra("tarefaId", tarefaId);
            } else {
                intent = new Intent(this, TelaTarefasActivity.class);
            }
        } else {
            intent = new Intent(this, TelaHomeActivity.class);
        }
        startActivity(intent);
    }
}