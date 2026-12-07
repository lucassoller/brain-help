package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.adapter.EnderecosAdapter;
import com.brain.help.model.dto.endereco.EnderecoResponseDTO;
import com.brain.help.service.EnderecoService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaEnderecosActivity extends BaseActivity {

    private ListView lvEnderecos;
    private Button btAdicionarEndereco;
    private final List<EnderecoResponseDTO> enderecos = new ArrayList<>();
    private EnderecosAdapter enderecosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_enderecos);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        this.lvEnderecos.setOnItemClickListener((adapterView, view, i, l) -> {
            EnderecoResponseDTO endereco = enderecos.get(i);
            if (endereco != null && endereco.getId() != null) {
                Intent itTelaEnderecoCard = new Intent(TelaEnderecosActivity.this, TelaEnderecoCardActivity.class);
                itTelaEnderecoCard.putExtra("enderecoId", endereco.getId());
                startActivity(itTelaEnderecoCard);
            }
        });

        this.btAdicionarEndereco.setOnClickListener(view -> {
            Intent itTelaEnderecoCard = new Intent(TelaEnderecosActivity.this, TelaEnderecoCardActivity.class);
            startActivity(itTelaEnderecoCard);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.getEnderecos();
    }

    private void inicializaComponentes() {
        this.lvEnderecos = findViewById(R.id.lv_enderecos);
        this.btAdicionarEndereco = findViewById(R.id.bt_adicionar_endereco);
        this.enderecosAdapter = new EnderecosAdapter(this, R.layout.list_enderecos, enderecos);
        this.lvEnderecos.setAdapter(enderecosAdapter);
    }

    private void getEnderecos() {
        EnderecoService enderecoService = RetrofitUtils.retrofit.create(EnderecoService.class);
        enderecoService.buscarTodosEnderecosDoUsuario().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<EnderecoResponseDTO>> call, Response<List<EnderecoResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    enderecos.clear();
                    enderecos.addAll(response.body());
                    enderecosAdapter.notifyDataSetChanged();
                } else {
                    AppUtils.exibirErroApi(TelaEnderecosActivity.this, response, "Erro ao carregar endereços");
                }
            }

            @Override
            public void onFailure(Call<List<EnderecoResponseDTO>> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}