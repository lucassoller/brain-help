package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.util.RetrofitUtils;

public class TelaInicialActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        RetrofitUtils.init(this);

        if (RetrofitUtils.isSessaoValida() && RetrofitUtils.getDependenteLogado() != null) {
            super.onCreate(savedInstanceState);
            Intent itTelaHome = new Intent(TelaInicialActivity.this, TelaHomeActivity.class);
            startActivity(itTelaHome);
            finish();
            return;
        }

        setTheme(R.style.AppTheme);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_inicial);

        Button btLogin = findViewById(R.id.bt_entrar);
        Button btCadastrar = findViewById(R.id.bt_cadastrar);

        btLogin.setOnClickListener(v ->
                startActivity(new Intent(TelaInicialActivity.this, TelaLoginActivity.class)));

        btCadastrar.setOnClickListener(view ->
                startActivity(new Intent(TelaInicialActivity.this, TelaCadastroActivity.class)));
    }
}