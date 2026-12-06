package com.brain.help.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.brain.help.R;
import com.brain.help.model.dto.fotografia.FotografiaResponseDTO;
import com.brain.help.util.BitmapUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FotografiasAdapter extends ArrayAdapter<FotografiaResponseDTO> {

    private final Context context;

    public FotografiasAdapter(@NonNull Context context, int resource, @NonNull List<FotografiaResponseDTO> fotografias) {
        super(context, resource, fotografias);
        this.context = context;
    }

    private static class ViewHolder {
        ImageView ivFoto;
        TextView tvTitulo;
        TextView tvLembrancas;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        FotografiaResponseDTO fotografia = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_fotos, parent, false);
            holder = new ViewHolder();
            holder.tvTitulo = convertView.findViewById(R.id.tv_titulo);
            holder.tvLembrancas = convertView.findViewById(R.id.tv_lembrancas);
            holder.ivFoto = convertView.findViewById(R.id.iv_foto);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (fotografia != null) {
            String dataFormatada = converterIsoParaBr(fotografia.getData());
            String titulo = dataFormatada.isEmpty()
                    ? fotografia.getLugar()
                    : fotografia.getLugar() + " - " + dataFormatada;

            holder.tvTitulo.setText(titulo);
            holder.tvLembrancas.setText(fotografia.getLembrancas());

            if (fotografia.getFoto() != null && !fotografia.getFoto().isEmpty()) {
                try {
                    holder.ivFoto.setImageBitmap(BitmapUtils.base64ToBitmap(fotografia.getFoto()));
                } catch (Exception e) {
                    holder.ivFoto.setImageResource(R.drawable.sem_foto);
                }
            } else {
                holder.ivFoto.setImageResource(R.drawable.sem_foto);
            }
        }

        return convertView;
    }

    private String converterIsoParaBr(String dataIso) {
        if (dataIso == null || dataIso.isEmpty()) {
            return "";
        }
        String apenasData = dataIso.length() >= 10 ? dataIso.substring(0, 10) : dataIso;
        SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat saida = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date date = entrada.parse(apenasData);
            return date != null ? saida.format(date) : dataIso;
        } catch (ParseException e) {
            return dataIso;
        }
    }
}