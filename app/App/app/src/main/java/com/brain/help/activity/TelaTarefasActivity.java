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
import com.brain.help.adapter.TarefasAdapter;
import com.brain.help.model.Tarefa;
import com.brain.help.service.TarefaService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;

public class TelaTarefasActivity extends BaseActivity {

    private ListView lvTarefas;
    private Button btAdicionarTarefa;
    private List<Tarefa> tarefas = new ArrayList<>();
    public static TarefasAdapter tarefasAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_tarefas);
        this.inicializaComponentes();
        this.lvTarefas.setOnItemClickListener((adapterView, view, i, l) -> {
            Tarefa tarefa = tarefas.get(i);
            Intent itTelaTarefaCard = new Intent(TelaTarefasActivity.this, TelaTarefaCardActivity.class);
            itTelaTarefaCard.putExtra("tarefa", tarefa);
            startActivity(itTelaTarefaCard);
        });

        this.btAdicionarTarefa.setOnClickListener(view -> {
            Intent itTelaTarefaCard = new Intent(TelaTarefasActivity.this, TelaTarefaCardActivity.class);
            startActivity(itTelaTarefaCard);
        });
    }

    private void inicializaComponentes(){
        this.lvTarefas = findViewById(R.id.lv_tarefas);
        this.btAdicionarTarefa = findViewById(R.id.bt_adicionar_tarefa);
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.getTarefas();
    }

    private void getTarefas(){
        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.buscarTodasTarefas().enqueue(new Callback<List<Tarefa>>() {
            @Override
            public void onResponse(Call<List<Tarefa>> call, Response<List<Tarefa>> response) {
                if(response.isSuccessful()){
                    tarefas = response.body();
                    tarefasAdapter = new TarefasAdapter(TelaTarefasActivity.this, R.layout.list_tarefas, tarefas);
                    lvTarefas.setAdapter(tarefasAdapter);
                }else{
                    Gson gson = new Gson();
                    MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                    Toast.makeText(TelaTarefasActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Tarefa>> call, Throwable t) {

            }
        });
    }
}