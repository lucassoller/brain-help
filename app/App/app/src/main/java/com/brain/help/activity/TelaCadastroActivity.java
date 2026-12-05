package com.brain.help.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.model.dto.dependente.DependenteDTO;
import com.brain.help.model.dto.endereco.EnderecoDTO;
import com.brain.help.model.dto.login.LoginRequestDTO;
import com.brain.help.model.dto.login.LoginResponseDTO;
import com.brain.help.model.enumerated.EstagioAlzheimer;
import com.brain.help.model.enumerated.Sexo;
import com.brain.help.service.DependenteService;
import com.brain.help.service.LoginService;
import com.brain.help.util.BitmapUtils;
import com.brain.help.util.ImagePickerUtils;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Checked;
import com.mobsandgeeks.saripaar.annotation.ConfirmPassword;
import com.mobsandgeeks.saripaar.annotation.Email;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;
import com.mobsandgeeks.saripaar.annotation.Password;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaCadastroActivity extends AppCompatActivity implements Validator.ValidationListener {

    @NotEmpty(message = "Nome é obrigatório")
    private EditText etNome;

    @NotEmpty(message = "Sobrenome é obrigatório")
    private EditText etSobrenome;

    @NotEmpty(message = "Email é obrigatório")
    @Email(message = "Email incorreto")
    private EditText etEmail;

    @NotEmpty(message = "Senha é obrigatória")
    @Password
    private EditText etSenha;

    @ConfirmPassword(message = "As senhas não coincidem")
    private EditText etConfirmarSenha;

    @NotEmpty(message = "Data de nascimento é obrigatória")
    private EditText etDataNascimento;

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

    private EditText etCep;

    @NotEmpty(message = "Logradouro é obrigatório")
    private EditText etLogradouro;

    @NotEmpty(message = "Número é obrigatório")
    private EditText etNumero;

    private EditText etComplemento;

    @NotEmpty(message = "Bairro é obrigatório")
    private EditText etBairro;

    @NotEmpty(message = "Cidade é obrigatória")
    private EditText etCidade;

    private Spinner spEstados;
    private final String[] strEstados = {
            "AC", "AL", "AM", "AP", "BA", "CE", "DF", "ES", "GO", "MA", "MG", "MT", "MS",
            "PA", "PB", "PE", "PI", "PR", "RJ", "RN", "RO", "RS", "RR", "SC", "SE", "SP", "TO"
    };

    private Button btCadastrar;
    private TextView tvLogar;
    private DependenteDTO dependenteDTO;
    private Validator validator;
    private CircleImageView ivFoto;
    private Bitmap foto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_cadastro);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, strEstados);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.spEstados.setAdapter(adapter);

        this.btCadastrar.setOnClickListener(view -> validator.validate());

        this.tvLogar.setOnClickListener(view -> {
            Intent itTelaLogin = new Intent(TelaCadastroActivity.this, TelaLoginActivity.class);
            startActivity(itTelaLogin);
            finish();
        });

        this.rgEstagio.setOnCheckedChangeListener((radioGroup, i) -> rbEstagioSelecionado = findViewById(i));
        this.rgSexo.setOnCheckedChangeListener((radioGroup, i) -> rbSexoSelecionado = findViewById(i));

        this.ivFoto.setOnClickListener(view -> {
            Intent i = ImagePickerUtils.getPickImageIntent(TelaCadastroActivity.this);
            startActivityForResult(i, ImagePickerUtils.PICK_FOTO_FROM_AVATAR);
        });
    }

    private void inicializaComponentes() {
        this.etNome = findViewById(R.id.et_nome);
        this.etSobrenome = findViewById(R.id.et_sobrenome);
        this.etEmail = findViewById(R.id.et_email);
        this.etSenha = findViewById(R.id.et_senha);
        this.etConfirmarSenha = findViewById(R.id.et_confirmar_senha);
        this.etDataNascimento = findViewById(R.id.et_data_nascimento);
        this.etTelefone = findViewById(R.id.et_telefone);
        this.etDataDiagnostico = findViewById(R.id.et_data_diagnostico);
        this.etChaveSeguranca = findViewById(R.id.et_chave_seguranca);
        this.rgEstagio = findViewById(R.id.rg_estagio);
        this.rgSexo = findViewById(R.id.rg_sexo);

        this.etCep = findViewById(R.id.et_cep);
        this.etLogradouro = findViewById(R.id.et_logradouro);
        this.etNumero = findViewById(R.id.et_numero);
        this.etComplemento = findViewById(R.id.et_complemento);
        this.etBairro = findViewById(R.id.et_bairro);
        this.etCidade = findViewById(R.id.et_cidade);
        this.spEstados = findViewById(R.id.sp_estados);

        this.btCadastrar = findViewById(R.id.bt_cadastrar);
        this.tvLogar = findViewById(R.id.tv_logar);
        this.ivFoto = findViewById(R.id.iv_foto);

        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    @Override
    public void onValidationSucceeded() {
        String dataNascIso = converterDataParaIso(etDataNascimento.getText().toString().trim());
        if (dataNascIso == null) {
            etDataNascimento.setError("Data inválida. Use dd/MM/yyyy");
            return;
        }

        String dataDiagIso = converterDataParaIso(etDataDiagnostico.getText().toString().trim());
        if (dataDiagIso == null) {
            etDataDiagnostico.setError("Data inválida. Use dd/MM/yyyy");
            return;
        }

        int numeroEndereco;
        try {
            numeroEndereco = Integer.parseInt(etNumero.getText().toString().trim());
        } catch (NumberFormatException e) {
            etNumero.setError("Número inválido");
            return;
        }

        dependenteDTO = new DependenteDTO();
        dependenteDTO.setNome(etNome.getText().toString().trim());
        dependenteDTO.setSobrenome(etSobrenome.getText().toString().trim());
        dependenteDTO.setEmail(etEmail.getText().toString().trim());
        dependenteDTO.setSenha(etSenha.getText().toString());
        dependenteDTO.setConfirmarSenha(etConfirmarSenha.getText().toString());
        dependenteDTO.setTelefone(etTelefone.getText().toString().trim());
        dependenteDTO.setDataNascimento(dataNascIso);
        dependenteDTO.setDataDiagnostico(dataDiagIso);

        String chave = etChaveSeguranca.getText().toString().trim();
        if (!chave.isEmpty()) {
            dependenteDTO.setChaveSeguranca(chave);
        }

        String estagioTexto = rbEstagioSelecionado.getText().toString();
        if (estagioTexto.equals("Inicial")) {
            dependenteDTO.setEstagioAlzheimer(EstagioAlzheimer.INICIAL);
        } else if (estagioTexto.equals("Intermediário")) {
            dependenteDTO.setEstagioAlzheimer(EstagioAlzheimer.INTERMEDIARIO);
        } else {
            dependenteDTO.setEstagioAlzheimer(EstagioAlzheimer.AVANCADO);
        }

        String sexoTexto = rbSexoSelecionado.getText().toString();
        switch (sexoTexto) {
            case "Masculino":
                dependenteDTO.setSexo(Sexo.MASCULINO);
                break;
            case "Feminino":
                dependenteDTO.setSexo(Sexo.FEMININO);
                break;
            case "Outro":
                dependenteDTO.setSexo(Sexo.OUTRO);
                break;
            default:
                dependenteDTO.setSexo(Sexo.NAO_INFORMADO);
                break;
        }

        EnderecoDTO enderecoDto = new EnderecoDTO();
        enderecoDto.setCep(etCep.getText().toString().trim());
        enderecoDto.setLogradouro(etLogradouro.getText().toString().trim());
        enderecoDto.setNumero(numeroEndereco);
        enderecoDto.setBairro(etBairro.getText().toString().trim());
        enderecoDto.setCidade(etCidade.getText().toString().trim());
        enderecoDto.setEstado(spEstados.getSelectedItem().toString());

        String complemento = etComplemento.getText().toString().trim();
        if (!complemento.isEmpty()) {
            enderecoDto.setComplemento(complemento);
        }

        dependenteDTO.setEnderecoDTO(enderecoDto);

        if (foto != null) {
            dependenteDTO.setFoto(BitmapUtils.bitmapToBase64(foto));
        }

        cadastrar();
    }

    private String converterDataParaIso(String dataBr) {
        SimpleDateFormat formatoEntrada = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        formatoEntrada.setLenient(false);
        SimpleDateFormat formatoSaida = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        try {
            Date data = formatoEntrada.parse(dataBr);
            return data != null ? formatoSaida.format(data) : null;
        } catch (ParseException e) {
            return null;
        }
    }

    @Override
    public void onValidationFailed(List<ValidationError> listaErros) {
        for (ValidationError erro : listaErros) {
            View componente = erro.getView();
            String mensagem = erro.getCollatedErrorMessage(this);
            if (componente instanceof EditText) {
                ((EditText) componente).setError(mensagem);
            } else if (componente instanceof RadioGroup) {
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cadastrar() {
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.cadastrar(dependenteDTO).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TelaCadastroActivity.this, "Cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
                    logar();
                } else {
                    exibirErroApi(response);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getApplicationContext(), t.toString(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void logar() {
        LoginService loginService = RetrofitUtils.retrofit.create(LoginService.class);
        loginService.logarDependente(new LoginRequestDTO(dependenteDTO.getEmail(), dependenteDTO.getSenha()))
                .enqueue(new Callback<LoginResponseDTO>() {
                    @Override
                    public void onResponse(Call<LoginResponseDTO> call, Response<LoginResponseDTO> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            RetrofitUtils.salvarSessao(response.body());

                            Intent itTelaHome = new Intent(TelaCadastroActivity.this, TelaHomeActivity.class);
                            startActivity(itTelaHome);
                            finish();
                        } else {
                            exibirErroApi(response);
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponseDTO> call, Throwable t) {
                        Toast.makeText(getApplicationContext(), t.toString(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void exibirErroApi(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                Gson gson = new Gson();
                MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                if (message != null && message.getMessage() != null) {
                    Toast.makeText(TelaCadastroActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(TelaCadastroActivity.this, "Erro na requisição (" + response.code() + ")", Toast.LENGTH_SHORT).show();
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
}