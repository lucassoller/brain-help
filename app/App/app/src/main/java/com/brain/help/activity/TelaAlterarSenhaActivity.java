package com.brain.help.activity;

import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.brain.help.R;
import com.brain.help.model.dto.senha.MudancaSenhaDTO;
import com.brain.help.service.DependenteService;
import com.brain.help.util.MyErrorMessage;
import com.brain.help.util.RetrofitUtils;
import com.google.gson.Gson;
import com.mobsandgeeks.saripaar.ValidationError;
import com.mobsandgeeks.saripaar.Validator;
import com.mobsandgeeks.saripaar.annotation.ConfirmPassword;
import com.mobsandgeeks.saripaar.annotation.NotEmpty;
import com.mobsandgeeks.saripaar.annotation.Password;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaAlterarSenhaActivity extends BaseActivity implements Validator.ValidationListener {

    private Button btAlterar;

    @NotEmpty(message = "Senha atual é obrigatória")
    private EditText etSenhaAtual;

    @NotEmpty(message = "Nova senha é obrigatória")
    @Password(message = "Senha inválida")
    private EditText etNovaSenha;

    @ConfirmPassword(message = "As senhas não coincidem")
    private EditText etConfirmarSenha;

    private ImageView ivToggleSenhaAtual;
    private ImageView ivToggleNovaSenha;
    private ImageView ivToggleConfirmarSenha;

    private boolean senhaAtualVisivel = false;
    private boolean novaSenhaVisivel = false;
    private boolean confirmarSenhaVisivel = false;

    private Validator validator;
    private MudancaSenhaDTO mudancaSenhaDTO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alterar_senha);
        RetrofitUtils.init(this);
        this.inicializaComponentes();
        this.configurarOlhinhos();

        btAlterar.setOnClickListener(v -> validator.validate());
    }

    private void inicializaComponentes() {
        this.btAlterar = findViewById(R.id.bt_alterar_senha);
        this.etSenhaAtual = findViewById(R.id.et_senha_atual);
        this.etNovaSenha = findViewById(R.id.et_nova_senha);
        this.etConfirmarSenha = findViewById(R.id.et_confirmar_senha);

        this.ivToggleSenhaAtual = findViewById(R.id.iv_toggle_senha_atual);
        this.ivToggleNovaSenha = findViewById(R.id.iv_toggle_nova_senha);
        this.ivToggleConfirmarSenha = findViewById(R.id.iv_toggle_confirmar_senha);

        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void configurarOlhinhos() {
        this.ivToggleSenhaAtual.setOnClickListener(view -> {
            senhaAtualVisivel = !senhaAtualVisivel;
            alternarVisibilidadeSenha(etSenhaAtual, ivToggleSenhaAtual, senhaAtualVisivel);
        });

        this.ivToggleNovaSenha.setOnClickListener(view -> {
            novaSenhaVisivel = !novaSenhaVisivel;
            alternarVisibilidadeSenha(etNovaSenha, ivToggleNovaSenha, novaSenhaVisivel);
        });

        this.ivToggleConfirmarSenha.setOnClickListener(view -> {
            confirmarSenhaVisivel = !confirmarSenhaVisivel;
            alternarVisibilidadeSenha(etConfirmarSenha, ivToggleConfirmarSenha, confirmarSenhaVisivel);
        });
    }

    private void alternarVisibilidadeSenha(EditText editText, ImageView icon, boolean visivel) {
        int cursorPos = editText.getSelectionEnd();
        if (visivel) {
            editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            icon.setImageResource(R.drawable.eye2);
        } else {
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            icon.setImageResource(R.drawable.eye);
        }
        if (cursorPos >= 0) {
            editText.setSelection(cursorPos);
        }
    }

    @Override
    public void onValidationSucceeded() {
        mudancaSenhaDTO = new MudancaSenhaDTO();
        mudancaSenhaDTO.setSenhaAtual(etSenhaAtual.getText().toString());
        mudancaSenhaDTO.setNovaSenha(etNovaSenha.getText().toString());
        mudancaSenhaDTO.setConfirmarSenha(etConfirmarSenha.getText().toString());
        alterarSenha();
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

    private void alterarSenha() {
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.editarSenha(mudancaSenhaDTO).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(TelaAlterarSenhaActivity.this, "Senha alterada com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    exibirErroApi(response);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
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
                    Toast.makeText(TelaAlterarSenhaActivity.this, message.getMessage(), Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {
        }
        Toast.makeText(TelaAlterarSenhaActivity.this, "Erro ao alterar senha (" + response.code() + ")", Toast.LENGTH_SHORT).show();
    }
}