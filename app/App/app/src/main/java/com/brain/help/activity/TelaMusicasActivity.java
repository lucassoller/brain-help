package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.adapter.MusicasAdapter;
import com.brain.help.model.dto.musica.MusicaResponseDTO;
import com.brain.help.service.MusicaService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaMusicasActivity extends BaseActivity {

    private static final long DEBOUNCE_DELAY_MS = 400L;

    private EditText etPesquisaMusica;
    private ListView lvMusicas;
    private Button btAdicionarMusica;
    private final List<MusicaResponseDTO> musicas = new ArrayList<>();
    private MusicasAdapter musicasAdapter;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private Call<List<MusicaResponseDTO>> chamadaAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_musicas);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.configurarPesquisa();

        this.lvMusicas.setOnItemClickListener((adapterView, view, i, l) -> {
            MusicaResponseDTO musica = musicas.get(i);
            if (musica != null && musica.getId() != null) {
                Intent intent = new Intent(TelaMusicasActivity.this, TelaMusicaCardActivity.class);
                intent.putExtra("musicaId", musica.getId());
                startActivity(intent);
            }
        });

        this.btAdicionarMusica.setOnClickListener(view -> {
            Intent intent = new Intent(TelaMusicasActivity.this, TelaMusicaCardActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String termoAtual = etPesquisaMusica.getText().toString().trim();
        this.buscarMusicas(termoAtual);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
        if (chamadaAtual != null) {
            chamadaAtual.cancel();
        }
    }

    private void inicializaComponentes() {
        this.etPesquisaMusica = findViewById(R.id.et_pesquisa_musica);
        this.lvMusicas = findViewById(R.id.lv_musicas);
        this.btAdicionarMusica = findViewById(R.id.bt_adicionar_musica);
        this.musicasAdapter = new MusicasAdapter(this, R.layout.list_musicas, musicas);
        this.lvMusicas.setAdapter(musicasAdapter);
    }

    private void configurarPesquisa() {
        this.etPesquisaMusica.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                String termo = s != null ? s.toString().trim() : "";
                searchRunnable = () -> buscarMusicas(termo);
                searchHandler.postDelayed(searchRunnable, DEBOUNCE_DELAY_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void buscarMusicas(String termo) {
        if (chamadaAtual != null && !chamadaAtual.isCanceled()) {
            chamadaAtual.cancel();
        }

        MusicaService musicaService = RetrofitUtils.retrofit.create(MusicaService.class);
        chamadaAtual = termo.isEmpty()
                ? musicaService.buscarTodasMusicas()
                : musicaService.buscarPorNomeOuCantor(termo);

        chamadaAtual.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<MusicaResponseDTO>> call, Response<List<MusicaResponseDTO>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null) {
                    musicas.clear();
                    musicas.addAll(response.body());
                    musicasAdapter.notifyDataSetChanged();
                } else {
                    AppUtils.exibirErroApi(TelaMusicasActivity.this, response, "Erro ao carregar músicas");
                }
            }

            @Override
            public void onFailure(Call<List<MusicaResponseDTO>> call, Throwable t) {
                if (call.isCanceled()) return;
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}