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
import com.brain.help.model.dto.endereco.EnderecoResponseDTO;
import com.brain.help.util.AppUtils;

import java.util.List;

public class EnderecosAdapter extends ArrayAdapter<EnderecoResponseDTO> {

    private final Context context;

    public EnderecosAdapter(@NonNull Context context, int resource, @NonNull List<EnderecoResponseDTO> enderecos) {
        super(context, resource, enderecos);
        this.context = context;
    }

    private static class ViewHolder {
        ImageView ivFoto;
        TextView tvTitulo;
        TextView tvBadgePrincipal;
        TextView tvEndereco;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        EnderecoResponseDTO endereco = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_enderecos, parent, false);
            holder = new ViewHolder();
            holder.ivFoto = convertView.findViewById(R.id.iv_foto);
            holder.tvTitulo = convertView.findViewById(R.id.tv_titulo);
            holder.tvBadgePrincipal = convertView.findViewById(R.id.tv_badge_principal);
            holder.tvEndereco = convertView.findViewById(R.id.tv_endereco);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (endereco != null) {
            holder.tvTitulo.setText(endereco.getTitulo());
            holder.tvBadgePrincipal.setVisibility(endereco.isPrincipal() ? View.VISIBLE : View.GONE);

            String complemento = (endereco.getComplemento() != null && !endereco.getComplemento().isBlank())
                    ? " (" + endereco.getComplemento() + ")"
                    : "";

            String textoEndereco = endereco.getLogradouro() + ", " + endereco.getNumero() + complemento
                    + " - Bairro " + endereco.getBairro()
                    + ", " + endereco.getCidade() + " - " + endereco.getEstado();

            holder.tvEndereco.setText(textoEndereco);
            AppUtils.carregarImagemBase64(holder.ivFoto, endereco.getFoto());
        }

        return convertView;
    }
}