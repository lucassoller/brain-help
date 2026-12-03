package com.brain.help.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import com.brain.help.R;
import com.brain.help.model.DependenteDTO;
import com.brain.help.model.enumerated.EstagioAlzheimer;
import com.brain.help.model.enumerated.Sexo;
import com.brain.help.service.DependenteService;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Checked;
import com.mobsandgeeks.saripaar.annotation.Email;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;
import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import androidx.appcompat.app.AppCompatActivity;
import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaPerfilActivity extends AppCompatActivity  implements Validator.ValidationListener{

    @NotEmpty(message = "Nome é obrigatório")
    private EditText etNome;
    @NotEmpty(message = "Sobrenome é obrigatório")
    private EditText etSobrenome;
    @NotEmpty(message = "Email é obrigatório")
    @Email(message = "Email incorreto")
    private EditText etEmail;
    @NotEmpty(message = "Idade é obrigatória")
    private EditText etIdade;
    @NotEmpty(message = "Telefone é obrigatório")
    private EditText etTelefone;
    @NotEmpty(message = "Data do diagnóstico é obrigatória")
    private EditText etDataDiagnostico;
    private EditText etChaveSeguranca;
    @Checked(message = "Estágio Alzheimer é obrigatório")
    private RadioGroup rgEstagio;
    @Checked(message = "Sexo é obrigatório")
    private RadioGroup rgSexo;
    private RadioButton rbEstagioSelecionado;
    private RadioButton rbSexoSelecionado;
    @NotEmpty(message = "Logradouro é obrigatório")
    private EditText etLogradouro;
    @NotEmpty(message = "Número é obrigatório")
    private EditText etNumero;
    @NotEmpty(message = "Cidade é obrigatória")
    private EditText etCidade;
    @NotEmpty(message = "Bairro é obrigatório")
    private EditText etBairro;
    @NotEmpty(message = "CEP é obrigatório")
    private EditText etCep;
    private Button btEditar;
    private Button btExcluir;
    private DependenteDTO dependenteDto;
    private Validator validator;
    private String [] strEstados = {"AC", "AL", "AM", "AP", "BA", "CE", "DF", "ES", "GO", "MA", "MG", "MT", "MS", "PA",
            "PB", "PE", "PI", "PR", "RJ", "RN", "RO", "RS", "RR", "SC", "SE", "SP", "TO"};
    private Spinner spEstados;
    private CircleImageView ivFoto;
    private Bitmap foto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_edicao);
        this.inicializaComponentes();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, strEstados);
        this.spEstados.setAdapter(adapter);

        this.btEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validator.validate();
            }
        });

        this.btExcluir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                excluir();
            }
        });

        this.rgEstagio.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                rbEstagioSelecionado = findViewById(i);
            }
        });

        this.rgSexo.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                rbSexoSelecionado = findViewById(i);
            }
        });

        this.ivFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = ImagePickerUtils.getPickImageIntent(TelaPerfilActivity.this);
                startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
            }
        });
    }

    private void inicializaComponentes(){
        getDependente();
        this.etNome = findViewById(R.id.et_nome);
        this.etSobrenome = findViewById(R.id.et_sobrenome);
        this.etEmail = findViewById(R.id.et_email);
        this.etIdade = findViewById(R.id.et_data_nascimento);
        this.etTelefone = findViewById(R.id.et_telefone);
        this.etDataDiagnostico = findViewById(R.id.et_data_diagnostico);
        this.etChaveSeguranca = findViewById(R.id.et_chave_seguranca);
        this.rgEstagio = findViewById(R.id.rg_estagio);
        this.rgSexo = findViewById(R.id.rg_sexo);
        this.etLogradouro = findViewById(R.id.et_logradouro);
        this.etNumero = findViewById(R.id.et_numero);
        this.etCidade = findViewById(R.id.et_cidade);
        this.etBairro = findViewById(R.id.et_bairro);
        this.etCep = findViewById(R.id.et_cep);
        this.btEditar = findViewById(R.id.bt_editar);
        this.btExcluir = findViewById(R.id.bt_excluir);
        this.spEstados = findViewById(R.id.sp_estados);
        this.ivFoto = findViewById(R.id.iv_foto);
        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void inicializaEditText(){
        if(dependenteDto.getFoto() != null && !dependenteDto.getFoto().isEmpty()){
            ivFoto.setImageBitmap(BitmapUtils.base64ToBitmap(dependenteDto.getFoto()));
        }
        this.etNome.setText(dependenteDto.getNome());
        this.etSobrenome.setText(dependenteDto.getSobrenome());
        this.etEmail.setText(dependenteDto.getEmail());
        this.etIdade.setText(String.valueOf(dependenteDto.getIdade()));
        this.etTelefone.setText(dependenteDto.getTelefone());

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", new Locale("pt", "BR"));
        String data = dateFormat.format(dependenteDto.getDataDiagnostico());

        this.etDataDiagnostico.setText(data);
        this.etChaveSeguranca.setText(dependenteDto.getChaveSeguranca());
        if(this.dependenteDto.getSexo().equals(Sexo.M)){
            rbSexoSelecionado = findViewById(R.id.rb_masculino);
            rbSexoSelecionado.setChecked(true);
        }else {
            rbSexoSelecionado = findViewById(R.id.rb_feminino);
            rbSexoSelecionado.setChecked(true);
        }
        for(int i = 0; i < strEstados.length; i++){
            if(this.dependenteDto.getEndereco().getEstado().equals(strEstados[i])){
                this.spEstados.setSelection(i);
            }
        }
        if(dependenteDto.getEstagioAlzheimer().equals(EstagioAlzheimer.INICIAL)){
            rbEstagioSelecionado = findViewById(R.id.rb_inicial);
            rbEstagioSelecionado.setChecked(true);
        }else if (dependenteDto.getEstagioAlzheimer().equals(EstagioAlzheimer.INTERMEDIARIO)){
            rbEstagioSelecionado = findViewById(R.id.rb_intermediario);
            rbEstagioSelecionado.setChecked(true);
        }else{
            rbEstagioSelecionado = findViewById(R.id.rb_avancado);
            rbEstagioSelecionado.setChecked(true);
        }
        this.etLogradouro.setText(dependenteDto.getEndereco().getLogradouro());
        this.etNumero.setText(String.valueOf(dependenteDto.getEndereco().getNumero()));
        this.etCidade.setText(dependenteDto.getEndereco().getCidade());
        this.etBairro.setText(dependenteDto.getEndereco().getBairro());
        this.etCep.setText(dependenteDto.getEndereco().getCep());

    }

    @Override
    public void onValidationSucceeded() {
        dependenteDto.setNome(etNome.getText().toString());
        dependenteDto.setSobrenome(etSobrenome.getText().toString());
        dependenteDto.setEmail(etEmail.getText().toString());
        dependenteDto.setTelefone(etTelefone.getText().toString());
        dependenteDto.setIdade(Integer.parseInt(etIdade.getText().toString()));
        dependenteDto.setTelefone(etTelefone.getText().toString());

        if(!etChaveSeguranca.getText().toString().equals("")){
            dependenteDto.setChaveSeguranca(etChaveSeguranca.getText().toString());
        }

        if(rbSexoSelecionado.getText().toString().equals("Masculino")){
            dependenteDto.setSexo(Sexo.M);
        }else{
            dependenteDto.setSexo(Sexo.F);
        }

        if(rbEstagioSelecionado.getText().toString().equals("Inicial")){
            dependenteDto.setEstagioAlzheimer(EstagioAlzheimer.INICIAL);
        }else if (rbEstagioSelecionado.getText().toString().equals("Intermediário")){
            dependenteDto.setEstagioAlzheimer(EstagioAlzheimer.INTERMEDIARIO);
        }else{
            dependenteDto.setEstagioAlzheimer(EstagioAlzheimer.AVANCADO);
        }

        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
        try {
            dependenteDto.setDataDiagnostico(format.parse(etDataDiagnostico.getText().toString()));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        dependenteDto.getEndereco().setLogradouro(etLogradouro.getText().toString());
        dependenteDto.getEndereco().setNumero(Integer.parseInt(etNumero.getText().toString()));
        dependenteDto.getEndereco().setEstado(spEstados.getSelectedItem().toString());
        dependenteDto.getEndereco().setCidade(etCidade.getText().toString());
        dependenteDto.getEndereco().setBairro(etBairro.getText().toString());
        dependenteDto.getEndereco().setCep(etCep.getText().toString());
        if(foto != null){
            dependenteDto.setFoto(BitmapUtils.bitmapToBase64(foto));
        }
        editar();
    }

    @Override
    public void onValidationFailed(List<ValidationError> listaErros) {
        for(ValidationError erro:listaErros) {
            View componente = erro.getView();
            String mensagem = erro.getCollatedErrorMessage(this);
            if(componente instanceof EditText) {
                // setar o erro no componente edittext
                ((EditText) componente).setError(mensagem);
            } else if (componente instanceof RadioGroup) {
                // exibe um toast
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ImagePickerUtils.PICK_FOTO_FROM_AVATAR && resultCode == RESULT_OK) {
            try {
                File f = ImagePickerUtils.parseReturningDataToFile(data, this);
                Bitmap bmp = BitmapUtils.getCompressor(this).compressToBitmap(f);
                foto = bmp;
                ivFoto.setImageBitmap(bmp);
            } catch (Exception e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void editar(){
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.editarDependente(TelaInicialActivity.sp.getString("token", null), dependenteDto).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if(response.isSuccessful()){
                    Toast.makeText(TelaPerfilActivity.this, "Edição concluída!", Toast.LENGTH_SHORT).show();
                }else{
                    Gson gson = new Gson();
                    MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                    Toast.makeText(TelaPerfilActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), t.toString(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void excluir(){
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.deletarDependente(TelaInicialActivity.sp.getString("token", null)).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if(response.isSuccessful()){
                    Toast.makeText(TelaPerfilActivity.this, "Exclusão concluída!", Toast.LENGTH_SHORT).show();
                    TelaInicialActivity.editor.remove("token");
                    TelaInicialActivity.editor.remove("email");
                    TelaInicialActivity.editor.commit();
                    Intent itTelaInicial = new Intent(TelaPerfilActivity.this, TelaInicialActivity.class);
                    itTelaInicial.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(itTelaInicial);
                    finish();
                }else{
                    Gson gson = new Gson();
                    MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                    Toast.makeText(TelaPerfilActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), t.toString(), Toast.LENGTH_LONG).show();
            }
        });
    }


    private void getDependente(){
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.buscarLogado(TelaInicialActivity.sp.getString("token", null)).enqueue(new Callback<DependenteDTO>() {
            @Override
            public void onResponse(Call<DependenteDTO> call, Response<DependenteDTO> response) {
                if(response.isSuccessful()){
                    dependenteDto = response.body();
                    inicializaEditText();
                }else{
                    Toast.makeText(getApplicationContext(), response.errorBody().toString(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<DependenteDTO> call, Throwable t) {

            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.navigation_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.alterar_senha) {
                Intent itTelaSenha = new Intent(TelaPerfilActivity.this, TelaAlterarSenhaActivity.class);
                itTelaSenha.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(itTelaSenha);
                return true;
        } else if (itemId == R.id.desempenhos) {
                Intent itTelaDesempenho = new Intent(TelaPerfilActivity.this, TelaDesempenhosActivity.class);
                itTelaDesempenho.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(itTelaDesempenho);
                return true;
        } else if (itemId == R.id.sair) {
                TelaInicialActivity.editor.remove("token");
                TelaInicialActivity.editor.remove("email");
                TelaInicialActivity.editor.commit();

                Intent itTelaInicial = new Intent(TelaPerfilActivity.this, TelaInicialActivity.class);
                itTelaInicial.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(itTelaInicial);
                finish();
                return true;
        }
        return false;
    }
}