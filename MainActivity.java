package com.fathkuruni.app;
import android.app.*;
import android.os.*;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.Calendar;

public class MainActivity extends Activity {
    static final int NAVY = 0xFFF7F4EE, CARD = 0xFFFFFCF7, GOLD = 0xFF6B5030;
    LinearLayout page;
    boolean autoPlay;
    TextView status, toggle;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (getActionBar() != null) getActionBar().hide();
        getWindow().setStatusBarColor(NAVY);
        getWindow().setNavigationBarColor(NAVY); getWindow().getDecorView().setBackgroundColor(NAVY); getWindow().getDecorView().setSystemUiVisibility(0x2010);
        page = box();
        page.setPadding(dp(18), dp(18), dp(18), dp(30));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        label(page, "فذكروني أذكركم", 32, GOLD);
        label(page, "ألا بذكر الله تطمئن القلوب", 16, 0xFF7A6F60);

        LinearLayout top = card();
        status = label(top, "", 18, 0xFF1F1B16);
        toggle = button(top, "", true);
        toggle.setOnClickListener(v -> set(!isOn()));

        LinearLayout am = card();
        button(am, "أذكار الصباح", true).setOnClickListener(v -> athkar(true));
        button(am, "أذكار المساء", true).setOnClickListener(v -> athkar(false));
        for (String k : new String[]{"AM", "PM"}) {
            TextView tb = button(am, "", false);
            int def = k.equals("AM") ? 6 : 16;
            String name = k.equals("AM") ? "الصباح " : "المساء ";
            Runnable draw = () -> tb.setText(name + String.format("%d:%02d", Reminder.prefs(this).getInt(k + "h", def), Reminder.prefs(this).getInt(k + "m", 0)));
            draw.run();
            tb.setOnClickListener(v -> new TimePickerDialog(this, (picker, h, m) -> {
                Reminder.prefs(this).edit().putInt(k + "h", h).putInt(k + "m", m).apply();
                Reminder.daily(this);
                draw.run();
            }, Reminder.prefs(this).getInt(k + "h", def), Reminder.prefs(this).getInt(k + "m", 0), true).show());
        }
        TextView dt = button(am, "", false);
        dt.setText(Reminder.prefs(this).getBoolean("daily", false) ? "التذكير: مفعّل" : "التذكير: متوقف");
        dt.setOnClickListener(v -> {
            boolean on = !Reminder.prefs(this).getBoolean("daily", false);
            Reminder.prefs(this).edit().putBoolean("daily", on).apply();
            Reminder.daily(this);
            dt.setText(on ? "التذكير: مفعّل" : "التذكير: متوقف");
        });
        LinearLayout tr = new LinearLayout(this);
        for (int n = 0; n < 3; n++) {
            TextView tv = (TextView) am.getChildAt(2);
            am.removeViewAt(2);
            tv.setTextSize(15);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            tr.addView(tv, p);
        }
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(14);
        am.addView(tr, tp);
        for (int i = Reminder.DHIKR.length - 1; i >= 0; i--) dhikr(i);

        LinearLayout help = card();
        label(help, "إن تأخر التنبيه، استثنِ التطبيق من توفير البطارية", 16, 0xFF7A6F60);
        button(help, "إعدادات البطارية", false).setOnClickListener(v -> {
            try {
                startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
            } catch (Exception e) {
                startActivity(new Intent("android.settings.SETTINGS"));
            }
        });

