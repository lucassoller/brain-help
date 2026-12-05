package com.brain.help.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.brain.help.R;
import com.brain.help.model.dto.endereco.EnderecoDTO;
import com.brain.help.util.BitmapUtils;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class EnderecosAdapter extends ArrayAdapter<EnderecoDTO> {

    Context context;

    public EnderecosAdapter(Context context, int resource, List<EnderecoDTO> enderecoDTOS) {
        super(context, resource, enderecoDTOS);
        this.context = context;
    }

    private class ViewHolder{
        ImageView ivFoto;
        TextView tvTitulo;
        TextView tvEndereco;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        EnderecoDTO enderecoDTO = getItem(position);
        LayoutInflater mInflater = (LayoutInflater) context.getSystemService(Activity.LAYOUT_INFLATER_SERVICE);
        if(convertView == null){
            convertView = mInflater.inflate(R.layout.list_enderecos, null);
            holder = new ViewHolder();
            holder.tvTitulo = convertView.findViewById(R.id.tv_titulo);
            holder.tvEndereco = convertView.findViewById(R.id.tv_endereco);
            holder.ivFoto = convertView.findViewById(R.id.iv_foto);
            convertView.setTag(holder);
        }else{
            holder = (ViewHolder) convertView.getTag();
        }

        holder.tvTitulo.setText(enderecoDTO.getTitulo());
        holder.tvEndereco.setText("Endereço: " + enderecoDTO.getLogradouro() + ", "+ enderecoDTO.getNumero() + " - Bairro" + enderecoDTO.getBairro() + ", " +
                enderecoDTO.getCidade() + " - " + enderecoDTO.getEstado());
        if(enderecoDTO.getFoto() != null && !enderecoDTO.getFoto().isEmpty()){
            holder.ivFoto.setImageBitmap(BitmapUtils.base64ToBitmap(enderecoDTO.getFoto()));
        }else{
            holder.ivFoto.setImageResource(R.drawable.sem_foto);
        }
        return convertView;
    }
}
