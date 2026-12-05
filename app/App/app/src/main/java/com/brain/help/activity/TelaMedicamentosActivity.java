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
import com.brain.help.adapter.MedicamentosAdapter;
import com.brain.help.model.Medicamento;
import com.brain.help.service.MedicamentoService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;

public class TelaMedicamentosActivity extends BaseActivity {

    private ListView lvMedicamentos;
    private Button btAdicionarMedicamentos;
    private List<Medicamento> medicamentos = new ArrayList<>();
    public static MedicamentosAdapter medicamentosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_medicamentos);
        this.inicializaComponentes();
        this.lvMedicamentos.setOnItemClickListener((adapterView, view, i, l) -> {
            Medicamento medicamento = medicamentos.get(i);
            Intent itTelaMedicamentoCard = new Intent(TelaMedicamentosActivity.this, TelaMedicamentoCardActivity.class);
            itTelaMedicamentoCard.putExtra("medicamento", medicamento);
            startActivity(itTelaMedicamentoCard);
        });

        this.btAdicionarMedicamentos.setOnClickListener(view -> {
            Intent itTelaMedicamentoCard = new Intent(TelaMedicamentosActivity.this, TelaMedicamentoCardActivity.class);
            startActivity(itTelaMedicamentoCard);
        });
    }

    private void inicializaComponentes(){
        this.lvMedicamentos = findViewById(R.id.lv_medicamentos);
        this.btAdicionarMedicamentos = findViewById(R.id.bt_adicionar_medicamento);
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.getMedicamentos();
    }

    private void getMedicamentos(){
        MedicamentoService medicamentoService = RetrofitUtils.retrofit.create(MedicamentoService.class);
        medicamentoService.buscarTodosMedicamentosDoUsuario().enqueue(new Callback<List<Medicamento>>() {
            @Override
            public void onResponse(Call<List<Medicamento>> call, Response<List<Medicamento>> response) {
                if(response.isSuccessful()){
                    medicamentos = response.body();
                    medicamentosAdapter = new MedicamentosAdapter(TelaMedicamentosActivity.this, R.layout.list_medicamentos, medicamentos);
                    lvMedicamentos.setAdapter(medicamentosAdapter);
                }else{
                    Gson gson = new Gson();
                    MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                    Toast.makeText(TelaMedicamentosActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Medicamento>> call, Throwable t) {

            }
        });
    }
}