package com.brain.help.activity;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

import com.brain.help.R;
import com.brain.help.util.RetrofitUtils;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.navigation_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.perfil) {
            if (!(this instanceof TelaPerfilActivity)) {
                Intent intent = new Intent(this, TelaPerfilActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
            return true;
        } else if (itemId == R.id.alterar_senha) {
            if (!(this instanceof TelaAlterarSenhaActivity)) {
                Intent intent = new Intent(this, TelaAlterarSenhaActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
            return true;
        } else if (itemId == R.id.desempenhos) {
            if (!(this instanceof TelaDesempenhosActivity)) {
                Intent intent = new Intent(this, TelaDesempenhosActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
            return true;
        } else if (itemId == R.id.sair) {
            RetrofitUtils.limparSessao();
            Intent intent = new Intent(this, TelaInicialActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}