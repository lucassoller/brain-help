package com.brain.help.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.brain.help.activity.TelaTarefasActivity;
import com.brain.help.model.Medicamento;
import com.brain.help.model.dto.tarefa.TarefaResponseDTO;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AlarmSender {

    private static final int OFFSET_TAREFA = 100000;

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

    private static long parseIsoParaMillis(String dataIso) {
        String limpo = dataIso.length() >= 19 ? dataIso.substring(0, 19) : dataIso;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        try {
            Date date = sdf.parse(limpo);
            return date != null ? date.getTime() : -1L;
        } catch (ParseException e) {
            return -1L;
        }
    }

    public static void agendarMedicamento(Context context, Medicamento medicamento) {
        AlarmManager alarmMgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmMgr == null) return;

        Intent intent = new Intent(context, AlarmReceiver.class);
        int code = (int) new Date().getTime();

        intent.putExtra("titulo", "Está na hora de consumir seu medicamento");
        intent.putExtra("texto", "Consumir " + medicamento.getQuantidade() + " " + medicamento.getMedida() + " de " + medicamento.getNomeMedicamento());
        intent.putExtra("id", code);
        intent.putExtra("tela", 1);

        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent alarmIntent = PendingIntent.getBroadcast(context, code, intent, flags);

        if (alarmIntent != null) {
            alarmMgr.cancel(alarmIntent);
        }

        switch (medicamento.getFrequencia()) {
            case QUATRO:
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, medicamento.getHorario().getTime(), AlarmManager.INTERVAL_HOUR * 4, alarmIntent);
                break;
            case SEIS:
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, medicamento.getHorario().getTime(), AlarmManager.INTERVAL_HOUR * 6, alarmIntent);
                break;
            case OITO:
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, medicamento.getHorario().getTime(), AlarmManager.INTERVAL_HOUR * 8, alarmIntent);
                break;
            case DOZE:
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, medicamento.getHorario().getTime(), AlarmManager.INTERVAL_HALF_DAY, alarmIntent);
                break;
            case DIARIA:
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, medicamento.getHorario().getTime(), AlarmManager.INTERVAL_DAY, alarmIntent);
                break;
            case SEMANAL:
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, medicamento.getHorario().getTime(), AlarmManager.INTERVAL_DAY * 7, alarmIntent);
                break;
            case MENSAL:
                alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, medicamento.getHorario().getTime(), AlarmManager.INTERVAL_DAY * 30, alarmIntent);
                break;
        }
    }
}