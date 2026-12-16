package com.brain.help.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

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
        TextView tvVinculo;
        TextView tvTelefone;
        TextView tvBadgeEmergencia;
        ImageButton ibLigarContato;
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
            holder.tvVinculo = convertView.findViewById(R.id.tv_vinculo);
            holder.tvTelefone = convertView.findViewById(R.id.tv_telefone);
            holder.tvBadgeEmergencia = convertView.findViewById(R.id.tv_badge_emergencia);
            holder.ibLigarContato = convertView.findViewById(R.id.ib_ligar_contato);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (vinculo != null) {
            holder.tvNome.setText(vinculo.getNome() + " " + vinculo.getSobrenome());
            holder.tvVinculo.setText(vinculo.getVinculo());

            String telefone = vinculo.getTelefone();
            boolean temTelefone = telefone != null && !telefone.isBlank();

            if (temTelefone) {
                holder.tvTelefone.setText(telefone);
                holder.tvTelefone.setVisibility(View.VISIBLE);
                holder.ibLigarContato.setVisibility(View.VISIBLE);
                holder.ibLigarContato.setOnClickListener(v -> {
                    String apenasDigitos = telefone.replaceAll("[^0-9+]", "");
                    if (apenasDigitos.isEmpty()) {
                        Toast.makeText(context, "Telefone inválido", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + apenasDigitos));
                    if (!(context instanceof android.app.Activity)) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    context.startActivity(intent);
                });
            } else {
                holder.tvTelefone.setText("");
                holder.tvTelefone.setVisibility(View.GONE);
                holder.ibLigarContato.setVisibility(View.GONE);
                holder.ibLigarContato.setOnClickListener(null);
            }

            holder.tvBadgeEmergencia.setVisibility(vinculo.isContatoEmergencia() ? View.VISIBLE : View.INVISIBLE);
            AppUtils.carregarImagemBase64(holder.ivFoto, vinculo.getFoto(), R.drawable.user_blue);
        }

        return convertView;
    }
}