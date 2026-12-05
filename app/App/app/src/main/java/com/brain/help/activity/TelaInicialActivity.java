package com.brain.help.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;

public class TelaInicialActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btLogin = findViewById(R.id.bt_entrar);
        Button btCadastrar = findViewById(R.id.bt_cadastrar);

        btLogin.setOnClickListener(v -> {
            startActivity(new Intent(TelaInicialActivity.this, TelaLoginActivity.class));
        });

        btCadastrar.setOnClickListener(view -> {
            startActivity(new Intent(TelaInicialActivity.this, TelaCadastroInicialActivity.class));
        });
    }
}