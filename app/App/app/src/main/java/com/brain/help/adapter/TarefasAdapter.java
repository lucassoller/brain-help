package com.brain.help.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.brain.help.R;
import com.brain.help.model.dto.tarefa.TarefaResponseDTO;
import com.brain.help.model.enumerated.StatusTarefa;
import com.brain.help.util.AppUtils;

import java.util.List;

public class TarefasAdapter extends ArrayAdapter<TarefaResponseDTO> {

    public interface OnAcaoStatusClickListener {
        void onConcluirClick(TarefaResponseDTO tarefa);
        void onReabrirClick(TarefaResponseDTO tarefa);
    }

    private final Context context;
    private final OnAcaoStatusClickListener statusListener;

    public TarefasAdapter(@NonNull Context context, int resource, @NonNull List<TarefaResponseDTO> tarefas,
                          OnAcaoStatusClickListener statusListener) {
        super(context, resource, tarefas);
        this.context = context;
        this.statusListener = statusListener;
    }

    private static class ViewHolder {
        TextView tvTitulo;
        TextView tvBadgeStatus;
        TextView tvData;
        ImageButton ibAcaoStatus;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        TarefaResponseDTO tarefa = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_tarefas, parent, false);
            holder = new ViewHolder();
            holder.tvTitulo = convertView.findViewById(R.id.tv_titulo);
            holder.tvBadgeStatus = convertView.findViewById(R.id.tv_badge_status);
            holder.tvData = convertView.findViewById(R.id.tv_data);
            holder.ibAcaoStatus = convertView.findViewById(R.id.ib_concluir_tarefa);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (tarefa != null) {
            holder.tvTitulo.setText(tarefa.getTarefa());

            StatusTarefa status = tarefa.getStatusTarefa();
            boolean concluida = status == StatusTarefa.CONCLUIDA;
            boolean atrasada = status == StatusTarefa.ATRASADA;

            if (concluida) {
                holder.tvBadgeStatus.setText("Concluída");
                holder.tvBadgeStatus.setBackgroundResource(R.drawable.button_corner_purple);

                String dataFim = AppUtils.formatarDataHoraIso(tarefa.getDataFinalizacao());
                holder.tvData.setText(dataFim.isEmpty() ? "Concluída" : "Concluída em: " + dataFim);

                holder.ibAcaoStatus.setImageResource(R.drawable.checked);
                holder.ibAcaoStatus.setContentDescription("Reabrir tarefa");
                holder.ibAcaoStatus.setOnClickListener(v -> {
                    if (statusListener != null) {
                        statusListener.onReabrirClick(tarefa);
                    }
                });
            } else {
                if (atrasada) {
                    holder.tvBadgeStatus.setText("Atrasada");
                    holder.tvBadgeStatus.setBackgroundResource(R.drawable.button_corner_red);
                } else {
                    holder.tvBadgeStatus.setText("Pendente");
                    holder.tvBadgeStatus.setBackgroundResource(R.drawable.button_corner_purple);
                }

                String dataPrevista = AppUtils.formatarDataHoraIso(tarefa.getDataPrevista());
                if (!dataPrevista.isEmpty()) {
                    holder.tvData.setText((atrasada ? "Venceu em: " : "Prevista para: ") + dataPrevista);
                } else {
                    String dataCriacao = AppUtils.formatarDataHoraIso(tarefa.getDataCriacao());
                    holder.tvData.setText(dataCriacao.isEmpty() ? "" : "Criada em: " + dataCriacao);
                }

                holder.ibAcaoStatus.setImageResource(R.drawable.unchecked);
                holder.ibAcaoStatus.setContentDescription("Concluir tarefa");
                holder.ibAcaoStatus.setOnClickListener(v -> {
                    if (statusListener != null) {
                        statusListener.onConcluirClick(tarefa);
                    }
                });
            }
        }

        return convertView;
    }
}