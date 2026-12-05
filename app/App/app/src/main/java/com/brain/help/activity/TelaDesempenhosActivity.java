package com.brain.help.activity;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;
import com.brain.help.R;
import com.brain.help.adapter.DesempenhosAdapter;
import com.brain.help.model.dto.desempenho.DesempenhoDTO;
import com.brain.help.service.DesempenhoService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaDesempenhosActivity extends BaseActivity {

    private ListView lvDesempenhos;
    private List<DesempenhoDTO> desempenhos = new ArrayList<>();
    public static DesempenhosAdapter desempenhosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_desempenhos);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
    }

    @Override
    protected void onResume() {
        super.onResume();
        getDesempenhos();
    }

    private void inicializaComponentes() {
        this.lvDesempenhos = findViewById(R.id.lv_desempenhos);
    }

    private void getDesempenhos() {
        DesempenhoService desempenhoService = RetrofitUtils.retrofit.create(DesempenhoService.class);
        desempenhoService.buscarTodosDesempenhosDoUsuario().enqueue(new Callback<List<DesempenhoDTO>>() {
            @Override
            public void onResponse(Call<List<DesempenhoDTO>> call, Response<List<DesempenhoDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    desempenhos = response.body();
                    desempenhosAdapter = new DesempenhosAdapter(TelaDesempenhosActivity.this, R.layout.list_desempenhos, desempenhos);
                    lvDesempenhos.setAdapter(desempenhosAdapter);
                } else {
                    exibirErroApi(response);
                }
            }

            @Override
            public void onFailure(Call<List<DesempenhoDTO>> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void exibirErroApi(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                Gson gson = new Gson();
                MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                if (message != null && message.getMessage() != null) {
                    Toast.makeText(TelaDesempenhosActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(TelaDesempenhosActivity.this, "Erro ao carregar desempenhos (" + response.code() + ")", Toast.LENGTH_SHORT).show();
    }
}