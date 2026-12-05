package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.brain.help.R;
import com.brain.help.adapter.EnderecosAdapter;
import com.brain.help.model.dto.endereco.EnderecoDTO;
import com.brain.help.service.EnderecoService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.List;

public class TelaEnderecosActivity extends BaseActivity {

    private ListView lvEnderecos;
    private Button btAdicionarEndereco;
    private List<EnderecoDTO> enderecoDTOS = new ArrayList<>();
    public static EnderecosAdapter enderecosAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_enderecos);
        this.inicializaComponentes();
        this.lvEnderecos.setOnItemClickListener((adapterView, view, i, l) -> {
            EnderecoDTO enderecoDTO = enderecoDTOS.get(i);
            Intent itTelaEnderecoCard = new Intent(TelaEnderecosActivity.this, TelaEnderecoCardActivity.class);
            itTelaEnderecoCard.putExtra("endereco", enderecoDTO);
            startActivity(itTelaEnderecoCard);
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

    private void inicializaComponentes(){
        this.lvEnderecos = findViewById(R.id.lv_enderecos);
        this.btAdicionarEndereco = findViewById(R.id.bt_adicionar_endereco);
    }

    private void getEnderecos(){
        EnderecoService enderecoService = RetrofitUtils.retrofit.create(EnderecoService.class);
        enderecoService.buscarTodosEnderecosDoUsuario().enqueue(new Callback<List<EnderecoDTO>>() {
            @Override
            public void onResponse(Call<List<EnderecoDTO>> call, Response<List<EnderecoDTO>> response) {
                if(response.isSuccessful()){
                    enderecoDTOS = response.body();
                    enderecosAdapter = new EnderecosAdapter(TelaEnderecosActivity.this, R.layout.list_enderecos, enderecoDTOS);
                    lvEnderecos.setAdapter(enderecosAdapter);
                }else{
                    Gson gson = new Gson();
                    MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                    Toast.makeText(TelaEnderecosActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<EnderecoDTO>> call, Throwable t) {

            }
        });
    }
}