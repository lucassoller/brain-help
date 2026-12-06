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
import com.brain.help.model.dto.desempenho.DesempenhoResponseDTO;
import com.brain.help.model.enumerated.AvaliacaoDesempenho;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DesempenhosAdapter extends ArrayAdapter<DesempenhoResponseDTO> {

    private final Context context;

    public DesempenhosAdapter(@NonNull Context context, int resource, @NonNull List<DesempenhoResponseDTO> desempenhos) {
        super(context, resource, desempenhos);
        this.context = context;
    }

    private static class ViewHolder {
        TextView tvAtividade;
        TextView tvPontuacao;
        TextView tvTempo;
        TextView tvDesempenho;
        TextView tvDataRealizacao;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        DesempenhoResponseDTO desempenho = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_desempenhos, parent, false);
            holder = new ViewHolder();
            holder.tvAtividade = convertView.findViewById(R.id.tv_atividade);
            holder.tvPontuacao = convertView.findViewById(R.id.tv_pontuacao);
            holder.tvTempo = convertView.findViewById(R.id.tv_tempo);
            holder.tvDesempenho = convertView.findViewById(R.id.tv_desempenho);
            holder.tvDataRealizacao = convertView.findViewById(R.id.tv_data_realizacao);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (desempenho != null) {
            holder.tvAtividade.setText("Atividade: " + desempenho.getAtividade());
            holder.tvPontuacao.setText("Pontuação: " + desempenho.getPontuacao() + " pontos");
            holder.tvTempo.setText("Tempo: " + formatarTempo(desempenho.getTempoSegundos()));
            holder.tvDesempenho.setText("Desempenho: " + formatarAvaliacao(desempenho.getAvaliacaoDesempenho()));
            holder.tvDataRealizacao.setText("Data: " + formatarDataIso(desempenho.getDataRealizacao()));
        }

        return convertView;
    }

    private String formatarTempo(Integer tempoSegundos) {
        if (tempoSegundos == null) {
            return "-";
        }
        int min = tempoSegundos / 60;
        int seg = tempoSegundos % 60;

        String textoMin = min + (min == 1 ? " minuto" : " minutos");
        String textoSeg = seg + (seg == 1 ? " segundo" : " segundos");

        if (min > 0 && seg > 0) {
            return textoMin + " e " + textoSeg;
        }
        if (min > 0) {
            return textoMin;
        }
        return textoSeg;
    }

    private String formatarAvaliacao(AvaliacaoDesempenho avaliacao) {
        if (avaliacao == null) return "";
        switch (avaliacao) {
            case EXCELENTE:
                return "Excelente";
            case BOA:
                return "Boa";
            case REGULAR:
                return "Regular";
            case RUIM:
                return "Ruim";
            default:
                return avaliacao.toString();
        }
    }

    private String formatarDataIso(String dataIso) {
        if (dataIso == null || dataIso.isEmpty()) {
            return "";
        }
        String limpo = dataIso.length() >= 19 ? dataIso.substring(0, 19) : dataIso;
        SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        SimpleDateFormat saida = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));
        try {
            Date date = entrada.parse(limpo);
            return date != null ? saida.format(date) : dataIso;
        } catch (ParseException e) {
            return dataIso;
        }
    }
}