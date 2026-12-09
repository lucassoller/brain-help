package com.brain.help.adapter;

import android.app.Activity;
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
import com.brain.help.model.dto.medicamento.MedicamentoResponseDTO;
import com.brain.help.model.enumerated.Frequencia;
import com.brain.help.model.enumerated.Medida;
import com.brain.help.model.enumerated.StatusMedicamento;
import com.brain.help.util.AlarmSender;
import com.brain.help.util.BitmapUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MedicamentosAdapter extends ArrayAdapter<MedicamentoResponseDTO> {

    private final Context context;

    public MedicamentosAdapter(Context context, int resource, List<MedicamentoResponseDTO> medicamentos) {
        super(context, resource, medicamentos);
        this.context = context;
    }

    private static class ViewHolder {
        ImageView ivFoto;
        TextView tvTitulo;
        TextView tvBadgeStatus;
        TextView tvQuantidade;
        TextView tvFrequencia;
        TextView tvHorario;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        MedicamentoResponseDTO medicamento = getItem(position);
        LayoutInflater mInflater = (LayoutInflater) context.getSystemService(Activity.LAYOUT_INFLATER_SERVICE);

        if (convertView == null) {
            convertView = mInflater.inflate(R.layout.list_medicamentos, parent, false);
            holder = new ViewHolder();
            holder.tvTitulo = convertView.findViewById(R.id.tv_titulo);
            holder.tvBadgeStatus = convertView.findViewById(R.id.tv_badge_status);
            holder.tvQuantidade = convertView.findViewById(R.id.tv_quantidade);
            holder.tvFrequencia = convertView.findViewById(R.id.tv_frequencia);
            holder.tvHorario = convertView.findViewById(R.id.tv_horario);
            holder.ivFoto = convertView.findViewById(R.id.iv_foto);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        if (medicamento == null) {
            return convertView;
        }

        holder.tvTitulo.setText(medicamento.getNomeMedicamento());
        holder.tvFrequencia.setText("Frequência: " + formatarFrequencia(medicamento.getFrequencia()));
        holder.tvQuantidade.setText("Quantidade: " + medicamento.getQuantidade() + " " + formatarMedida(medicamento.getMedida()));

        boolean encerrado = medicamento.getStatusMedicamento() == StatusMedicamento.ENCERRADO;
        long proximoMillis = encerrado ? 0L : AlarmSender.calcularProximoDisparoMedicamento(medicamento);

        if (!encerrado && proximoMillis > 0L) {
            holder.tvBadgeStatus.setText("Em andamento");
            holder.tvBadgeStatus.setBackgroundResource(R.drawable.button_corner_purple);

            SimpleDateFormat sdfBr = new SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", new Locale("pt", "BR"));
            holder.tvHorario.setText("Próxima dose: " + sdfBr.format(new Date(proximoMillis)));
        } else {
            holder.tvBadgeStatus.setText("Encerrado");
            holder.tvBadgeStatus.setBackgroundResource(R.drawable.button_corner_red);

            holder.tvHorario.setText("Tratamento encerrado");
        }

        if (medicamento.getFoto() != null && !medicamento.getFoto().isEmpty()) {
            holder.ivFoto.setImageBitmap(BitmapUtils.base64ToBitmap(medicamento.getFoto()));
        } else {
            holder.ivFoto.setImageResource(R.drawable.sem_foto);
        }

        return convertView;
    }

    public static String formatarFrequencia(Frequencia frequencia) {
        if (frequencia == null) return "-";
        switch (frequencia) {
            case A_CADA_4_HORAS:
                return "A cada 4 horas";
            case A_CADA_6_HORAS:
                return "A cada 6 horas";
            case A_CADA_8_HORAS:
                return "A cada 8 horas";
            case A_CADA_12_HORAS:
                return "A cada 12 horas";
            case DIARIA:
                return "Diária (1x ao dia)";
            case SEMANAL:
                return "Semanal";
            case MENSAL:
                return "Mensal";
            default:
                return frequencia.name();
        }
    }

    public static String formatarMedida(Medida medida) {
        if (medida == null) return "";
        switch (medida) {
            case ML:
                return "mL";
            case L:
                return "L";
            case MG:
                return "mg";
            case G:
                return "g";
            case GOTAS:
                return "gotas";
            case COMPRIMIDOS:
                return "comprimidos";
            case CAPSULAS:
                return "cápsulas";
            default:
                return medida.name();
        }
    }
}