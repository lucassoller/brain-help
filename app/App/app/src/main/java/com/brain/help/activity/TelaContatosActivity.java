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

    private static final long DEBOUNCE_DELAY_MS = 400L;

    private EditText etPesquisaContato;
    private ListView lvContatos;
    private Button btAdicionarContato;
    private final List<VinculoResponseDTO> vinculos = new ArrayList<>();
    private ContatosAdapter contatosAdapter;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private Call<List<VinculoResponseDTO>> chamadaAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_contatos);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.configurarPesquisa();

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
        String termoAtual = etPesquisaContato.getText().toString().trim();
        this.getVinculos(termoAtual);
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
        this.etPesquisaContato = findViewById(R.id.et_pesquisa_contato);
        this.lvContatos = findViewById(R.id.lv_contatos);
        this.btAdicionarContato = findViewById(R.id.bt_adicionar_contato);
        this.contatosAdapter = new ContatosAdapter(this, R.layout.list_contatos, vinculos);
        this.lvContatos.setAdapter(contatosAdapter);
    }

    private void configurarPesquisa() {
        this.etPesquisaContato.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                String termo = s != null ? s.toString().trim() : "";
                searchRunnable = () -> getVinculos(termo);
                searchHandler.postDelayed(searchRunnable, DEBOUNCE_DELAY_MS);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void getVinculos(String termo) {
        if (chamadaAtual != null && !chamadaAtual.isCanceled()) {
            chamadaAtual.cancel();
        }

        VinculoService vinculoService = RetrofitUtils.retrofit.create(VinculoService.class);
        chamadaAtual = termo.isEmpty()
                ? vinculoService.buscarMeusVinculos()
                : vinculoService.buscarPorNomeOuVinculo(termo);

        chamadaAtual.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<VinculoResponseDTO>> call, Response<List<VinculoResponseDTO>> response) {
                if (call.isCanceled()) return;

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
                if (call.isCanceled()) return;
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}