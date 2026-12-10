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

    private static final long DEBOUNCE_DELAY_MS = 400L;

    private EditText etPesquisaEndereco;
    private ListView lvEnderecos;
    private Button btAdicionarEndereco;
    private final List<EnderecoResponseDTO> enderecos = new ArrayList<>();
    private EnderecosAdapter enderecosAdapter;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private Call<List<EnderecoResponseDTO>> chamadaAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_enderecos);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.configurarPesquisa();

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
        String termoAtual = etPesquisaEndereco.getText().toString().trim();
        this.getEnderecos(termoAtual);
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
        this.etPesquisaEndereco = findViewById(R.id.et_pesquisa_endereco);
        this.lvEnderecos = findViewById(R.id.lv_enderecos);
        this.btAdicionarEndereco = findViewById(R.id.bt_adicionar_endereco);
        this.enderecosAdapter = new EnderecosAdapter(this, R.layout.list_enderecos, enderecos);
        this.lvEnderecos.setAdapter(enderecosAdapter);
    }

    private void configurarPesquisa() {
        this.etPesquisaEndereco.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                String termo = s != null ? s.toString().trim() : "";
                searchRunnable = () -> getEnderecos(termo);
                searchHandler.postDelayed(searchRunnable, DEBOUNCE_DELAY_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void getEnderecos(String termo) {
        if (chamadaAtual != null && !chamadaAtual.isCanceled()) {
            chamadaAtual.cancel();
        }

        EnderecoService enderecoService = RetrofitUtils.retrofit.create(EnderecoService.class);
        chamadaAtual = termo.isEmpty()
                ? enderecoService.buscarTodosEnderecosDoUsuario()
                : enderecoService.buscarPorTitulo(termo);

        chamadaAtual.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<EnderecoResponseDTO>> call, Response<List<EnderecoResponseDTO>> response) {
                if (call.isCanceled()) return;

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
                if (call.isCanceled()) return;
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}