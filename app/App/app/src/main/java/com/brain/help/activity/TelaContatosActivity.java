package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import com.brain.help.R;
import com.brain.help.adapter.ContatosAdapter;
import com.brain.help.model.Vinculo;
import com.brain.help.service.VinculoService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import java.util.List;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaContatosActivity extends BaseActivity {

    private ListView lvContatos;
    private Button btAdicionarContato;
    private List<Vinculo> vinculos = new ArrayList<>();
    public static ContatosAdapter contatosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_contatos);
        this.inicializaComponentes();
        this.lvContatos.setOnItemClickListener((adapterView, view, i, l) -> {
            Vinculo vinculo = vinculos.get(i);
            Intent itTelaContatoCard = new Intent(TelaContatosActivity.this, TelaContatoCardActivity.class);
            itTelaContatoCard.putExtra("vinculo", vinculo);
            startActivity(itTelaContatoCard);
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
    
    private void inicializaComponentes(){
        this.lvContatos = findViewById(R.id.lv_contatos);
        this.btAdicionarContato = findViewById(R.id.bt_adicionar_contato);
    }

    private void getVinculos(){
        VinculoService vinculoService = RetrofitUtils.retrofit.create(VinculoService.class);
        vinculoService.buscarTodosVinculosDoUsuario().enqueue(new Callback<List<Vinculo>>() {
            @Override
            public void onResponse(Call<List<Vinculo>> call, Response<List<Vinculo>> response) {
                if(response.isSuccessful()){
                    vinculos = response.body();
                    contatosAdapter = new ContatosAdapter(TelaContatosActivity.this, R.layout.list_contatos, vinculos);
                    lvContatos.setAdapter(contatosAdapter);
                }else{
                    Gson gson = new Gson();
                    MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                    Toast.makeText(TelaContatosActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Vinculo>> call, Throwable t) {

            }
        });
    }
}