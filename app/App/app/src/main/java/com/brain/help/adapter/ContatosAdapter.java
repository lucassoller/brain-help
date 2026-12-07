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
import com.brain.help.model.dto.vinculo.VinculoResponseDTO;
import com.brain.help.util.AppUtils;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class ContatosAdapter extends ArrayAdapter<VinculoResponseDTO> {

    private final Context context;

    public ContatosAdapter(@NonNull Context context, int resource, @NonNull List<VinculoResponseDTO> vinculos) {
        super(context, resource, vinculos);
        this.context = context;
    }

    private static class ViewHolder {
        CircleImageView ivFoto;
        TextView tvNome;
        TextView tvBadgeEmergencia;
        TextView tvVinculo;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        VinculoResponseDTO vinculo = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_contatos, parent, false);
            holder = new ViewHolder();
            holder.ivFoto = convertView.findViewById(R.id.iv_foto);
            holder.tvNome = convertView.findViewById(R.id.tv_nome);
            holder.tvBadgeEmergencia = convertView.findViewById(R.id.tv_badge_emergencia);
            holder.tvVinculo = convertView.findViewById(R.id.tv_vinculo);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (vinculo != null) {
            holder.tvNome.setText(vinculo.getNome() + " " + vinculo.getSobrenome());
            String detalhe = vinculo.getVinculo();
            if (vinculo.getTelefone() != null && !vinculo.getTelefone().isBlank()) {
                detalhe += " • " + vinculo.getTelefone();
            }
            holder.tvVinculo.setText(detalhe);
            holder.tvBadgeEmergencia.setVisibility(vinculo.isContatoEmergencia() ? View.VISIBLE : View.GONE);
            AppUtils.carregarImagemBase64(holder.ivFoto, vinculo.getFoto(), R.drawable.my_user);
        }

        return convertView;
    }
}