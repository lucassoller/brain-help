package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.model.dto.login.LoginRequestDTO;
import com.brain.help.model.dto.login.LoginResponseDTO;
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

public class TelaLoginActivity extends AppCompatActivity implements Validator.ValidationListener {

    private Button btEntrar;

    @NotEmpty(message = "Email é obrigatório")
    @Email(message = "Email incorreto")
    private EditText etEmail;

    @NotEmpty(message = "Senha é obrigatória")
    private EditText etSenha;

    private ImageView ivToggleSenha;
    private TextView tvEsqueceuSenha;
    private TextView tvCadastrar;
    private Validator validator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RetrofitUtils.init(this);

        if (RetrofitUtils.isSessaoValida() && RetrofitUtils.getDependenteLogado() != null) {
            Intent itTelaHome = new Intent(TelaLoginActivity.this, TelaHomeActivity.class);
            startActivity(itTelaHome);
            finish();
            return;
        }

        setContentView(R.layout.activity_tela_login);
        this.inicializaComponentes();

        AppUtils.configurarToggleSenha(this.etSenha, this.ivToggleSenha);

        this.btEntrar.setOnClickListener(view -> validator.validate());

        this.tvEsqueceuSenha.setOnClickListener(view -> {
            Intent itRecuperarSenha = new Intent(TelaLoginActivity.this, TelaRecuperarSenhaActivity.class);
            String emailDigitado = etEmail.getText().toString().trim();
            if (!emailDigitado.isEmpty()) {
                itRecuperarSenha.putExtra("email", emailDigitado);
            }
            startActivity(itRecuperarSenha);
        });

        this.tvCadastrar.setOnClickListener(view -> {
            Intent itTelaCadastro = new Intent(TelaLoginActivity.this, TelaCadastroActivity.class);
            startActivity(itTelaCadastro);
            finish();
        });
    }

    private void logar() {
        String email = etEmail.getText().toString().trim();
        String senha = etSenha.getText().toString();

        AuthService authService = RetrofitUtils.retrofit.create(AuthService.class);
        authService.logar(new LoginRequestDTO(email, senha)).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<LoginResponseDTO> call, Response<LoginResponseDTO> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RetrofitUtils.salvarSessao(response.body());

                    Intent itTelaHome = new Intent(TelaLoginActivity.this, TelaHomeActivity.class);
                    itTelaHome.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(itTelaHome);
                    finish();
                } else {
                    String msgPadrao = (response.code() == 401 || response.code() == 403)
                            ? "Email ou senha inválidos"
                            : "Erro ao fazer login";
                    AppUtils.exibirErroApi(TelaLoginActivity.this, response, msgPadrao);
                }
            }

            @Override
            public void onFailure(Call<LoginResponseDTO> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Falha na conexão: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void inicializaComponentes() {
        this.btEntrar = findViewById(R.id.bt_entrar);
        this.etEmail = findViewById(R.id.et_email);
        this.etSenha = findViewById(R.id.et_senha);
        this.ivToggleSenha = findViewById(R.id.iv_toggle_senha);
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