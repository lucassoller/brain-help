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
import com.brain.help.adapter.FotografiasAdapter;
import com.brain.help.model.dto.fotografia.FotografiaResponseDTO;
import com.brain.help.service.FotografiaService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaFotosActivity extends BaseActivity {

    private static final long DEBOUNCE_DELAY_MS = 400L;

    private EditText etPesquisaFoto;
    private ListView lvFotografias;
    private Button btAdicionarFotografia;
    private final List<FotografiaResponseDTO> fotografias = new ArrayList<>();
    private FotografiasAdapter fotografiasAdapter;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private Call<List<FotografiaResponseDTO>> chamadaAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_fotos);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.configurarPesquisa();

        this.lvFotografias.setOnItemClickListener((adapterView, view, i, l) -> {
            FotografiaResponseDTO fotografia = fotografias.get(i);
            if (fotografia != null && fotografia.getId() != null) {
                Intent itTelaFotoCard = new Intent(TelaFotosActivity.this, TelaFotoCardActivity.class);
                itTelaFotoCard.putExtra("fotografiaId", fotografia.getId());
                startActivity(itTelaFotoCard);
            }
        });

        this.btAdicionarFotografia.setOnClickListener(view -> {
            Intent itTelaFotoCard = new Intent(TelaFotosActivity.this, TelaFotoCardActivity.class);
            startActivity(itTelaFotoCard);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String termoAtual = etPesquisaFoto.getText().toString().trim();
        this.getFotos(termoAtual);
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
        this.etPesquisaFoto = findViewById(R.id.et_pesquisa_foto);
        this.lvFotografias = findViewById(R.id.lv_fotografias);
        this.btAdicionarFotografia = findViewById(R.id.bt_adicionar_fotografia);
        this.fotografiasAdapter = new FotografiasAdapter(this, R.layout.list_fotos, fotografias);
        this.lvFotografias.setAdapter(fotografiasAdapter);
    }

    private void configurarPesquisa() {
        this.etPesquisaFoto.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                String termo = s != null ? s.toString().trim() : "";
                searchRunnable = () -> getFotos(termo);
                searchHandler.postDelayed(searchRunnable, DEBOUNCE_DELAY_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void getFotos(String termo) {
        if (chamadaAtual != null && !chamadaAtual.isCanceled()) {
            chamadaAtual.cancel();
        }

        FotografiaService fotografiaService = RetrofitUtils.retrofit.create(FotografiaService.class);
        chamadaAtual = termo.isEmpty()
                ? fotografiaService.buscarTodasFotografias()
                : fotografiaService.buscarPorLugar(termo);

        chamadaAtual.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<FotografiaResponseDTO>> call, Response<List<FotografiaResponseDTO>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null) {
                    fotografias.clear();
                    fotografias.addAll(response.body());
                    fotografiasAdapter.notifyDataSetChanged();
                } else {
                    AppUtils.exibirErroApi(TelaFotosActivity.this, response, "Erro ao carregar álbum");
                }
            }

            @Override
            public void onFailure(Call<List<FotografiaResponseDTO>> call, Throwable t) {
                if (call.isCanceled()) return;
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}