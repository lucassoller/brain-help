package com.brain.help.activity;

import android.app.AlertDialog;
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
import com.brain.help.adapter.TarefasAdapter;
import com.brain.help.model.dto.tarefa.TarefaResponseDTO;
import com.brain.help.service.TarefaService;
import com.brain.help.util.AlarmSender;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaTarefasActivity extends BaseActivity {

    private static final long DEBOUNCE_DELAY_MS = 400L;

    private EditText etPesquisaTarefa;
    private ListView lvTarefas;
    private Button btAdicionarTarefa;
    private final List<TarefaResponseDTO> tarefas = new ArrayList<>();
    private TarefasAdapter tarefasAdapter;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private Call<List<TarefaResponseDTO>> chamadaAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_tarefas);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.configurarPesquisa();

        this.lvTarefas.setOnItemClickListener((adapterView, view, i, l) -> {
            TarefaResponseDTO tarefa = tarefas.get(i);
            if (tarefa != null && tarefa.getId() != null) {
                Intent intent = new Intent(TelaTarefasActivity.this, TelaTarefaCardActivity.class);
                intent.putExtra("tarefaId", tarefa.getId());
                startActivity(intent);
            }
        });

        this.btAdicionarTarefa.setOnClickListener(view -> {
            Intent intent = new Intent(TelaTarefasActivity.this, TelaTarefaCardActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String termoAtual = etPesquisaTarefa.getText().toString().trim();
        this.getTarefas(termoAtual);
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
        this.etPesquisaTarefa = findViewById(R.id.et_pesquisa_tarefa);
        this.lvTarefas = findViewById(R.id.lv_tarefas);
        this.btAdicionarTarefa = findViewById(R.id.bt_adicionar_tarefa);
        this.tarefasAdapter = new TarefasAdapter(this, R.layout.list_tarefas, tarefas,
                new TarefasAdapter.OnAcaoStatusClickListener() {
                    @Override
                    public void onConcluirClick(TarefaResponseDTO tarefa) {
                        confirmarConclusao(tarefa);
                    }

                    @Override
                    public void onReabrirClick(TarefaResponseDTO tarefa) {
                        confirmarReabertura(tarefa);
                    }
                });
        this.lvTarefas.setAdapter(tarefasAdapter);
    }

    private void configurarPesquisa() {
        this.etPesquisaTarefa.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                String termo = s != null ? s.toString().trim() : "";
                searchRunnable = () -> getTarefas(termo);
                searchHandler.postDelayed(searchRunnable, DEBOUNCE_DELAY_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void getTarefas(String termo) {
        if (chamadaAtual != null && !chamadaAtual.isCanceled()) {
            chamadaAtual.cancel();
        }

        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        chamadaAtual = termo.isEmpty()
                ? tarefaService.buscarTodasTarefas()
                : tarefaService.buscarPorTarefa(termo);

        chamadaAtual.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<TarefaResponseDTO>> call, Response<List<TarefaResponseDTO>> response) {
                if (call.isCanceled()) return;

                if (response.isSuccessful() && response.body() != null) {
                    tarefas.clear();
                    tarefas.addAll(response.body());
                    tarefasAdapter.notifyDataSetChanged();
                } else {
                    AppUtils.exibirErroApi(TelaTarefasActivity.this, response, "Erro ao carregar tarefas");
                }
            }

            @Override
            public void onFailure(Call<List<TarefaResponseDTO>> call, Throwable t) {
                if (call.isCanceled()) return;
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarConclusao(TarefaResponseDTO tarefa) {
        new AlertDialog.Builder(this)
                .setTitle("Concluir tarefa")
                .setMessage("Marcar \"" + tarefa.getTarefa() + "\" como concluída?")
                .setPositiveButton("Concluir", (dialog, which) -> finalizarTarefa(tarefa.getId()))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void finalizarTarefa(Long id) {
        if (id == null) return;
        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.finalizarTarefa(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TarefaResponseDTO> call, Response<TarefaResponseDTO> response) {
                if (response.isSuccessful()) {
                    AlarmSender.cancelarTarefa(TelaTarefasActivity.this, id);
                    Toast.makeText(getApplicationContext(), "Tarefa concluída!", Toast.LENGTH_SHORT).show();
                    getTarefas(etPesquisaTarefa.getText().toString().trim());
                } else {
                    AppUtils.exibirErroApi(TelaTarefasActivity.this, response, "Erro ao concluir tarefa");
                }
            }

            @Override
            public void onFailure(Call<TarefaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarReabertura(TarefaResponseDTO tarefa) {
        new AlertDialog.Builder(this)
                .setTitle("Reabrir tarefa")
                .setMessage("Deseja reabrir \"" + tarefa.getTarefa() + "\" como pendente?")
                .setPositiveButton("Reabrir", (dialog, which) -> reabrirTarefa(tarefa.getId()))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void reabrirTarefa(Long id) {
        if (id == null) return;
        TarefaService tarefaService = RetrofitUtils.retrofit.create(TarefaService.class);
        tarefaService.reabrirTarefa(id).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TarefaResponseDTO> call, Response<TarefaResponseDTO> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        AlarmSender.agendarTarefa(TelaTarefasActivity.this, response.body());
                    }
                    Toast.makeText(getApplicationContext(), "Tarefa reaberta!", Toast.LENGTH_SHORT).show();
                    getTarefas(etPesquisaTarefa.getText().toString().trim());
                } else {
                    AppUtils.exibirErroApi(TelaTarefasActivity.this, response, "Erro ao reabrir tarefa");
                }
            }

            @Override
            public void onFailure(Call<TarefaResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}