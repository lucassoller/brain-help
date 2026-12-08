package com.brain.help.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.brain.help.R;
import com.brain.help.model.dto.musica.MusicaResponseDTO;

import java.util.List;

public class MusicasAdapter extends ArrayAdapter<MusicaResponseDTO> {

    private final Context context;

    public MusicasAdapter(@NonNull Context context, int resource, @NonNull List<MusicaResponseDTO> musicas) {
        super(context, resource, musicas);
        this.context = context;
    }

    private static class ViewHolder {
        TextView tvNomeMusica;
        TextView tvCantor;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        MusicaResponseDTO musica = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_musicas, parent, false);
            holder = new ViewHolder();
            holder.tvNomeMusica = convertView.findViewById(R.id.tv_nome_musica);
            holder.tvCantor = convertView.findViewById(R.id.tv_cantor);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (musica != null) {
            holder.tvNomeMusica.setText(musica.getNomeMusica());
            holder.tvCantor.setText(musica.getCantor());
        }

        return convertView;
    }
}