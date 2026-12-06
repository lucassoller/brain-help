package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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

    private ListView lvFotografias;
    private Button btAdicionarFotografia;
    private final List<FotografiaResponseDTO> fotografias = new ArrayList<>();
    private FotografiasAdapter fotografiasAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_fotos);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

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

    private void inicializaComponentes() {
        this.lvFotografias = findViewById(R.id.lv_fotografias);
        this.btAdicionarFotografia = findViewById(R.id.bt_adicionar_fotografia);
        this.fotografiasAdapter = new FotografiasAdapter(this, R.layout.list_fotos, fotografias);
        this.lvFotografias.setAdapter(fotografiasAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.getFotos();
    }

    private void getFotos() {
        FotografiaService fotografiaService = RetrofitUtils.retrofit.create(FotografiaService.class);
        fotografiaService.buscarTodasFotografias().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<FotografiaResponseDTO>> call, Response<List<FotografiaResponseDTO>> response) {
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
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}