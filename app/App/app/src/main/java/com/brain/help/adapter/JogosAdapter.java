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
import com.brain.help.activity.TelaJogoDaMemoriaActivity;
import com.brain.help.activity.TelaGeniusActivity;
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

            // Se quiser ícones distintos por jogo, pode ajustar aqui (ex.: R.drawable.puzzle para Genius)
            if ("Genius".equalsIgnoreCase(item.getNome())) {
                holder.ivFoto.setImageResource(R.drawable.puzzle);
            } else {
                holder.ivFoto.setImageResource(R.drawable.memory_card);
            }

            holder.ivFoto.setOnClickListener(view -> abrirJogo(item));
        }

        return convertView;
    }

    private void abrirJogo(Atividade atividade) {
        Class<?> destino;
        if ("Genius".equalsIgnoreCase(atividade.getNome())) {
            destino = TelaGeniusActivity.class;
        } else {
            destino = TelaJogoDaMemoriaActivity.class;
        }

        Intent intent = new Intent(context, destino);
        intent.putExtra("atividade", atividade);
        context.startActivity(intent);
    }

    private void showDialog(Atividade atividade) {
        new AlertDialog.Builder(context)
                .setTitle(atividade.getNome())
                .setMessage(atividade.getDescricao() + "\n\nPontuação total: " + atividade.getPontuacaoTotal() + " pontos")
                .setPositiveButton("Fechar", null)
                .show();
    }
}