        LinearLayout opt = top;
        TextView every = button(opt, "", false);
        TextView snd = button(opt, "", false);
        Runnable show = () -> {
            every.setText("كل " + Reminder.prefs(this).getInt("every", 30) + " دقيقة");
            snd.setText(Reminder.prefs(this).getBoolean("vib", false) ? "📳 اهتزاز" : Reminder.prefs(this).getBoolean("mute", false) ? "🔇 صامت" : "🔊 بالصوت");
        };
        every.setOnClickListener(v -> {
            int x = Reminder.prefs(this).getInt("every", 30);
            Reminder.prefs(this).edit().putInt("every", x == 15 ? 30 : x == 30 ? 60 : 15).apply();
            if (isOn()) Reminder.schedule(this);
            refresh();
            show.run();
        });
        snd.setOnClickListener(v -> {
            boolean m = Reminder.prefs(this).getBoolean("mute", false), vb = Reminder.prefs(this).getBoolean("vib", false); Reminder.prefs(this).edit().putBoolean("mute", !m || vb).putBoolean("vib", !m).apply();
            show.run();
        });
        show.run();
        TextView tryIt = button(top, "جرّب الآن", false);
        tryIt.setOnClickListener(v -> Reminder.show(this));
        LinearLayout row = new LinearLayout(this);
        for (TextView tv : new TextView[]{every, snd, tryIt}) {
            ((ViewGroup) tv.getParent()).removeView(tv);
            tv.setTextSize(15);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            row.addView(tv, p);
        }
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = dp(14);
        top.addView(row, rp);
        LinearLayout share = card();
        label(share, "الدالّ على الخير كفاعله", 18, 0xFF1F1B16);
        button(share, "انشر التطبيق", true).setOnClickListener(v ->
            startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, "📿 تطبيق «فذكروني أذكركم»: تذكير صوتي بالذكر، مجاني لأندرويد\nhttps://tinyurl.com/For-all-people"), "انشر التطبيق")));
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(NAVY);
        s.setFitsSystemWindows(true);
        s.addView(page);
        setContentView(s);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    }

    protected void onResume() {
        super.onResume();
        String which = getIntent().getStringExtra("athkar");
        if (which != null) { getIntent().removeExtra("athkar"); autoPlay = true; athkar(which.equals("AM")); }
        if (isOn()) Reminder.schedule(this);
        refresh();
    }

    void dhikr(int i) {
        LinearLayout c = card();
        label(c, Reminder.DHIKR[i], 22, 0xFF1F1B16).setLineSpacing(dp(8), 1f);
        TextView count = button(c, "", false);
        String today = Calendar.getInstance().get(Calendar.YEAR) + "-" + Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        String key = "c" + i + "-" + today;
        count.setText("ذكرتُ  " + Reminder.prefs(this).getInt(key, 0));
        count.setOnClickListener(v -> {
            int n = Reminder.prefs(this).getInt(key, 0) + 1;
            Reminder.prefs(this).edit().putInt(key, n).apply();
            count.setText("ذكرتُ  " + n);
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        });
    }

    boolean isOn() {
        return Reminder.prefs(this).getBoolean("on", false);
    }

    void set(boolean on) {
        Reminder.prefs(this).edit().putBoolean("on", on).apply();
        if (on) {
            Reminder.show(this);
            Reminder.schedule(this);
        } else {
            getSystemService(AlarmManager.class).cancel(Reminder.alarm(this));
            getSystemService(NotificationManager.class).cancelAll();
        }
        refresh();
    }

    void refresh() {
        toggle.setText(isOn() ? "إيقاف التذكير" : "تشغيل التذكير");
        if (!isOn()) {
            status.setText("التذكير متوقف");
            return;
        }
        Calendar t = Calendar.getInstance();
        int ev = Reminder.prefs(this).getInt("every", 30); t.add(Calendar.MINUTE, ev - t.get(Calendar.MINUTE) % ev);
        int h = t.get(Calendar.HOUR_OF_DAY), m = t.get(Calendar.MINUTE);
        if (h < 6 || h * 60 + m > 22 * 60) { h = 6; m = 0; }
        status.setText("التنبيه القادم: " + String.format("%d:%02d", h, m));
    }

    void athkar(boolean morning) {
        Dialog d = new Dialog(this, android.R.style.Theme_Material_NoActionBar);
        LinearLayout l = box();
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        l.setPadding(dp(18), dp(18), dp(18), dp(18));
        android.media.MediaPlayer mp = android.media.MediaPlayer.create(this, morning ? R.raw.morning : R.raw.evening);
        TextView play = button(l, "▶ استمع للأذكار", true);
        play.setOnClickListener(v -> {
            if (mp.isPlaying()) { mp.pause(); play.setText("▶ استمع للأذكار"); }
            else { mp.start(); play.setText("⏸ إيقاف مؤقت"); }
        });
        mp.setOnCompletionListener(x -> play.setText("▶ استمع للأذكار"));
        d.setOnDismissListener(x -> mp.release());
        label(l, "بصوت القارئ أحمد النفيس", 14, GOLD);
        if (autoPlay) { autoPlay = false; play.performClick(); }
        int text = android.graphics.Color.luminance(NAVY) > 0.5 ? 0xFF1F1B16 : 0xFFFFFFFF;
        String all = new java.util.Scanner(getResources().openRawResource(R.raw.athkar), "UTF-8").useDelimiter("\\A").next();
        java.util.ArrayList<String[]> items = new java.util.ArrayList<>();
        int times = 1;
        for (String line : all.replace("\\", "").split("\n")) {
            String t = line.trim();
            if (t.isEmpty()) continue;
            if (t.startsWith("#") || t.contains("ما يقال")) {
                times = t.contains("ثلاث") ? 3 : t.contains("أربع") ? 4 : t.contains("سبع") ? 7 : t.contains("عشر") ? 10 : t.contains("مئة مرة") ? 100 : 1;
                items.add(new String[]{"0", t.replace("#", "").trim()});
                continue;
            }
            String[] last = items.isEmpty() ? null : items.get(items.size() - 1);
            if (last != null && !last[0].equals("0") && (t.startsWith("[") || last[1].endsWith(":")))
                last[1] += "\n" + t;
            else items.add(new String[]{"" + times, t});
        }
        for (String[] it : items) {
            String body = it[1];
            if (morning && body.contains("يقال في المساء")) continue;
            if (!morning && body.contains("يقال في الصباح")) continue;
            int at = body.indexOf("\n[");
            if (at >= 0 && body.substring(at).contains("المساء")) {
                String note = body.substring(at + 1);
                if (morning) body = body.substring(0, at);
                else if (note.length() > 60) body = note.replaceAll("^\\[[^:]*:|\\]\\.?\\s*$", "").trim();
            }
            if (!morning) { // evening
    body = body.replace("أصبحنا وأصبح", "أمسينا وأمسى");
    body = body.replace("أصبحنا على", "أمسينا على");
    body = body.replace("ما أصبح بي", "ما أمسى بي");
    body = body.replace("إني أصبحت", "إني أمسيت");
    body = body.replace("هذا اليوم وخير ما بعده", "هذه الليلة وخير ما بعدها");
    body = body.replace("هذا اليوم وشر ما بعده", "هذه الليلة وشر ما بعدها");
    body = body.replace("خير هذا اليوم: فتحه، ونصره، ونوره، وبركته، وهداه", "خير هذه الليلة: فتحها، ونصرها، ونورها، وبركتها، وهداها");
    body = body.replace("شر ما فيه وشر ما بعده", "شر ما فيها وشر ما بعدها");
    body = body.replaceAll("\\n\\[وفي المساء[^\\]]*\\]\\.?", "");
}
if (it[0].equals("0") && body.contains("أذكار الصباح والمساء")) body = morning ? "أذكار الصباح" : "أذكار المساء";
            if (it[0].equals("0")) {
                label(l, body, 24, GOLD).setPadding(0, dp(28), 0, 0);
                continue;
            }
            label(l, body, 21, text).setPadding(0, dp(22), 0, 0);
            int[] left = {Integer.parseInt(it[0])};
            TextView b = button(l, "المتبقي: " + left[0], false);
            b.setOnClickListener(v -> {
                if (left[0] > 0) left[0]--;
                b.setText(left[0] == 0 ? "تم ✓" : "المتبقي: " + left[0]);
            });
        }
        label(l, "جمع وترتيب د. مطلق الجاسر", 15, GOLD).setPadding(0, dp(24), 0, 0);
        button(l, "إغلاق", true).setOnClickListener(v -> d.dismiss());
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(NAVY);
        sv.setFitsSystemWindows(true);
        sv.addView(l);
        d.setContentView(sv);
        d.show();
    }

    int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    LinearLayout box() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    GradientDrawable shape(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(20));
        g.setStroke(dp(1), 0xFFE5D5B8);
        return g;
    }

    LinearLayout card() {
        LinearLayout c = box();
        c.setBackground(shape(CARD));
        c.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(16);
        page.addView(c, p);
        return c;
    }

    TextView label(LinearLayout to, String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.SERIF);
        t.setGravity(Gravity.CENTER);
        to.addView(t, new LinearLayout.LayoutParams(-1, -2));
        return t;
    }

    TextView button(LinearLayout to, String s, boolean filled) {
        TextView t = label(to, s, 19, filled ? NAVY : GOLD);
        t.setBackground(shape(filled ? GOLD : CARD));
        t.setPadding(0, dp(12), 0, dp(12));
        ((LinearLayout.LayoutParams) t.getLayoutParams()).topMargin = dp(14);
        return t;
    }
}
