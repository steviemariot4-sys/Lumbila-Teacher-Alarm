
package mw.lumbila.teacheralarm;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class AlarmActivity extends Activity {

    private TextView detailText(String label, String value) {
        TextView text = new TextView(this);
        text.setText(label + ": " + value);
        text.setTextColor(Color.WHITE);
        text.setTextSize(18);
        text.setPadding(0, 10, 0, 10);
        return text;
    }

    private String getDetail(Bundle extras, String key) {
        if (extras == null) return "Not provided";

        String value = extras.getString(key);
        return value == null || value.trim().isEmpty()
            ? "Not provided"
            : value;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            );
        }

        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        Bundle extras = getIntent().getExtras();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setPadding(28, 35, 28, 35);
        layout.setBackgroundColor(Color.rgb(12, 35, 75));

        TextView heading = new TextView(this);
        heading.setText("LUMBILA");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(32);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setGravity(Gravity.CENTER);
        layout.addView(heading);

        TextView subheading = new TextView(this);
        subheading.setText("TEACHER ALARM");
        subheading.setTextColor(Color.rgb(255, 193, 7));
        subheading.setTextSize(20);
        subheading.setGravity(Gravity.CENTER);
        subheading.setPadding(0, 8, 0, 25);
        layout.addView(subheading);

        TextView alert = new TextView(this);
        alert.setText("LESSON ALERT");
        alert.setTextColor(Color.WHITE);
        alert.setTextSize(24);
        alert.setTypeface(null, Typeface.BOLD);
        alert.setGravity(Gravity.CENTER);
        alert.setPadding(0, 10, 0, 20);
        layout.addView(alert);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);

        details.addView(detailText("School", getDetail(extras, "school")));
        details.addView(detailText("Teacher", getDetail(extras, "teacher")));
        details.addView(detailText("Subject", getDetail(extras, "subject")));
        details.addView(detailText("Form", getDetail(extras, "form")));
        details.addView(detailText("Room", getDetail(extras, "room")));
        details.addView(detailText("Start time", getDetail(extras, "startTime")));
        details.addView(detailText("End time", getDetail(extras, "endTime")));
        details.addView(detailText("Reason", getDetail(extras, "reason")));

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(details);

        layout.addView(
            scrollView,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1
            )
        );

        Button stopButton = new Button(this);
        stopButton.setText("STOP ALARM");
        stopButton.setTextSize(23);
        stopButton.setTypeface(null, Typeface.BOLD);
        stopButton.setTextColor(Color.WHITE);
        stopButton.setBackgroundColor(Color.rgb(190, 25, 25));
        stopButton.setPadding(20, 20, 20, 20);

        stopButton.setOnClickListener(view -> {
            Intent stopIntent = new Intent(
                AlarmActivity.this,
                AlarmRingingService.class
            );

            stopService(stopIntent);
            finish();
        });

        layout.addView(
            stopButton,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        );

        setContentView(layout);
    }
}
