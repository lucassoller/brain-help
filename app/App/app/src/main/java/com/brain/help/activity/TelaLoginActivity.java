package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.model.dto.LoginRequestDto;
import com.brain.help.model.dto.LoginResponseDto;
import com.brain.help.service.LoginService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Email;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaLoginActivity extends AppCompatActivity implements Validator.ValidationListener {

    private Button btEntrar;
    private Button btGoogle;

    @NotEmpty(message = "Email é obrigatório")
    @Email(message = "Email incorreto")
    private EditText etEmail;

    @NotEmpty(message = "Senha é obrigatória")
    private EditText etSenha;

    private TextView tvEsqueceuSenha;
    private TextView tvCadastrar;
    private Validator validator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_login);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        this.btEntrar.setOnClickListener(view -> validator.validate());

        this.tvCadastrar.setOnClickListener(view -> {
            Intent itTelaCadastro = new Intent(TelaLoginActivity.this, TelaCadastroInicialActivity.class);
            startActivity(itTelaCadastro);
            finish();
        });
    }

    private void logar() {
        String email = etEmail.getText().toString().trim();
        String senha = etSenha.getText().toString();

        LoginService loginService = RetrofitUtils.retrofit.create(LoginService.class);
        loginService.logarDependente(new LoginRequestDto(email, senha)).enqueue(new Callback<LoginResponseDto>() {
            @Override
            public void onResponse(Call<LoginResponseDto> call, Response<LoginResponseDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponseDto dados = response.body();

                    // Salva o token para o Interceptor do Retrofit injetar automaticamente
                    RetrofitUtils.salvarToken(dados.getToken());

                    if (TelaInicialActivity.editor != null) {
                        TelaInicialActivity.editor.putString("email", dados.getEmail());
                        TelaInicialActivity.editor.putString("token", dados.getToken());
                        TelaInicialActivity.editor.putString("nome", dados.getNome());
                        TelaInicialActivity.editor.putString("role", dados.getRole());
                        if (dados.getId() != null) {
                            TelaInicialActivity.editor.putLong("id", dados.getId());
                        }
                        TelaInicialActivity.editor.apply();
                    }

                    Intent itTelaHome = new Intent(TelaLoginActivity.this, TelaHomeActivity.class);
                    startActivity(itTelaHome);
                    finish();
                } else {
                    exibirErroApi(response);
                }
            }

            @Override
            public void onFailure(Call<LoginResponseDto> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void exibirErroApi(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                Gson gson = new Gson();
                MyErrorMessage message = gson.fromJson(response.errorBody().charStream(), MyErrorMessage.class);
                if (message != null && message.getMessage() != null) {
                    Toast.makeText(TelaLoginActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }

        if (response.code() == 401 || response.code() == 403) {
            Toast.makeText(TelaLoginActivity.this, "Email ou senha inválidos", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(TelaLoginActivity.this, "Erro ao fazer login (" + response.code() + ")", Toast.LENGTH_SHORT).show();
        }
    }

    private void inicializaComponentes() {
        this.btEntrar = findViewById(R.id.bt_entrar);
        this.btGoogle = findViewById(R.id.bt_google);
        this.etEmail = findViewById(R.id.et_email);
        this.etSenha = findViewById(R.id.et_senha);
        this.tvEsqueceuSenha = findViewById(R.id.tv_esqueceu_senha);
        this.tvCadastrar = findViewById(R.id.tv_cadastrar);
        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    @Override
    public void onValidationSucceeded() {
        logar();
    }

    @Override
    public void onValidationFailed(List<ValidationError> listaErros) {
        for (ValidationError erro : listaErros) {
            View componente = erro.getView();
            String mensagem = erro.getCollatedErrorMessage(this);
            if (componente instanceof EditText) {
                ((EditText) componente).setError(mensagem);
            }
        }
    }
}