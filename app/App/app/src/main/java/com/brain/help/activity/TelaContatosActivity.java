package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.adapter.ContatosAdapter;
import com.brain.help.model.dto.vinculo.VinculoResponseDTO;
import com.brain.help.service.VinculoService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaContatosActivity extends BaseActivity {

    private ListView lvContatos;
    private Button btAdicionarContato;
    private final List<VinculoResponseDTO> vinculos = new ArrayList<>();
    private ContatosAdapter contatosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_contatos);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        this.lvContatos.setOnItemClickListener((adapterView, view, i, l) -> {
            VinculoResponseDTO vinculo = vinculos.get(i);
            if (vinculo != null && vinculo.getId() != null) {
                Intent itTelaContatoCard = new Intent(TelaContatosActivity.this, TelaContatoCardActivity.class);
                itTelaContatoCard.putExtra("vinculoId", vinculo.getId());
                startActivity(itTelaContatoCard);
            }
        });

        this.btAdicionarContato.setOnClickListener(view -> {
            Intent itTelaContatoCard = new Intent(TelaContatosActivity.this, TelaContatoCardActivity.class);
            startActivity(itTelaContatoCard);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.getVinculos();
    }

    private void inicializaComponentes() {
        this.lvContatos = findViewById(R.id.lv_contatos);
        this.btAdicionarContato = findViewById(R.id.bt_adicionar_contato);
        this.contatosAdapter = new ContatosAdapter(this, R.layout.list_contatos, vinculos);
        this.lvContatos.setAdapter(contatosAdapter);
    }

    private void getVinculos() {
        VinculoService vinculoService = RetrofitUtils.retrofit.create(VinculoService.class);
        vinculoService.buscarMeusVinculos().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<VinculoResponseDTO>> call, Response<List<VinculoResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    vinculos.clear();
                    vinculos.addAll(response.body());
                    contatosAdapter.notifyDataSetChanged();
                } else {
                    AppUtils.exibirErroApi(TelaContatosActivity.this, response, "Erro ao carregar contatos");
                }
            }

            @Override
            public void onFailure(Call<List<VinculoResponseDTO>> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}