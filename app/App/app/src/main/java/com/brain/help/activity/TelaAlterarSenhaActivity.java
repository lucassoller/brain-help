package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.model.MudancaSenhaDTO;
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

public class TelaAlterarSenhaActivity extends AppCompatActivity implements Validator.ValidationListener {

    private Button btAlterar;

    @NotEmpty(message = "Senha atual é obrigatória")
    private EditText etSenhaAtual;

    @NotEmpty(message = "Nova senha é obrigatória")
    @Password(message = "Senha inválida")
    private EditText etNovaSenha;

    @ConfirmPassword(message = "As senhas não coincidem")
    private EditText etConfirmarSenha;

    private Validator validator;
    private MudancaSenhaDTO mudancaSenhaDTO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alterar_senha);
        RetrofitUtils.init(this);
        this.inicializaComponentes();

        btAlterar.setOnClickListener(v -> validator.validate());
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

    private void inicializaComponentes() {
        this.btAlterar = findViewById(R.id.bt_alterar_senha);
        this.etSenhaAtual = findViewById(R.id.et_senha_atual);
        this.etNovaSenha = findViewById(R.id.et_nova_senha);
        this.etConfirmarSenha = findViewById(R.id.et_confirmar_senha);
        this.validator = new Validator(this);
        validator.setValidationListener(this);
    }

    private void alterarSenha() {
        DependenteService dependenteService = RetrofitUtils.retrofit.create(DependenteService.class);
        dependenteService.editarSenha(mudancaSenhaDTO).enqueue(new Callback<Void>() {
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.navigation_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.perfil) {
            Intent itTelaUsuario = new Intent(TelaAlterarSenhaActivity.this, TelaPerfilActivity.class);
            itTelaUsuario.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(itTelaUsuario);
            return true;
        } else if (itemId == R.id.desempenhos) {
            Intent itTelaDesempenho = new Intent(TelaAlterarSenhaActivity.this, TelaDesempenhosActivity.class);
            itTelaDesempenho.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(itTelaDesempenho);
            return true;
        } else if (itemId == R.id.sair) {
            RetrofitUtils.limparToken();
            if (TelaInicialActivity.editor != null) {
                TelaInicialActivity.editor.remove("token");
                TelaInicialActivity.editor.remove("email");
                TelaInicialActivity.editor.apply();
            }

            Intent itTelaInicial = new Intent(TelaAlterarSenhaActivity.this, TelaInicialActivity.class);
            itTelaInicial.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(itTelaInicial);
            finish();
            return true;
        }
        return false;
    }
}