
package mw.lumbila.teacheralarm;

import android.content.Intent;
import android.os.Build;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "NativeAlarm")
public class NativeAlarmPlugin extends Plugin {

    @PluginMethod
    public void startTestAlarm(PluginCall call) {
        try {
            Intent intent = new Intent(
                getContext(),
                AlarmRingingService.class
            );

            intent.setAction("START_ALARM");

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
