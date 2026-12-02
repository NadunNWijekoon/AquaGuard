package com.aquaguard;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Activity {
    private static final int INK = 0xFF152A35;
    private static final int MUTED = 0xFF738591;
    private static final int TEAL = 0xFF087E8B;
    private static final int BG = 0xFFF4F7FB;

    private final List<Integer> history = new ArrayList<>();
    private int level = 68;
    private int lowThreshold = 20;
    private int fullThreshold = 90;
    private int simulationStep = 0;
    private TankGaugeView gauge;
    private TextView levelValue;
    private TextView levelStatus;
    private TextView levelDescription;
    private TextView updatedAt;
    private TextView alertText;
    private HistoryChartView chart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        history.add(84);
        history.add(82);
        history.add(79);
        history.add(77);
        history.add(73);
        history.add(71);
        history.add(level);
        lowThreshold = getPreferences(MODE_PRIVATE).getInt("low_threshold", 20);
        fullThreshold = getPreferences(MODE_PRIVATE).getInt("full_threshold", 90);
        showDashboard();
    }

    private void showDashboard() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(12), dp(20), dp(28));
        scroll.addView(page);

        page.addView(buildHeader(), margin(0, 0, 0, 20));
        page.addView(buildLevelCard(), margin(0, 0, 0, 14));
        page.addView(buildStatsRow(), margin(0, 0, 0, 14));
        page.addView(buildHistoryCard(), margin(0, 0, 0, 14));
        page.addView(buildAlertCard(), margin(0, 0, 0, 14));
        page.addView(buildFooter());
        setContentView(scroll);
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView logo = text("A", 21, 0xFFFFFFFF, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(round(TEAL, 16));
        header.addView(logo, new LinearLayout.LayoutParams(dp(46), dp(46)));

        LinearLayout titleBlock = new LinearLayout(this);
        titleBlock.setOrientation(LinearLayout.VERTICAL);
        titleBlock.setPadding(dp(12), 0, 0, 0);
        titleBlock.addView(text("AquaGuard", 20, INK, true));
        TextView subtitle = text("SMART WATER MONITOR", 10, MUTED, true);
        subtitle.setLetterSpacing(0.08f);
        titleBlock.addView(subtitle);
        header.addView(titleBlock, new LinearLayout.LayoutParams(0, -2, 1));

        TextView settings = text("SETTINGS", 11, TEAL, true);
        settings.setGravity(Gravity.CENTER);
        settings.setPadding(dp(12), dp(10), dp(12), dp(10));
        settings.setBackground(round(0xFFE4F2F3, 18));
        settings.setOnClickListener(v -> showThresholdDialog());
        header.addView(settings);
        return header;
    }

    private View buildLevelCard() {
        LinearLayout card = card();
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        TextView label = text("CURRENT TANK LEVEL", 11, MUTED, true);
        label.setLetterSpacing(0.08f);
        heading.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        TextView demo = text("DEMO MODE", 10, 0xFFAA6B18, true);
        demo.setPadding(dp(9), dp(6), dp(9), dp(6));
        demo.setBackground(round(0xFFFFF1D9, 20));
        heading.addView(demo);
        card.addView(heading);

        LinearLayout levelRow = new LinearLayout(this);
        levelRow.setGravity(Gravity.CENTER_VERTICAL);
        levelRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout valueBlock = new LinearLayout(this);
        valueBlock.setOrientation(LinearLayout.VERTICAL);
        levelValue = text("", 42, INK, true);
        valueBlock.addView(levelValue);
        levelStatus = text("", 13, TEAL, true);
        levelStatus.setPadding(0, dp(3), 0, 0);
        valueBlock.addView(levelStatus);
        levelDescription = text("", 12, MUTED, false);
        levelDescription.setPadding(0, dp(5), 0, 0);
        valueBlock.addView(levelDescription);
        levelRow.addView(valueBlock, new LinearLayout.LayoutParams(0, -2, 1));

        gauge = new TankGaugeView(this);
        levelRow.addView(gauge, new LinearLayout.LayoutParams(dp(126), dp(146)));
        card.addView(levelRow, margin(0, 12, 0, 0));

        View divider = new View(this);
        divider.setBackgroundColor(0xFFEDF1F4);
        card.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
        updatedAt = text("", 11, MUTED, false);
        card.addView(updatedAt, margin(0, 12, 0, 0));
        updateLevelUi();
        return card;
    }

    private View buildStatsRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(buildStatCard("PUMP STATUS", "Unavailable", "No status sensor", 0xFF647784),
                new LinearLayout.LayoutParams(0, -1, 1));
        View spacer = new View(this);
        row.addView(spacer, new LinearLayout.LayoutParams(dp(12), 1));
        row.addView(buildStatCard("TIME TO EMPTY", "Not available", "Needs pump data", 0xFF647784),
                new LinearLayout.LayoutParams(0, -1, 1));
        return row;
    }

    private View buildStatCard(String title, String value, String detail, int valueColor) {
        LinearLayout card = card();
        TextView label = text(title, 10, MUTED, true);
        label.setLetterSpacing(0.05f);
        card.addView(label);
        card.addView(text(value, 16, valueColor, true), margin(0, 12, 0, 0));
        card.addView(text(detail, 11, MUTED, false), margin(0, 5, 0, 0));
        return card;
    }

    private View buildHistoryCard() {
        LinearLayout card = card();
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("Water history", 16, INK, true);
        heading.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        heading.addView(text("LAST 7 DAYS", 10, MUTED, true));
        card.addView(heading);

        chart = new HistoryChartView(this);
        chart.setValues(history);
        LinearLayout.LayoutParams chartParams = new LinearLayout.LayoutParams(-1, dp(150));
        chartParams.setMargins(0, dp(14), 0, 0);
        card.addView(chart, chartParams);

        TextView simulate = text("+  Simulate sensor reading", 13, TEAL, true);
        simulate.setGravity(Gravity.CENTER);
        simulate.setPadding(dp(12), dp(12), dp(12), dp(12));
        simulate.setBackground(round(0xFFE4F2F3, 12));
        simulate.setOnClickListener(v -> simulateReading());
        card.addView(simulate, margin(0, 12, 0, 0));
        return card;
    }

    private View buildAlertCard() {
        LinearLayout card = card();
        TextView title = text("Alert thresholds", 16, INK, true);
        card.addView(title);
        alertText = text("", 12, MUTED, false);
        alertText.setPadding(0, dp(8), 0, 0);
        card.addView(alertText);
        updateLevelUi();
        return card;
    }

    private View buildFooter() {
        TextView footer = text("Connect an ESP32 and Firebase to receive live readings.", 11, MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(12), dp(4), dp(12), dp(4));
        return footer;
    }

    private void updateLevelUi() {
        if (levelValue == null || gauge == null) {
            return;
        }
        levelValue.setText(level + "%");
        int color = level <= lowThreshold ? 0xFFC44C43 : level >= fullThreshold ? 0xFF087E8B : TEAL;
        gauge.setLevel(level, color);
        if (level <= lowThreshold) {
            levelStatus.setText("Low water alert");
            levelStatus.setTextColor(0xFFC44C43);
            levelDescription.setText("Refill recommended");
        } else if (level >= fullThreshold) {
            levelStatus.setText("Near full");
            levelStatus.setTextColor(TEAL);
            levelDescription.setText("Check for overflow");
        } else {
            levelStatus.setText("Tank level normal");
            levelStatus.setTextColor(TEAL);
            levelDescription.setText("Capacity estimate");
        }
        updatedAt.setText("Last demo update  •  " +
                new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date()));
        if (alertText != null) {
            alertText.setText("Low-water alert at " + lowThreshold + "%  ·  Near-full alert at " + fullThreshold + "%");
        }
    }

    private void simulateReading() {
        int[] changes = {3, -2, -4, 1, -3, 2};
        level = Math.max(0, Math.min(100, level + changes[simulationStep++ % changes.length]));
        history.add(level);
        if (history.size() > 12) {
            history.remove(0);
        }
        if (chart != null) {
            chart.setValues(history);
        }
        updateLevelUi();
        Toast.makeText(this, "Demo reading updated", Toast.LENGTH_SHORT).show();
    }

    private void showThresholdDialog() {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dp(24), dp(8), dp(24), 0);
        EditText lowInput = numberInput("Low-water threshold (%)", lowThreshold);
        EditText fullInput = numberInput("Near-full threshold (%)", fullThreshold);
        fields.addView(lowInput);
        fields.addView(fullInput, margin(0, 10, 0, 0));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Alert settings")
                .setView(fields)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                int low = Integer.parseInt(lowInput.getText().toString().trim());
                int full = Integer.parseInt(fullInput.getText().toString().trim());
                if (low < 1 || low > 98 || full <= low || full > 100) {
                    Toast.makeText(this, "Use 1–98% for low, and a higher value up to 100% for full.", Toast.LENGTH_LONG).show();
                    return;
                }
                lowThreshold = low;
                fullThreshold = full;
                getPreferences(MODE_PRIVATE).edit()
                        .putInt("low_threshold", lowThreshold)
                        .putInt("full_threshold", fullThreshold)
                        .apply();
                updateLevelUi();
                dialog.dismiss();
            } catch (NumberFormatException exception) {
                Toast.makeText(this, "Enter a whole-number percentage for both thresholds.", Toast.LENGTH_LONG).show();
            }
        }));
        dialog.show();
    }

    private EditText numberInput(String hint, int value) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint(hint);
        input.setText(String.valueOf(value));
        input.setSelection(input.length());
        return input;
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(17), dp(16), dp(17), dp(16));
        layout.setBackground(round(0xFFFFFFFF, 20));
        layout.setElevation(dp(2));
        return layout;
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return view;
    }

    private GradientDrawable round(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    private LinearLayout.LayoutParams margin(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
