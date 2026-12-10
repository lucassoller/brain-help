package com.brain.help.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.brain.help.R;
import com.brain.help.activity.JogoDaMemoriaActivity;
import com.brain.help.model.dto.atividade.Atividade;

import java.util.List;

public class JogosAdapter extends ArrayAdapter<Atividade> {

    private final Context context;

    public JogosAdapter(@NonNull Context context, int resource, @NonNull List<Atividade> jogos) {
        super(context, resource, jogos);
        this.context = context;
    }

    private static class ViewHolder {
        TextView tvNome;
        Button btDescricao;
        ImageView ivFoto;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        final Atividade item = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_jogos, parent, false);
            holder = new ViewHolder();
            holder.tvNome = convertView.findViewById(R.id.tv_nome);
            holder.btDescricao = convertView.findViewById(R.id.bt_descricao);
            holder.ivFoto = convertView.findViewById(R.id.iv_foto);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (item != null) {
            holder.tvNome.setText(item.getNome());
            holder.btDescricao.setOnClickListener(view -> showDialog(item));

            holder.ivFoto.setOnClickListener(view -> {
                Intent itTelaJogo = new Intent(context, JogoDaMemoriaActivity.class);
                itTelaJogo.putExtra("atividade", item);
                context.startActivity(itTelaJogo);
            });
        }

        return convertView;
    }

    private void showDialog(Atividade atividade) {
        new AlertDialog.Builder(context)
                .setTitle(atividade.getNome())
                .setMessage(atividade.getDescricao() + "\n\nPontuação total: " + atividade.getPontuacaoTotal() + " pontos")
                .setPositiveButton("Fechar", null)
                .show();
    }
}