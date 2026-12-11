package com.brain.help.util;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.brain.help.R;
import com.brain.help.activity.TelaAlarmeActivity;

public class AlarmSoundService extends Service {

    public static final String ACTION_STOP = "com.brain.help.ACTION_STOP_ALARM";
    private static final String CHANNEL_ID = "brain_help_despertador_v2";

    private MediaPlayer mediaPlayer;
    private Vibrator vibrator;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            pararTudo();
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }

        String titulo = intent != null ? intent.getStringExtra("titulo") : "Alarme Brain Help";
        String texto = intent != null ? intent.getStringExtra("texto") : "";
        int tela = intent != null ? intent.getIntExtra("tela", 0) : 0;
        int id = intent != null ? intent.getIntExtra("id", 1) : 1;
        long tarefaId = intent != null ? intent.getLongExtra("tarefaId", -1L) : -1L;
        long medicamentoId = intent != null ? intent.getLongExtra("medicamentoId", -1L) : -1L;

        createNotificationChannel();

        Intent fullScreenIntent = new Intent(this, TelaAlarmeActivity.class);
        fullScreenIntent.putExtra("titulo", titulo);
        fullScreenIntent.putExtra("texto", texto);
        fullScreenIntent.putExtra("tela", tela);
        fullScreenIntent.putExtra("id", id);
        fullScreenIntent.putExtra("tarefaId", tarefaId);
        fullScreenIntent.putExtra("medicamentoId", medicamentoId);
        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        int piFlags = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                : PendingIntent.FLAG_UPDATE_CURRENT;

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(this, id, fullScreenIntent, piFlags);

        Intent stopIntent = new Intent(this, AlarmSoundService.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPendingIntent = PendingIntent.getService(
                this,
                300000 + Math.abs(id),
                stopIntent,
                piFlags
        );

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.brain)
                .setContentTitle(titulo != null ? titulo : "Alarme Brain Help")
                .setContentText(texto != null ? texto : "")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setLights(Color.WHITE, 2000, 3000)
                .setContentIntent(fullScreenPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .addAction(android.R.drawable.ic_media_pause, "Parar Alarme", stopPendingIntent)
                .setOngoing(true)
                .build();

        startForeground(id == 0 ? 1 : id, notification);
        iniciarSomEVibracao();

        try {
            startActivity(fullScreenIntent);
        } catch (Exception ignored) {
        }

        return START_NOT_STICKY;
    }

    private void iniciarSomEVibracao() {
        pararTudo();
        try {
            Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            if (alarmUri == null) {
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(this, alarmUri);
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                VibratorManager vm = (VibratorManager) getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vm != null) vibrator = vm.getDefaultVibrator();
            } else {
                vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                long[] pattern = {0, 600, 400, 600, 400};
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
                } else {
                    vibrator.vibrate(pattern, 0);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void pararTudo() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) mediaPlayer.stop();
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
        if (vibrator != null) {
            try {
                vibrator.cancel();
            } catch (Exception ignored) {
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm == null) return;

            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Despertador Brain Help",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Toque contínuo de alarme do Brain Help");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            channel.setBypassDnd(true);
            channel.setSound(null, null);
            nm.createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        pararTudo();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}