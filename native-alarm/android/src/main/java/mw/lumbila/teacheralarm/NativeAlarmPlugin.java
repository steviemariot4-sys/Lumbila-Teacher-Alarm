
package mw.lumbila.teacheralarm;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "NativeAlarm")
public class NativeAlarmPlugin extends Plugin {

    // Start the native Android alarm service.
    private void startAlarmService(
        PluginCall call,
        String school,
        String teacher,
        String subject,
        String form,
        String room,
        String startTime,
        String endTime,
        String reason
    ) {
        try {
            Intent intent = new Intent(
                getContext(),
                AlarmRingingService.class
            );

            intent.setAction("START_ALARM");

            intent.putExtra("school", school);
            intent.putExtra("teacher", teacher);
            intent.putExtra("subject", subject);
            intent.putExtra("form", form);
            intent.putExtra("room", room);
            intent.putExtra("startTime", startTime);
            intent.putExtra("endTime", endTime);
            intent.putExtra("reason", reason);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getContext().startForegroundService(intent);
            } else {
                getContext().startService(intent);
            }

            call.resolve();

        } catch (Exception e) {
            call.reject(
                "Could not start alarm: " + e.getMessage()
            );
        }
    }

    // Manual test alarm with sample lesson information.
    @PluginMethod
    public void startTestAlarm(PluginCall call) {

        startAlarmService(
            call,
            "Lumbila CDSS",
            "Test Teacher",
            "Bible Knowledge",
            "Form 2",
            "Room 4",
            "08:00",
            "08:40",
            "Test lesson alarm"
        );
    }

    // Start an alarm using actual lesson information.
    @PluginMethod
    public void startAlarm(PluginCall call) {

        String school = call.getString(
            "school", "School not provided"
        );

        String teacher = call.getString(
            "teacher", "Teacher not provided"
        );

        String subject = call.getString(
            "subject", "Subject not provided"
        );

        String form = call.getString(
            "form", "Form not provided"
        );

        String room = call.getString(
            "room", "Room not provided"
        );

        String startTime = call.getString(
            "startTime", "Not provided"
        );

        String endTime = call.getString(
            "endTime", "Not provided"
        );

        String reason = call.getString(
            "reason", "Lesson reminder"
        );

        startAlarmService(
            call,
            school,
            teacher,
            subject,
            form,
            room,
            startTime,
            endTime,
            reason
        );
    }

    // Stop the continuous alarm.
    @PluginMethod
    public void stopAlarm(PluginCall call) {

        try {
            Intent intent = new Intent(
                getContext(),
                AlarmRingingService.class
            );

            getContext().stopService(intent);

            call.resolve();

        } catch (Exception e) {
            call.reject(
                "Could not stop alarm: " + e.getMessage()
            );
        }
    }

    // Check Android permissions.
    @PluginMethod
    public void checkPermissions(PluginCall call) {

        boolean notifications = true;
        boolean fullScreen = true;
        boolean exactAlarms = true;

        // Android 13 and later: notification permission.
        if (Build.VERSION.SDK_INT >= 33) {

            notifications =
                getContext().checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED;
        }

        // Android 14 and later: full-screen intent access.
        if (Build.VERSION.SDK_INT >= 34) {

            NotificationManager manager =
                getContext().getSystemService(
                    NotificationManager.class
                );

            fullScreen = manager != null &&
                manager.canUseFullScreenIntent();
        }

        // Android 12 and later: exact alarm access.
        if (Build.VERSION.SDK_INT >= 31) {

            AlarmManager alarmManager =
                getContext().getSystemService(
                    AlarmManager.class
                );

            exactAlarms = alarmManager != null &&
                alarmManager.canScheduleExactAlarms();
        }

        JSObject result = new JSObject();

        result.put("notifications", notifications);
        result.put("fullScreen", fullScreen);
        result.put("exactAlarms", exactAlarms);

        call.resolve(result);
    }

    // Open full-screen alarm permission settings.
    @PluginMethod
    public void openFullScreenSettings(PluginCall call) {

        try {

            Intent intent;

            if (Build.VERSION.SDK_INT >= 34) {

                intent = new Intent(
                    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    Uri.parse(
                        "package:" + getContext().getPackageName()
                    )
                );

            } else {

                intent = new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse(
                        "package:" + getContext().getPackageName()
                    )
                );
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            getContext().startActivity(intent);

            call.resolve();

        } catch (Exception e) {

            call.reject(
                "Could not open full-screen settings: "
                + e.getMessage()
            );
        }
    }

    // Open exact alarm permission settings.
    @PluginMethod
    public void openExactAlarmSettings(PluginCall call) {

        try {

            Intent intent;

            if (Build.VERSION.SDK_INT >= 31) {

                intent = new Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse(
                        "package:" + getContext().getPackageName()
                    )
                );

            } else {

                intent = new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse(
                        "package:" + getContext().getPackageName()
                    )
                );
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            getContext().startActivity(intent);

            call.resolve();

        } catch (Exception e) {

            call.reject(
                "Could not open exact alarm settings: "
                + e.getMessage()
            );
        }
    }

    // Open general application settings.
    @PluginMethod
    public void openAppSettings(PluginCall call) {

        try {

            Intent intent = new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse(
                    "package:" + getContext().getPackageName()
                )
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            getContext().startActivity(intent);

            call.resolve();

        } catch (Exception e) {

            call.reject(
                "Could not open app settings: "
                + e.getMessage()
            );
        }
    }
}
