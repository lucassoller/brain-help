package com.brain.help.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        acordarTela(context);

        int tela = intent.getIntExtra("tela", 0);
        if (tela == 1) {
            AlarmSender.reagendarProximaDoseMedicamento(context, intent);
        }

        Intent serviceIntent = new Intent(context, AlarmSoundService.class);
        serviceIntent.putExtra("titulo", intent.getStringExtra("titulo"));
        serviceIntent.putExtra("texto", intent.getStringExtra("texto"));
        serviceIntent.putExtra("tela", tela);
        serviceIntent.putExtra("id", intent.getIntExtra("id", 1));
        serviceIntent.putExtra("tarefaId", intent.getLongExtra("tarefaId", -1L));
        serviceIntent.putExtra("medicamentoId", intent.getLongExtra("medicamentoId", -1L));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }

    private void acordarTela(Context context) {
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (pm != null && !pm.isInteractive()) {
                PowerManager.WakeLock wakeLock = pm.newWakeLock(
                        PowerManager.FULL_WAKE_LOCK
                                | PowerManager.ACQUIRE_CAUSES_WAKEUP
                                | PowerManager.ON_AFTER_RELEASE,
                        "BrainHelp:AlarmWakeLock"
                );
                wakeLock.acquire(10_000L);
            }
        } catch (Exception ignored) {
        }
    }
}