package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.brain.help.R;
import com.brain.help.adapter.FotografiasAdapter;
import com.brain.help.model.Fotografia;
import com.brain.help.service.FotografiaService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;

public class TelaFotosActivity extends BaseActivity {

    private ListView lvFotografias;
    private Button btAdicionarFotografia;
    private List<Fotografia> fotografias = new ArrayList<>();
    public static FotografiasAdapter fotografiasAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_fotos);
        this.inicializaComponentes();
        this.lvFotografias.setOnItemClickListener((adapterView, view, i, l) -> {
            Fotografia fotografia = fotografias.get(i);
            Intent itTelaFotoCard = new Intent(TelaFotosActivity.this, TelaFotoCardActivity.class);
            itTelaFotoCard.putExtra("fotografia", fotografia);
            startActivity(itTelaFotoCard);
        });

        this.btAdicionarFotografia.setOnClickListener(view -> {
            Intent itTelaFotoCard = new Intent(TelaFotosActivity.this, TelaFotoCardActivity.class);
            startActivity(itTelaFotoCard);
        });
    }

    private void inicializaComponentes(){
        this.lvFotografias = findViewById(R.id.lv_fotografias);
        this.btAdicionarFotografia = findViewById(R.id.bt_adicionar_fotografia);
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.getFotos();
    }

    private void getFotos(){
        FotografiaService fotografiaService = RetrofitUtils.retrofit.create(FotografiaService.class);
        fotografiaService.buscarTodasFotografiasDoUsuario().enqueue(new Callback<List<Fotografia>>() {
            @Override
            public void onResponse(Call<List<Fotografia>> call, Response<List<Fotografia>> response) {
                if(response.isSuccessful()){
                    fotografias = response.body();
                    fotografiasAdapter = new FotografiasAdapter(TelaFotosActivity.this, R.layout.list_fotos, fotografias);
                    lvFotografias.setAdapter(fotografiasAdapter);
                }else{
                    Gson gson = new Gson();
                    MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                    Toast.makeText(TelaFotosActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Fotografia>> call, Throwable t) {

            }
        });
    }
}
