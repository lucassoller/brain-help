package com.brain.help.util;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.brain.help.R;
import com.brain.help.activity.TelaHomeActivity;
import com.brain.help.activity.TelaMedicamentosActivity;
import com.brain.help.activity.TelaTarefaCardActivity;
import com.brain.help.activity.TelaTarefasActivity;

public class AlarmReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "brain_help_alarmes_v1";

    private Context context;
    private String titulo;
    private String texto;
    private int tela;
    private int id;
    private long tarefaId;

    @Override
    public void onReceive(Context context, Intent intent) {
        this.context = context;
        this.titulo = intent.getStringExtra("titulo");
        this.texto = intent.getStringExtra("texto");
        this.tela = intent.getIntExtra("tela", 0);
        this.id = intent.getIntExtra("id", 0);
        this.tarefaId = intent.getLongExtra("tarefaId", -1L);
        notificar();
    }

    private void notificar() {
        createNotificationChannel();

        Intent intent;
        if (tela == 1) {
            intent = new Intent(context, TelaMedicamentosActivity.class);
        } else if (tela == 2) {
            if (tarefaId != -1L) {
                intent = new Intent(context, TelaTarefaCardActivity.class);
                intent.putExtra("tarefaId", tarefaId);
            } else {
                intent = new Intent(context, TelaTarefasActivity.class);
            }
        } else {
            intent = new Intent(context, TelaHomeActivity.class);
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int flags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent pendingIntent = PendingIntent.getActivity(context, id, intent, flags);

        Uri alarmSound = Settings.System.DEFAULT_ALARM_ALERT_URI;
        if (alarmSound == null) {
            alarmSound = Settings.System.DEFAULT_NOTIFICATION_URI;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.brain)
                .setContentTitle(titulo != null ? titulo : "Lembrete Brain Help")
                .setContentText(texto != null ? texto : "")
                .setContentIntent(pendingIntent)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVibrate(new long[]{100, 300, 300, 400, 500, 400, 300, 300, 500})
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setLights(Color.WHITE, 2000, 3000)
                .setSound(alarmSound)
                .setAutoCancel(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(id, builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager == null) return;

            Uri alarmSound = Settings.System.DEFAULT_ALARM_ALERT_URI;
            if (alarmSound == null) {
                alarmSound = Settings.System.DEFAULT_NOTIFICATION_URI;
            }

            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build();

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Alarmes de Tarefas e Medicamentos",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Alertas sonoros de tarefas e medicamentos do Brain Help");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{100, 300, 300, 400, 500, 400, 300, 300, 500});
            channel.setSound(alarmSound, audioAttributes);

            notificationManager.createNotificationChannel(channel);
        }
    }
}