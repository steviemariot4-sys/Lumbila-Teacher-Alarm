
package mw.lumbila.teacheralarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class AlarmRingingService extends Service {

    private static final String CHANNEL_ID = "teacher_alarm_channel";
    private static final int NOTIFICATION_ID = 101;

    private MediaPlayer mediaPlayer;
    private Vibrator vibrator;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        if (intent != null && "STOP_ALARM".equals(intent.getAction())) {
            stopRinging();
            stopForeground(true);
            stopSelf();
            return START_NOT_STICKY;
        }

        Intent alarmScreenIntent = new Intent(
            this,
            AlarmActivity.class
        );

        if (intent != null && intent.getExtras() != null) {
            alarmScreenIntent.putExtras(intent.getExtras());
        }

        alarmScreenIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK |
            Intent.FLAG_ACTIVITY_CLEAR_TOP |
            Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        PendingIntent fullScreenPendingIntent =
            PendingIntent.getActivity(
                this,
                102,
                alarmScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                    (Build.VERSION.SDK_INT >= 23
                        ? PendingIntent.FLAG_IMMUTABLE
                        : 0)
            );

        Intent stopIntent = new Intent(
            this,
            AlarmRingingService.class
        );

        stopIntent.setAction("STOP_ALARM");

        PendingIntent stopPendingIntent = PendingIntent.getService(
            this,
            100,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT |
                (Build.VERSION.SDK_INT >= 23
                    ? PendingIntent.FLAG_IMMUTABLE
                    : 0)
        );

        Notification.Builder builder =
            new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Lumbila Teacher Alarm")
                .setContentText(
                    "Your lesson alarm is ringing. Press STOP to silence it."
                )
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setCategory(Notification.CATEGORY_ALARM)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setPriority(Notification.PRIORITY_MAX)
                .setOngoing(true)
                .setAutoCancel(false)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .addAction(
                    android.R.drawable.ic_media_pause,
                    "STOP ALARM",
                    stopPendingIntent
                );

        Notification notification = builder.build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                android.content.pm.ServiceInfo
                    .FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            );
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }

        startRinging();

        return START_STICKY;
    }

    private void startRinging() {
        try {
            if (mediaPlayer != null) {
                stopRinging();
            }

            mediaPlayer = new MediaPlayer();

            mediaPlayer.setDataSource(
                this,
                RingtoneManager.getDefaultUri(
                    RingtoneManager.TYPE_ALARM
                )
            );

            mediaPlayer.setAudioAttributes(
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_SONIFICATION
                    )
                    .build()
            );

            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
            mediaPlayer.start();

            vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);

            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(
                            new long[]{0, 1000, 500},
                            0
                        )
                    );
                } else {
                    vibrator.vibrate(
                        new long[]{0, 1000, 500},
                        0
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopRinging() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }

            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (vibrator != null) {
            vibrator.cancel();
            vibrator = null;
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Teacher Lesson Alarms",
                NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription(
                "Full-screen continuous ringing for teacher lessons"
            );

            channel.setLockscreenVisibility(
                Notification.VISIBILITY_PUBLIC
            );

            NotificationManager manager =
                getSystemService(NotificationManager.class);

            manager.createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        stopRinging();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
