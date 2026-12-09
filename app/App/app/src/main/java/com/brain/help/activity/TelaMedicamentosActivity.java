package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.adapter.MedicamentosAdapter;
import com.brain.help.model.dto.medicamento.MedicamentoResponseDTO;
import com.brain.help.service.MedicamentoService;
import com.brain.help.util.AlarmSender;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaMedicamentosActivity extends BaseActivity {

    private ListView lvMedicamentos;
    private Button btAdicionarMedicamentos;
    private EditText etPesquisaMedicamento;
    private final List<MedicamentoResponseDTO> medicamentos = new ArrayList<>();
    private MedicamentosAdapter medicamentosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_medicamentos);
        RetrofitUtils.init(this);
        inicializaComponentes();

        lvMedicamentos.setOnItemClickListener((adapterView, view, i, l) -> {
            MedicamentoResponseDTO medicamento = medicamentos.get(i);
            if (medicamento != null && medicamento.getId() != null) {
                Intent itTelaMedicamentoCard = new Intent(TelaMedicamentosActivity.this, TelaMedicamentoCardActivity.class);
                itTelaMedicamentoCard.putExtra("medicamentoId", medicamento.getId());
                startActivity(itTelaMedicamentoCard);
            }
        });

        btAdicionarMedicamentos.setOnClickListener(view -> {
            Intent itTelaMedicamentoCard = new Intent(TelaMedicamentosActivity.this, TelaMedicamentoCardActivity.class);
            startActivity(itTelaMedicamentoCard);
        });

        etPesquisaMedicamento.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                pesquisarMedicamentos();
                return true;
            }
            return false;
        });

        etPesquisaMedicamento.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                pesquisarMedicamentos();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void inicializaComponentes() {
        lvMedicamentos = findViewById(R.id.lv_medicamentos);
        btAdicionarMedicamentos = findViewById(R.id.bt_adicionar_medicamento);
        etPesquisaMedicamento = findViewById(R.id.et_pesquisa_medicamento);
        medicamentosAdapter = new MedicamentosAdapter(this, R.layout.list_medicamentos, medicamentos);
        lvMedicamentos.setAdapter(medicamentosAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        pesquisarMedicamentos();
    }

    private void pesquisarMedicamentos() {
        String termo = etPesquisaMedicamento.getText().toString().trim();
        MedicamentoService medicamentoService = RetrofitUtils.retrofit.create(MedicamentoService.class);

        Call<List<MedicamentoResponseDTO>> call = termo.isEmpty()
                ? medicamentoService.buscarTodosMedicamentos()
                : medicamentoService.buscarPorNome(termo);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<MedicamentoResponseDTO>> call, Response<List<MedicamentoResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    medicamentos.clear();
                    medicamentos.addAll(response.body());
                    medicamentosAdapter.notifyDataSetChanged();

                    if (termo.isEmpty()) {
                        for (MedicamentoResponseDTO med : medicamentos) {
                            AlarmSender.agendarMedicamento(TelaMedicamentosActivity.this, med);
                        }
                    }
                } else {
                    AppUtils.exibirErroApi(TelaMedicamentosActivity.this, response, "Erro ao carregar medicamentos");
                }
            }

            @Override
            public void onFailure(Call<List<MedicamentoResponseDTO>> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}