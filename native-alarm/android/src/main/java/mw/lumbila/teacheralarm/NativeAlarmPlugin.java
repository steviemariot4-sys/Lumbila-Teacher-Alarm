
package mw.lumbila.teacheralarm;

import android.content.Intent;
import android.os.Build;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "NativeAlarm")
public class NativeAlarmPlugin extends Plugin {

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
            call.reject("Could not start alarm: " + e.getMessage());
        }
    }

    // Manual test alarm with sample lesson information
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

    // Start an alarm using actual lesson information
    @PluginMethod
    public void startAlarm(PluginCall call) {

        String school = call.getString("school", "School not provided");
        String teacher = call.getString("teacher", "Teacher not provided");
        String subject = call.getString("subject", "Subject not provided");
        String form = call.getString("form", "Form not provided");
        String room = call.getString("room", "Room not provided");
        String startTime = call.getString("startTime", "Not provided");
        String endTime = call.getString("endTime", "Not provided");
        String reason = call.getString("reason", "Lesson reminder");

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

    // Stop the continuous alarm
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
            call.reject("Could not stop alarm: " + e.getMessage());
        }
    }
}
