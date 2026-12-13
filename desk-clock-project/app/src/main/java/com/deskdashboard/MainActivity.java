package com.deskdashboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Build;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.media.RingtoneManager;
import android.net.Uri;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Lightweight native dashboard for Android 4.4-era tablets. */
public class MainActivity extends Activity {
    private static final int BG = Color.rgb(12, 20, 26);
    private static final int SURFACE = Color.rgb(23, 35, 43);
    private static final int SURFACE_2 = Color.rgb(29, 45, 53);
    private static final int INK = Color.rgb(237, 244, 245);
    private static final int MUTED = Color.rgb(157, 177, 181);
    private static final int TEAL = Color.rgb(74, 205, 181);
    private static final int TEAL_DARK = Color.rgb(26, 91, 86);
    private static final int AMBER = Color.rgb(245, 190, 93);

    private SharedPreferences store;
    private LinearLayout content;
    private TextView timeView;
    private TextView dateView;
    private String section = "TO DO";
    private TextView clockMode;
    private int clockStyle;
    private Uri selectedRingtone;
    private String selectedRingtoneName = "Tablet default ringtone";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        store = getSharedPreferences("desk", MODE_PRIVATE);
        clockStyle = store.getInt("clockStyle", 0);
        selectedRingtoneName = store.getString("ringtoneName", selectedRingtoneName);
        showDashboard();
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView label(String value, float size, int color) { TextView v = new TextView(this); v.setText(value); v.setTextSize(size); v.setTextColor(color); v.setGravity(Gravity.CENTER_VERTICAL); v.setIncludeFontPadding(false); return v; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private GradientDrawable shape(int color, int radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private void pad(View v, int left, int top, int right, int bottom) { v.setPadding(dp(left), dp(top), dp(right), dp(bottom)); }

    private TextView chip(final String name) {
        final TextView v = label(name, 14, name.equals(section) ? BG : INK); v.setGravity(Gravity.CENTER); pad(v, 14, 0, 14, 0); v.setBackground(shape(name.equals(section) ? TEAL : SURFACE_2, 22));
        v.setOnClickListener(new View.OnClickListener() { public void onClick(View view) { section = name; showDashboard(); }}); return v;
    }
    private TextView sectionTitle(String value) { TextView v = label(value, 19, INK); pad(v, 2, 22, 2, 9); return v; }
    private LinearLayout card() { LinearLayout l = column(); l.setBackground(shape(SURFACE, 14)); pad(l, 18, 16, 18, 16); return l; }

    private void showDashboard() {
        LinearLayout root = row(); root.setBackgroundColor(Color.rgb(7, 8, 10));
        LinearLayout left = column(); left.setBackgroundColor(Color.BLACK); pad(left, 34, 28, 28, 28);
        LinearLayout leftTop = row(); TextView day = label(new SimpleDateFormat("EEE", Locale.getDefault()).format(new Date()).toUpperCase(Locale.getDefault()), 12, TEAL); leftTop.addView(day, new LinearLayout.LayoutParams(0, dp(28), 1));
        clockMode = label(clockStyleName(), 11, MUTED); clockMode.setGravity(Gravity.CENTER); clockMode.setBackground(shape(Color.rgb(20, 22, 25), 16)); clockMode.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { chooseClockStyle(); }}); leftTop.addView(clockMode, new LinearLayout.LayoutParams(dp(112), dp(28))); left.addView(leftTop);
        LinearLayout clockArea = column(); clockArea.setGravity(Gravity.CENTER_VERTICAL); timeView = label("--:--", 82, INK); timeView.setTypeface(clockTypeface(), Typeface.BOLD); dateView = label("", 19, MUTED); pad(dateView, 3, 10, 0, 0); clockArea.addView(timeView); clockArea.addView(dateView); left.addView(clockArea, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout weather = card(); weather.setBackground(shape(Color.rgb(19, 23, 28), 18)); TextView weatherTitle = label("PARTLY CLOUDY", 12, TEAL); TextView weatherValue = label("18°   Comfortable", 16, INK); pad(weatherValue, 0, 8, 0, 0); weather.addView(weatherTitle); weather.addView(weatherValue); left.addView(weather, new LinearLayout.LayoutParams(-1, dp(92)));
        root.addView(left, new LinearLayout.LayoutParams(0, -1, 1.08f));
        LinearLayout right = column(); right.setBackgroundColor(Color.rgb(13, 15, 18)); pad(right, 16, 18, 18, 18);
        LinearLayout tabs = row(); String[] names = {"TO DO", "SCHEDULE", "ALARMS"}; for (String name : names) { TextView tab = chip(name); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(38), 1); p.setMargins(dp(3), 0, dp(3), 0); tabs.addView(tab, p); } right.addView(tabs, new LinearLayout.LayoutParams(-1, dp(42)));
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setClipToPadding(false); content = column(); pad(content, 2, 12, 2, 18); scroll.addView(content); right.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1)); root.addView(right, new LinearLayout.LayoutParams(0, -1, 1));
        if (section.equals("TO DO")) todo(); else if (section.equals("SCHEDULE")) schedule(); else alarms();
        root.setAlpha(0f); setContentView(root); root.animate().alpha(1f).setDuration(260).start(); updateClock();
    }

    private void updateClock() { if (timeView == null) return; Date now = new Date(); String pattern = clockStyle == 2 ? "h:mm" : (clockStyle == 1 ? "hh:mm" : "HH:mm"); timeView.setText(new SimpleDateFormat(pattern, Locale.getDefault()).format(now)); dateView.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)); timeView.postDelayed(new Runnable() { public void run() { updateClock(); } }, 1000); }
    private String clockStyleName() { return clockStyle == 0 ? "24H / CLEAN" : (clockStyle == 1 ? "12H / SOFT" : "12H / SERIF"); }
    private Typeface clockTypeface() { return clockStyle == 2 ? Typeface.SERIF : (clockStyle == 1 ? Typeface.create("sans-serif-light", Typeface.NORMAL) : Typeface.DEFAULT); }
    private void chooseClockStyle() { final String[] styles = {"24-hour clean", "12-hour light", "12-hour serif"}; new AlertDialog.Builder(this).setTitle("Clock design").setSingleChoiceItems(styles, clockStyle, new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int which) { clockStyle = which; store.edit().putInt("clockStyle", which).apply(); showDashboard(); d.dismiss(); }}).setNegativeButton("CANCEL", null).show(); }

    private void todo() {
        TextView heading = label("TO DO", 24, INK); pad(heading, 2, 8, 2, 12); content.addView(heading);
        LinearLayout scheduleCard = card(); TextView scheduleTitle = label("NEXT UP", 11, AMBER); scheduleCard.addView(scheduleTitle); TextView nextText = label(store.getString("next", "No schedule added yet"), 18, INK); pad(nextText, 0, 8, 0, 0); scheduleCard.addView(nextText); content.addView(scheduleCard, cardParams());
        TextView add = action("+  ADD TASK", TEAL_DARK, TEAL); add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addTask(); }}); content.addView(add, actionParams()); content.addView(sectionTitle("Reminders")); addTaskRows();
        content.addView(sectionTitle("Focus")); LinearLayout focus = card(); TextView timer = label("25:00", 28, INK); timer.setGravity(Gravity.CENTER); focus.addView(timer, new LinearLayout.LayoutParams(-1, dp(45))); TextView start = action("START POMODORO", TEAL_DARK, TEAL); focus.addView(start, new LinearLayout.LayoutParams(-1, dp(40))); content.addView(focus, cardParams());
    }
    private void addRoutine(LinearLayout parent, String value) { CheckBox box = new CheckBox(this); box.setText(value); box.setTextColor(INK); box.setTextSize(16); tint(box); parent.addView(box, new LinearLayout.LayoutParams(-1, dp(42))); }
    private void tint(CheckBox box) { if (Build.VERSION.SDK_INT >= 21) box.setButtonTintList(ColorStateList.valueOf(TEAL)); }
    private void tasks() { todo(); }
    private LinearLayout.LayoutParams actionParams() { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(46)); p.setMargins(0, 0, 0, dp(10)); return p; }
    private TextView action(String value, int background, int color) { TextView v = label(value, 13, color); v.setGravity(Gravity.CENTER); v.setTypeface(Typeface.DEFAULT, Typeface.BOLD); v.setBackground(shape(background, 24)); return v; }

    private void addTaskRows() {
        String raw = store.getString("tasks", "Finish drawing|Wash clothes"); String[] tasks = raw.length() == 0 ? new String[0] : raw.split("\\|", -1);
        for (final String item : tasks) if (item.trim().length() > 0) { LinearLayout holder = row(); holder.setBackground(shape(SURFACE, 12)); pad(holder, 10, 3, 10, 3); final CheckBox box = new CheckBox(this); box.setText(item); box.setTextColor(INK); box.setTextSize(17); tint(box); box.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { removeTask(item); }}); holder.addView(box, new LinearLayout.LayoutParams(0, dp(53), 1)); content.addView(holder, cardParams()); }
    }
    private LinearLayout.LayoutParams cardParams() { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 0, 0, dp(8)); return p; }
    private void addTask() { final EditText input = new EditText(this); input.setHint("e.g. Finish drawing by Friday"); input.setSingleLine(true); input.setTextColor(INK); input.setHintTextColor(MUTED); input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES); new AlertDialog.Builder(this).setTitle("New work or chore").setView(input).setNegativeButton("CANCEL", null).setPositiveButton("SAVE", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int w) { String old = store.getString("tasks", ""); String value = input.getText().toString().trim(); if (value.length() == 0) return; store.edit().putString("tasks", old.length() == 0 ? value : old + "|" + value).apply(); showDashboard(); }}).show(); }
    private void removeTask(String item) { StringBuilder out = new StringBuilder(); for (String s : store.getString("tasks", "").split("\\|", -1)) if (!s.equals(item) && s.length() > 0) { if (out.length() > 0) out.append('|'); out.append(s); } store.edit().putString("tasks", out.toString()).apply(); showDashboard(); }

    private void schedule() { content.addView(sectionTitle("Schedule & notes")); TextView add = action("+  NEW NOTE", TEAL_DARK, TEAL); add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addNote(); }}); content.addView(add, actionParams()); showNotes(); }
    private void addNote() { final LinearLayout form = column(); final EditText title = new EditText(this); title.setHint("Title — e.g. Maths exam"); title.setTextColor(INK); title.setHintTextColor(MUTED); title.setSingleLine(true); final EditText body = new EditText(this); body.setHint("Description or bullet points"); body.setTextColor(INK); body.setHintTextColor(MUTED); body.setMinLines(3); body.setGravity(Gravity.TOP); form.addView(title); form.addView(body); new AlertDialog.Builder(this).setTitle("New schedule note").setView(form).setNegativeButton("CANCEL", null).setPositiveButton("SAVE", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int w) { String t = title.getText().toString().trim(); String b = body.getText().toString().trim(); if (t.length() == 0) return; String old = store.getString("notes", ""); String value = t + "\n" + (b.length() == 0 ? "• Remember this" : "• " + b.replace("\n", "\n• ")); store.edit().putString("notes", old.length() == 0 ? value : old + "|||" + value).apply(); showDashboard(); }}).show(); }
    private void showNotes() { String notes = store.getString("notes", "Maths exam\n• Revise chapters 1–4\n• Bring calculator|||Laundry\n• Wash clothes before Friday"); for (String note : notes.split("\\|\\|\\|")) { String[] lines = note.split("\\n", 2); LinearLayout c = card(); TextView title = label(lines[0], 18, INK); title.setTypeface(Typeface.DEFAULT, Typeface.BOLD); c.addView(title); if (lines.length > 1) { TextView body = label(lines[1], 15, MUTED); pad(body, 0, 9, 0, 0); c.addView(body); } content.addView(c, cardParams()); } }
    private void alarms() { content.addView(sectionTitle("Alarms")); TextView add = action("+  ADD ALARM", TEAL_DARK, TEAL); add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addAlarm(); }}); content.addView(add, actionParams()); String saved = store.getString("alarms", "07:00 — Wake up"); for (String alarm : saved.split("\\|")) { LinearLayout c = card(); TextView a = label(alarm, 18, INK); c.addView(a); TextView ringtone = label(selectedRingtoneName, 13, MUTED); pad(ringtone, 0, 7, 0, 0); c.addView(ringtone); content.addView(c, cardParams()); } }
    private void addAlarm() { final EditText time = new EditText(this); time.setHint("07:00"); time.setTextColor(INK); time.setHintTextColor(MUTED); time.setSingleLine(true); final LinearLayout form = column(); form.addView(time); TextView ringtone = label("Choose a built-in tablet ringtone", 14, MUTED); form.addView(ringtone); new AlertDialog.Builder(this).setTitle("New alarm").setView(form).setNegativeButton("CANCEL", null).setPositiveButton("CHOOSE RINGTONE", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int w) { Intent intent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER); intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM); startActivityForResult(intent, 42); }}).setNeutralButton("SAVE", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int w) { String value = time.getText().toString().trim(); if (value.length() == 0) value = "07:00"; String old = store.getString("alarms", ""); store.edit().putString("alarms", old.length() == 0 ? value + " — Alarm" : old + "|" + value + " — Alarm").apply(); showDashboard(); }}).show(); }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) { super.onActivityResult(requestCode, resultCode, data); if (requestCode == 42 && resultCode == RESULT_OK && data != null) { Uri toneUri = (Uri) data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI); if (toneUri != null) { android.media.Ringtone tone = RingtoneManager.getRingtone(this, toneUri); if (tone != null) selectedRingtoneName = tone.getTitle(this); store.edit().putString("ringtone", toneUri.toString()).putString("ringtoneName", selectedRingtoneName).apply(); } } }
    private void addSimple(final String key, String title, String hint) { final EditText input = new EditText(this); input.setHint(hint); input.setTextColor(INK); input.setHintTextColor(MUTED); new AlertDialog.Builder(this).setTitle(title).setView(input).setNegativeButton("CANCEL", null).setPositiveButton("SAVE", new DialogInterface.OnClickListener() { public void onClick(DialogInterface d, int w) { String value = input.getText().toString().trim(); if (value.length() == 0) return; String old = store.getString(key, ""); store.edit().putString(key, old.length() == 0 ? value : old + "|" + value).apply(); showDashboard(); }}).show(); }
}
