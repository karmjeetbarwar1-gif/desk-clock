package com.deskdashboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/** Small, offline-first dashboard designed for Android 4.4 / 512 MB devices. */
public class MainActivity extends Activity {
    private static final int BG = Color.rgb(16, 22, 29);
    private static final int PANEL = Color.rgb(24, 36, 43);
    private static final int INK = Color.rgb(232, 240, 242);
    private static final int MUTED = Color.rgb(145, 164, 170);
    private static final int TEAL = Color.rgb(85, 194, 176);
    private static final int AMBER = Color.rgb(241, 184, 102);
    private SharedPreferences store;
    private LinearLayout content;
    private TextView clock;
    private String section = "Today";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        store = getSharedPreferences("desk", MODE_PRIVATE);
        showDashboard();
    }

    private TextView text(String value, float size, int color) {
        TextView v = new TextView(this);
        v.setText(value); v.setTextSize(size); v.setTextColor(color); v.setPadding(18, 10, 18, 10);
        return v;
    }

    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }

    private TextView title(String value) {
        TextView v = text(value, 18, TEAL); v.setPadding(18, 16, 18, 6); return v;
    }

    private TextView card(String value) {
        TextView v = text(value, 16, INK); v.setBackgroundColor(PANEL); v.setPadding(18, 15, 18, 15); return v;
    }

    private void showDashboard() {
        LinearLayout root = column(); root.setBackgroundColor(BG);
        LinearLayout header = row(); header.setPadding(8, 8, 8, 8); header.setBackgroundColor(PANEL);
        clock = text("", 34, INK); clock.setGravity(Gravity.CENTER_VERTICAL); header.addView(clock, new LinearLayout.LayoutParams(0, 70, 1));
        TextView weather = text("Weather\nSet city in settings", 14, MUTED); weather.setGravity(Gravity.CENTER); header.addView(weather, new LinearLayout.LayoutParams(180, 70));
        root.addView(header);
        LinearLayout tabs = row();
        String[] names = {"Today", "Schedule", "Tasks", "Exams"};
        for (final String name : names) { Button b = new Button(this); b.setText(name); b.setTextColor(name.equals(section) ? TEAL : INK); b.setTextSize(13); b.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { section = name; showDashboard(); }}); tabs.addView(b, new LinearLayout.LayoutParams(0, 54, 1)); }
        root.addView(tabs);
        ScrollView scroll = new ScrollView(this); content = column(); scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        if (section.equals("Today")) today(); else if (section.equals("Tasks")) tasks(); else if (section.equals("Schedule")) schedule(); else exams();
        setContentView(root);
        updateClock();
    }

    private void updateClock() {
        if (clock == null) return;
        clock.setText(new SimpleDateFormat("EEE, d MMM   HH:mm", Locale.getDefault()).format(new Date()));
        clock.postDelayed(new Runnable() { public void run() { updateClock(); } }, 30000);
    }

    private void today() {
        content.addView(title("Good day"));
        content.addView(card("Next up\n" + (store.getString("next", "No schedule added yet"))));
        content.addView(title("Pending work"));
        addTaskRows(false);
        content.addView(title("Small routines"));
        content.addView(card("☐  Drink water\n☐  Stretch for 5 minutes\n☐  Check tomorrow's timetable"));
    }

    private void tasks() {
        content.addView(title("Pending work"));
        Button add = new Button(this); add.setText("+ Add work or chore"); add.setTextColor(TEAL); add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addTask(); }}); content.addView(add);
        addTaskRows(true);
    }

    private void addTaskRows(final boolean showDelete) {
        String raw = store.getString("tasks", "Finish drawing|Wash clothes");
        String[] tasks = raw.length() == 0 ? new String[0] : raw.split("\\|", -1);
        for (final String item : tasks) if (item.trim().length() > 0) {
            final CheckBox box = new CheckBox(this); box.setText(item); box.setTextColor(INK); box.setTextSize(17); box.setPadding(12, 8, 12, 8);
            box.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { removeTask(item); }});
            content.addView(box);
        }
    }

    private void addTask() {
        final EditText input = new EditText(this); input.setHint("e.g. Submit drawing by Friday"); input.setTextColor(INK); input.setHintTextColor(MUTED); input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        new AlertDialog.Builder(this).setTitle("New work or chore").setView(input).setNegativeButton("Cancel", null).setPositiveButton("Save", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int w) { String old = store.getString("tasks", ""); String next = old.length() == 0 ? input.getText().toString() : old + "|" + input.getText().toString(); store.edit().putString("tasks", next).apply(); showDashboard(); }}).show();
    }

    private void removeTask(String item) {
        String[] all = store.getString("tasks", "").split("\\|", -1); StringBuilder out = new StringBuilder();
        for (String s : all) if (!s.equals(item) && s.length() > 0) { if (out.length() > 0) out.append('|'); out.append(s); }
        store.edit().putString("tasks", out.toString()).apply(); showDashboard();
    }

    private void schedule() {
        content.addView(title("Weekly timetable"));
        Button add = new Button(this); add.setText("+ Add timetable item"); add.setTextColor(TEAL); add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addSimple("schedule", "Timetable item", "Monday 09:00 — Mathematics"); }}); content.addView(add);
        showSavedLines("schedule", "Monday 09:00 — Mathematics|Tuesday 11:00 — Drawing");
    }

    private void exams() {
        content.addView(title("Exam dates"));
        Button add = new Button(this); add.setText("+ Add exam date"); add.setTextColor(TEAL); add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addSimple("exams", "Exam date", "20 May — Subject"); }}); content.addView(add);
        showSavedLines("exams", "No exam dates added yet");
    }

    private void showSavedLines(String key, String defaults) {
        String raw = store.getString(key, defaults); for (final String line : raw.split("\\|")) if (line.length() > 0) content.addView(card(line));
    }

    private void addSimple(final String key, String title, String hint) {
        final EditText input = new EditText(this); input.setHint(hint); input.setTextColor(INK); input.setHintTextColor(MUTED);
        new AlertDialog.Builder(this).setTitle(title).setView(input).setNegativeButton("Cancel", null).setPositiveButton("Save", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int w) { String old = store.getString(key, ""); String next = old.length() == 0 ? input.getText().toString() : old + "|" + input.getText().toString(); store.edit().putString(key, next).apply(); showDashboard(); }}).show();
    }
}
