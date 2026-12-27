package com.fathkuruni.app;
import android.app.Dialog;
import android.graphics.Color;
import android.widget.*;

public class Adhkar {
    static void show(MainActivity a, boolean morning) {
        int text = Color.luminance(MainActivity.NAVY) > 0.5 ? 0xFF1F1B16 : Color.WHITE;
        String[][] list = {
            {"1", "اللهم أنت ربي لا إله إلا أنت، خلقتني وأنا عبدك، وأنا على عهدك ووعدك ما استطعت، أعوذ بك من شر ما صنعت، أبوء لك بنعمتك علي، وأبوء لك بذنبي فاغفر لي، فإنه لا يغفر الذنوب إلا أنت."},
            {"3", "قراءة: قل هو الله أحد، والمعوذتين."},
            {"3", "بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم."},
            {"3", "رضيت بالله ربا، وبالإسلام دينا، وبمحمد صلى الله عليه وسلم نبيا."},
            {"1", morning
                ? "اللهم بك أصبحنا، وبك أمسينا، وبك نحيا، وبك نموت، وإليك النشور."
                : "اللهم بك أمسينا، وبك أصبحنا، وبك نحيا، وبك نموت، وإليك المصير."},
            {"7", "حسبي الله لا إله إلا هو، عليه توكلت وهو رب العرش العظيم."},
            {"1", "يا حي يا قيوم برحمتك أستغيث، أصلح لي شأني كله، ولا تكلني إلى نفسي طرفة عين."},
            {"100", "سبحان الله وبحمده."},
            morning ? null : new String[]{"1", "أعوذ بكلمات الله التامات من شر ما خلق."}
        };
        LinearLayout page = new LinearLayout(a);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(1);
        page.setPadding(a.dp(18), a.dp(18), a.dp(18), a.dp(18));
        a.label(page, morning ? "أذكار الصباح" : "أذكار المساء", 28, MainActivity.GOLD);
        for (String[] d : list) {
            if (d == null) continue;
            a.label(page, d[1], 22, text).setPadding(0, a.dp(24), 0, 0);
            int[] left = {Integer.parseInt(d[0])};
            TextView b = a.button(page, "المتبقي: " + left[0], false);
            b.setOnClickListener(v -> {
                if (left[0] > 0) left[0]--;
                b.setText(left[0] == 0 ? "تم ✓" : "المتبقي: " + left[0]);
            });
        }
        Dialog dialog = new Dialog(a, android.R.style.Theme_Material_NoActionBar);
        a.button(page, "إغلاق", true).setOnClickListener(v -> dialog.dismiss());
        ScrollView s = new ScrollView(a);
        s.setBackgroundColor(MainActivity.NAVY);
        s.setFitsSystemWindows(true);
        s.addView(page);
        dialog.setContentView(s);
        dialog.show();
    }
}
