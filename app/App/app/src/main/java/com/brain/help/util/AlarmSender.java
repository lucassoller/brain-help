package com.brain.help.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.brain.help.activity.TelaMedicamentosActivity;
import com.brain.help.activity.TelaTarefasActivity;
import com.brain.help.adapter.MedicamentosAdapter;
import com.brain.help.model.dto.medicamento.MedicamentoResponseDTO;
import com.brain.help.model.dto.tarefa.TarefaResponseDTO;
import com.brain.help.model.enumerated.Frequencia;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AlarmSender {

    private static final int OFFSET_TAREFA = 100000;
    private static final int OFFSET_MEDICAMENTO = 200000;

    // ==================== TAREFAS ====================

    public static void agendarTarefa(Context context, TarefaResponseDTO tarefa) {
        if (tarefa == null || tarefa.getId() == null) return;

        cancelarTarefa(context, tarefa.getId());

        if (tarefa.getDataPrevista() == null || tarefa.getDataPrevista().isBlank()) {
            return;
        }

        long triggerAtMillis = parseIsoParaMillis(tarefa.getDataPrevista());
        if (triggerAtMillis <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmMgr == null) return;

        int code = OFFSET_TAREFA + tarefa.getId().intValue();
        Intent intent = criarIntentTarefa(context, tarefa.getId(), tarefa.getTarefa(), code);

        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent alarmIntent = PendingIntent.getBroadcast(context, code, intent, flags);

        Intent showIntent = new Intent(context, TelaTarefasActivity.class);
        PendingIntent showPendingIntent = PendingIntent.getActivity(context, code, showIntent, flags);

        AlarmManager.AlarmClockInfo alarmClockInfo = new AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent);
        alarmMgr.setAlarmClock(alarmClockInfo, alarmIntent);
    }

    public static void cancelarTarefa(Context context, Long tarefaId) {
        if (tarefaId == null) return;

        AlarmManager alarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmMgr == null) return;

        int code = OFFSET_TAREFA + tarefaId.intValue();
        Intent intent = criarIntentTarefa(context, tarefaId, "", code);

        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_NO_CREATE;

        PendingIntent alarmIntent = PendingIntent.getBroadcast(context, code, intent, flags);
        if (alarmIntent != null) {
            alarmMgr.cancel(alarmIntent);
            alarmIntent.cancel();
        }
    }

    private static Intent criarIntentTarefa(Context context, Long tarefaId, String tituloTarefa, int code) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("titulo", "Está na hora de realizar sua tarefa");
        intent.putExtra("texto", tituloTarefa);
        intent.putExtra("tarefaId", tarefaId);
        intent.putExtra("id", code);
        intent.putExtra("tela", 2);
        return intent;
    }

    // ==================== MEDICAMENTOS ====================

    public static void agendarMedicamento(Context context, MedicamentoResponseDTO medicamento) {
        if (medicamento == null || medicamento.getId() == null) return;

        cancelarMedicamento(context, medicamento.getId());

        long triggerAtMillis = calcularProximoDisparoMedicamento(medicamento);
        if (triggerAtMillis <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmMgr == null) return;

        int code = OFFSET_MEDICAMENTO + medicamento.getId().intValue();
        String texto = "Consumir " + medicamento.getQuantidade() + " "
                + MedicamentosAdapter.formatarMedida(medicamento.getMedida())
                + " de " + medicamento.getNomeMedicamento();

        Intent intent = criarIntentMedicamento(
                context,
                medicamento.getId(),
                texto,
                medicamento.getDataHoraInicial(),
                medicamento.getDataHoraFinal(),
                medicamento.getFrequencia() != null ? medicamento.getFrequencia().name() : null,
                code
        );

        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent alarmIntent = PendingIntent.getBroadcast(context, code, intent, flags);

        Intent showIntent = new Intent(context, TelaMedicamentosActivity.class);
        PendingIntent showPendingIntent = PendingIntent.getActivity(context, code, showIntent, flags);

        AlarmManager.AlarmClockInfo alarmClockInfo = new AlarmManager.AlarmClockInfo(triggerAtMillis, showPendingIntent);
        alarmMgr.setAlarmClock(alarmClockInfo, alarmIntent);
    }

    public static void reagendarProximaDoseMedicamento(Context context, Intent intentDisparado) {
        long medicamentoId = intentDisparado.getLongExtra("medicamentoId", -1L);
        String texto = intentDisparado.getStringExtra("texto");
        String dataHoraInicial = intentDisparado.getStringExtra("dataHoraInicial");
        String dataHoraFinal = intentDisparado.getStringExtra("dataHoraFinal");
        String frequenciaStr = intentDisparado.getStringExtra("frequencia");

        if (medicamentoId == -1L || dataHoraInicial == null || frequenciaStr == null) return;

        Frequencia frequencia;
        try {
            frequencia = Frequencia.valueOf(frequenciaStr);
        } catch (Exception e) {
            return;
        }

        long proximoMillis = calcularProximoDisparo(dataHoraInicial, dataHoraFinal, frequencia, System.currentTimeMillis() + 5000L);
        if (proximoMillis <= System.currentTimeMillis()) {
            return;
        }

        AlarmManager alarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmMgr == null) return;

        int code = OFFSET_MEDICAMENTO + (int) medicamentoId;
        Intent nextIntent = criarIntentMedicamento(context, medicamentoId, texto, dataHoraInicial, dataHoraFinal, frequenciaStr, code);

        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent alarmIntent = PendingIntent.getBroadcast(context, code, nextIntent, flags);

        Intent showIntent = new Intent(context, TelaMedicamentosActivity.class);
        PendingIntent showPendingIntent = PendingIntent.getActivity(context, code, showIntent, flags);

        alarmMgr.setAlarmClock(new AlarmManager.AlarmClockInfo(proximoMillis, showPendingIntent), alarmIntent);
    }

    public static void cancelarMedicamento(Context context, Long medicamentoId) {
        if (medicamentoId == null) return;

        AlarmManager alarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmMgr == null) return;

        int code = OFFSET_MEDICAMENTO + medicamentoId.intValue();
        Intent intent = criarIntentMedicamento(context, medicamentoId, "", null, null, null, code);

        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_NO_CREATE;

        PendingIntent alarmIntent = PendingIntent.getBroadcast(context, code, intent, flags);
        if (alarmIntent != null) {
            alarmMgr.cancel(alarmIntent);
            alarmIntent.cancel();
        }
    }

    private static Intent criarIntentMedicamento(
            Context context,
            Long medicamentoId,
            String texto,
            String dataHoraInicial,
            String dataHoraFinal,
            String frequencia,
            int code
    ) {
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("titulo", "Está na hora de consumir seu medicamento");
        intent.putExtra("texto", texto);
        intent.putExtra("medicamentoId", medicamentoId);
        intent.putExtra("dataHoraInicial", dataHoraInicial);
        intent.putExtra("dataHoraFinal", dataHoraFinal);
        intent.putExtra("frequencia", frequencia);
        intent.putExtra("id", code);
        intent.putExtra("tela", 1);
        return intent;
    }

    public static long calcularProximoDisparoMedicamento(MedicamentoResponseDTO med) {
        if (med == null || med.getDataHoraInicial() == null || med.getFrequencia() == null) {
            return -1L;
        }
        return calcularProximoDisparo(med.getDataHoraInicial(), med.getDataHoraFinal(), med.getFrequencia(), System.currentTimeMillis());
    }

    public static long calcularProximoDisparo(String dataHoraInicial, String dataHoraFinal, Frequencia frequencia, long referenciaMillis) {
        long inicioMillis = parseIsoParaMillis(dataHoraInicial);
        if (inicioMillis <= 0L) return -1L;

        long fimMillis = (dataHoraFinal != null && !dataHoraFinal.isBlank())
                ? parseIsoParaMillis(dataHoraFinal)
                : Long.MAX_VALUE;

        if (fimMillis > 0L && inicioMillis > fimMillis) {
            return -1L;
        }

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(inicioMillis);

        while (cal.getTimeInMillis() <= referenciaMillis) {
            avancarDose(cal, frequencia);
            if (cal.getTimeInMillis() > fimMillis) {
                return -1L;
            }
        }

        return cal.getTimeInMillis() <= fimMillis ? cal.getTimeInMillis() : -1L;
    }

    private static void avancarDose(Calendar cal, Frequencia frequencia) {
        switch (frequencia) {
            case A_CADA_4_HORAS:
                cal.add(Calendar.HOUR_OF_DAY, 4);
                break;
            case A_CADA_6_HORAS:
                cal.add(Calendar.HOUR_OF_DAY, 6);
                break;
            case A_CADA_8_HORAS:
                cal.add(Calendar.HOUR_OF_DAY, 8);
                break;
            case A_CADA_12_HORAS:
                cal.add(Calendar.HOUR_OF_DAY, 12);
                break;
            case DIARIA:
                cal.add(Calendar.DAY_OF_MONTH, 1);
                break;
            case SEMANAL:
                cal.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case MENSAL:
                cal.add(Calendar.MONTH, 1);
                break;
        }
    }

    public static long parseIsoParaMillis(String dataIso) {
        if (dataIso == null || dataIso.isBlank()) return -1L;
        String limpo = dataIso.length() >= 19 ? dataIso.substring(0, 19) : dataIso + ":00";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        try {
            Date date = sdf.parse(limpo);
            return date != null ? date.getTime() : -1L;
        } catch (ParseException e) {
            return -1L;
        }
    }
}