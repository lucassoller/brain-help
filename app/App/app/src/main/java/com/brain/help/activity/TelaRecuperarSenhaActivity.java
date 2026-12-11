package com.brain.help.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.model.dto.senha.RecuperarSenhaDTO;
import com.brain.help.service.AuthService;
import com.brain.help.util.AppUtils;
import com.brain.help.util.RetrofitUtils;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.Email;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaRecuperarSenhaActivity extends AppCompatActivity implements Validator.ValidationListener {

    @NotEmpty(message = "Email é obrigatório")
    @Email(message = "Email incorreto")
    private EditText etEmail;

    private Button btEnviarRecuperacao;
    private TextView tvVoltarLogin;
    private Validator validator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_recuperar_senha);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        String emailPrePreenchido = getIntent().getStringExtra("email");
        if (emailPrePreenchido != null && !emailPrePreenchido.isBlank()) {
            this.etEmail.setText(emailPrePreenchido.trim());
        }

        this.btEnviarRecuperacao.setOnClickListener(view -> validator.validate());
        this.tvVoltarLogin.setOnClickListener(view -> finish());
    }

    private void inicializaComponentes() {
        this.etEmail = findViewById(R.id.et_email);
        this.btEnviarRecuperacao = findViewById(R.id.bt_enviar_recuperacao);
        this.tvVoltarLogin = findViewById(R.id.tv_voltar_login);
        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void solicitarRecuperacaoSenha() {
        String email = etEmail.getText().toString().trim();
        btEnviarRecuperacao.setEnabled(false);

        AuthService authService = RetrofitUtils.retrofit.create(AuthService.class);
        authService.recuperarSenhaDependente(new RecuperarSenhaDTO(email)).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                btEnviarRecuperacao.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(
                            TelaRecuperarSenhaActivity.this,
                            "Solicitação enviada! Verifique seu e-mail.",
                            Toast.LENGTH_LONG
                    ).show();
                    finish();
                } else {
                    AppUtils.exibirErroApi(
                            TelaRecuperarSenhaActivity.this,
                            response,
                            "Não foi possível enviar a solicitação"
                    );
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                btEnviarRecuperacao.setEnabled(true);
                Toast.makeText(
                        getApplicationContext(),
                        "Falha na conexão: " + t.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    @Override
    public void onValidationSucceeded() {
        solicitarRecuperacaoSenha();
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