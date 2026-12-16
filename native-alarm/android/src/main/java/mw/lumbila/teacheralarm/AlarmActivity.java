
package mw.lumbila.teacheralarm;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.animation.ValueAnimator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.util.TypedValue;

public class AlarmActivity extends Activity {

    private ValueAnimator clockAnimator;

    private int navy = Color.rgb(12, 35, 75);
    private int cardBlue = Color.rgb(25, 57, 99);
    private int gold = Color.rgb(255, 193, 7);
    private int white = Color.WHITE;
    private int red = Color.rgb(190, 25, 25);

    private int dp(float value) {
        return (int) TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            getResources().getDisplayMetrics()
        );
    }

    private String getDetail(Bundle extras, String key) {
        if (extras == null) return "Not provided";

        String value = extras.getString(key);

        return value == null || value.trim().isEmpty()
            ? "Not provided"
            : value;
    }

    private GradientDrawable roundedBackground(
        int color,
        int radius
    ) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    private TextView makeText(
        String value,
        int size,
        int color,
        boolean bold
    ) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        return text;
    }

    private LinearLayout createDetailCard(
        String label,
        String value
    ) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackground(roundedBackground(cardBlue, 14));

        TextView heading = makeText(
            label.toUpperCase(),
            11,
            gold,
            true
        );

        TextView detail = makeText(
            value,
            16,
            white,
            true
        );

        detail.setPadding(0, dp(5), 0, 0);

        card.addView(heading);
        card.addView(detail);

        return card;
    }

    private void addCardRow(
        LinearLayout container,
        String labelOne,
        String valueOne,
        String labelTwo,
        String valueTwo
    ) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout.LayoutParams rowParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );

        rowParams.bottomMargin = dp(10);

        LinearLayout.LayoutParams cardParams =
            new LinearLayout.LayoutParams(
                0,
                dp(82),
                1
            );

        LinearLayout first = createDetailCard(
            labelOne,
            valueOne
        );

        LinearLayout second = createDetailCard(
            labelTwo,
            valueTwo
        );

        row.addView(first, cardParams);

        LinearLayout.LayoutParams secondParams =
            new LinearLayout.LayoutParams(
                0,
                dp(82),
                1
            );

        secondParams.leftMargin = dp(10);

        row.addView(second, secondParams);

        container.addView(row, rowParams);
    }

    private void addSingleCard(
        LinearLayout container,
        String label,
        String value
    ) {
        LinearLayout card = createDetailCard(label, value);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(75)
            );

        params.bottomMargin = dp(10);

        container.addView(card, params);
    }

    private class AlarmClockView extends View {

        private Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float shakeAngle = 0;

        public AlarmClockView() {
            super(AlarmActivity.this);
            startClockAnimation();
        }

        private void startClockAnimation() {
            clockAnimator = ValueAnimator.ofFloat(-9f, 9f);
            clockAnimator.setDuration(180);
            clockAnimator.setRepeatCount(ValueAnimator.INFINITE);
            clockAnimator.setRepeatMode(ValueAnimator.REVERSE);

            clockAnimator.addUpdateListener(animation -> {
                shakeAngle = (float) animation.getAnimatedValue();
                invalidate();
            });

            clockAnimator.start();
        }

        private void drawCircle(
            Canvas canvas,
            float x,
            float y,
            float radius,
            int color
        ) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y, radius, paint);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;

            canvas.save();
            canvas.rotate(shakeAngle, centerX, centerY);

            // Alarm bells
            paint.setColor(gold);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(7));
            paint.setStrokeCap(Paint.Cap.ROUND);

            RectF leftBell = new RectF(
                centerX - dp(62),
                centerY - dp(45),
                centerX - dp(28),
                centerY - dp(10)
            );

            RectF rightBell = new RectF(
                centerX + dp(28),
                centerY - dp(45),
                centerX + dp(62),
                centerY - dp(10)
            );

            canvas.drawArc(leftBell, 190, 160, false, paint);
            canvas.drawArc(rightBell, 190, 160, false, paint);

            // Clock body
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(white);

            canvas.drawCircle(
                centerX,
                centerY,
                dp(48),
                paint
            );

            // Clock face
            paint.setColor(navy);
            canvas.drawCircle(
                centerX,
                centerY,
                dp(41),
                paint
            );

            // Clock hands
            paint.setColor(gold);
            paint.setStrokeWidth(dp(5));
            paint.setStrokeCap(Paint.Cap.ROUND);

            canvas.drawLine(
                centerX,
                centerY,
                centerX,
                centerY - dp(23),
                paint
            );

            canvas.drawLine(
                centerX,
                centerY,
                centerX + dp(19),
                centerY + dp(12),
                paint
            );

            drawCircle(canvas, centerX, centerY, dp(5), gold);

            // Clock legs
            paint.setColor(white);
            paint.setStrokeWidth(dp(6));

            canvas.drawLine(
                centerX - dp(20),
                centerY + dp(43),
                centerX - dp(30),
                centerY + dp(57),
                paint
            );

            canvas.drawLine(
                centerX + dp(20),
                centerY + dp(43),
                centerX + dp(30),
                centerY + dp(57),
                paint
            );

            // Alarm bell hammers
            paint.setColor(gold);
            canvas.drawLine(
                centerX - dp(45),
                centerY - dp(48),
                centerX - dp(53),
                centerY - dp(58),
                paint
            );

            canvas.drawLine(
                centerX + dp(45),
                centerY - dp(48),
                centerX + dp(53),
                centerY - dp(58),
                paint
            );

            canvas.restore();
        }

        @Override
        protected void onDetachedFromWindow() {
            if (clockAnimator != null) {
                clockAnimator.cancel();
                clockAnimator = null;
            }

            super.onDetachedFromWindow();
        }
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

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(navy);
        root.setPadding(dp(18), dp(12), dp(18), dp(12));

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);

        // Branding
        TextView heading = makeText(
            "LUMBILA",
            30,
            white,
            true
        );

        heading.setGravity(Gravity.CENTER);
        content.addView(heading);

        TextView subheading = makeText(
            "TEACHER ALARM",
            15,
            gold,
            true
        );

        subheading.setGravity(Gravity.CENTER);
        subheading.setPadding(0, dp(2), 0, dp(4));
        content.addView(subheading);

        TextView alert = makeText(
            "LESSON ALERT",
            21,
            white,
            true
        );

        alert.setGravity(Gravity.CENTER);
        alert.setPadding(0, dp(5), 0, 0);
        content.addView(alert);

        TextView ringing = makeText(
            "●  RINGING NOW",
            13,
            gold,
            true
        );

        ringing.setGravity(Gravity.CENTER);
        ringing.setPadding(0, dp(3), 0, 0);
        content.addView(ringing);

        // Animated alarm clock
        AlarmClockView clock = new AlarmClockView();

        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(
                dp(180),
                dp(145)
            );

        clockParams.gravity = Gravity.CENTER;
        content.addView(clock, clockParams);

        TextView instruction = makeText(
            "YOUR LESSON IS ABOUT TO BEGIN",
            13,
            white,
            true
        );

        instruction.setGravity(Gravity.CENTER);
        instruction.setPadding(0, 0, 0, dp(14));
        content.addView(instruction);

        // Lesson information cards
        addCardRow(
            content,
            "School",
            getDetail(extras, "school"),
            "Teacher",
            getDetail(extras, "teacher")
        );

        addCardRow(
            content,
            "Subject",
            getDetail(extras, "subject"),
            "Form",
            getDetail(extras, "form")
        );

        addCardRow(
            content,
            "Room",
            getDetail(extras, "room"),
            "Start time",
            getDetail(extras, "startTime")
        );

        addSingleCard(
            content,
            "End time",
            getDetail(extras, "endTime")
        );

        addSingleCard(
            content,
            "Reason",
            getDetail(extras, "reason")
        );

        TextView footer = makeText(
            "LUMBILA EDUCATION MANAGEMENT SYSTEM",
            10,
            gold,
            true
        );

        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(8), 0, dp(12));
        content.addView(footer);

        scrollView.addView(content);

        root.addView(
            scrollView,
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1
            )
        );

        // STOP ALARM button
        Button stopButton = new Button(this);

        stopButton.setText("STOP ALARM");
        stopButton.setTextSize(20);
        stopButton.setTypeface(null, Typeface.BOLD);
        stopButton.setTextColor(white);
        stopButton.setAllCaps(true);
        stopButton.setBackground(
            roundedBackground(red, 16)
        );

        stopButton.setOnClickListener(view -> {
            Intent stopIntent = new Intent(
                AlarmActivity.this,
                AlarmRingingService.class
            );

            stopService(stopIntent);
            finish();
        });

        LinearLayout.LayoutParams stopParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(62)
            );

        stopParams.topMargin = dp(8);

        root.addView(stopButton, stopParams);

        setContentView(root);
    }

    @Override
    protected void onDestroy() {
        if (clockAnimator != null) {
            clockAnimator.cancel();
            clockAnimator = null;
        }

        super.onDestroy();
    }
}
