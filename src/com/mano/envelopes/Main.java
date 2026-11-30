package com.mano.envelopes;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#06161A"), CARD = Color.parseColor("#0F2A30"), SKY = Color.parseColor("#38BDF8"), TXT = Color.parseColor("#E8FAFF"), SUB = Color.parseColor("#84AAB4"), GRN = Color.parseColor("#34D399"), RED = Color.parseColor("#F87171"), AMB = Color.parseColor("#FBBF24");
    SharedPreferences sp; JSONArray env; String month; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String money(long v) { return String.format(Locale.US, "%,d", v); }
    String key() { Calendar c = Calendar.getInstance(); return c.get(Calendar.YEAR) + "-" + (c.get(Calendar.MONTH) + 1); }
    void save() { sp.edit().putString("env", env.toString()).putString("month", month).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0); month = sp.getString("month", key());
        try { env = new JSONArray(sp.getString("env", "")); } catch (Exception e) {
            env = new JSONArray(); String[][] d = {{"🏠 إيجار وفواتير", "3000"}, {"🍽️ أكل", "4000"}, {"🚌 مواصلات", "1000"}, {"🎉 ترفيه", "800"}, {"💊 صحة", "500"}};
            try { for (String[] x : d) { JSONObject o = new JSONObject(); o.put("n", x[0]); o.put("b", Long.parseLong(x[1])); o.put("e", new JSONArray()); env.put(o); } } catch (Exception ex) {} }
        if (!month.equals(key())) { try { for (int i = 0; i < env.length(); i++) env.optJSONObject(i).put("e", new JSONArray()); } catch (Exception e) {} month = key(); sp.edit().putString("env", env.toString()).putString("month", month).apply(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); body.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(body); setContentView(sv); render();
    }

    long spent(JSONObject o) { long s = 0; JSONArray e = o.optJSONArray("e"); for (int i = 0; i < e.length(); i++) s += e.optJSONObject(i).optLong("a"); return s; }

    void render() {
        body.removeAllViews(); long B = 0, S = 0; for (int i = 0; i < env.length(); i++) { B += env.optJSONObject(i).optLong("b"); S += spent(env.optJSONObject(i)); }
        Calendar c = Calendar.getInstance(); int left = c.getActualMaximum(Calendar.DAY_OF_MONTH) - c.get(Calendar.DAY_OF_MONTH) + 1;
        body.addView(tv("✉️ الظروف", 30, SKY, true)); body.addView(tv("وزّع فلوسك في ظروف، واصرف من الظرف بس", 14, SUB, false));
        LinearLayout t = new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL); t.setPadding(dp(16), dp(16), dp(16), dp(16)); t.setBackground(bg(Color.parseColor("#0B4A63"), 20));
        long rem = B - S; t.addView(tv("المتبقي هذا الشهر", 13, SUB, false)); t.addView(tv(money(rem) + " ج.م", 30, rem >= 0 ? TXT : RED, true));
        t.addView(tv("الميزانية " + money(B) + "  •  المصروف " + money(S) + "  •  باقي " + left + " يوم", 13, TXT, false), lp(2));
        t.addView(tv(rem > 0 ? "💡 تقدر تصرف " + money(rem / left) + " ج.م في اليوم" : "⚠️ خلّصت ميزانية الشهر", 15, rem > 0 ? GRN : RED, true), lp(8)); body.addView(t, lp(14));
        for (int i = 0; i < env.length(); i++) {
            final int k = i; final JSONObject o = env.optJSONObject(i); long b = o.optLong("b"), s = spent(o);
            LinearLayout cd = new LinearLayout(this); cd.setOrientation(LinearLayout.VERTICAL); cd.setPadding(dp(16), dp(14), dp(16), dp(14)); cd.setBackground(bg(CARD, 18));
            cd.addView(tv(o.optString("n"), 17, TXT, true));
            long r = b - s; cd.addView(tv("باقي " + money(r) + " من " + money(b) + " ج.م", 14, r < 0 ? RED : r < b / 5 ? AMB : GRN, true), lp(2));
            LinearLayout bar = new LinearLayout(this); bar.setBackground(bg(Color.parseColor("#0A1D22"), 6)); float pc = b == 0 ? 1 : Math.min(1f, (float) s / b);
            View fill = new View(this); fill.setBackground(bg(s > b ? RED : pc > 0.8 ? AMB : SKY, 6)); bar.addView(fill, new LinearLayout.LayoutParams(0, dp(10), pc)); bar.addView(new View(this), new LinearLayout.LayoutParams(0, dp(10), 1 - pc)); cd.addView(bar, lp(8));
            TextView ad = tv("－ صرفت من الظرف", 14, Color.BLACK, true); ad.setGravity(Gravity.CENTER); ad.setPadding(dp(12), dp(9), dp(12), dp(9)); ad.setBackground(bg(SKY, 12)); ad.setOnClickListener(v -> spend(k)); cd.addView(ad, lp(10));
            cd.setOnLongClickListener(v -> { edit(k); return true; }); body.addView(cd, lp(10));
        }
        TextView add = tv("＋ ظرف جديد", 15, SKY, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(CARD, 16)); add.setOnClickListener(v -> edit(-1)); body.addView(add, lp(12));
        body.addView(tv("ضغطة طويلة على الظرف: تعديل الميزانية أو الحذف. الصرف يتصفّر أول كل شهر.", 12, SUB, false), lp(10));
    }

    EditText in(String h, boolean num) { EditText e = new EditText(this); e.setHint(h); e.setSingleLine(true); if (num) e.setInputType(InputType.TYPE_CLASS_NUMBER); return e; }

    void spend(final int k) {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText a = in("المبلغ (جنيه)", true), n = in("بند (اختياري)", false); f.addView(a); f.addView(n);
        new AlertDialog.Builder(this).setTitle(env.optJSONObject(k).optString("n")).setView(f).setPositiveButton("سجّل", (d, w) -> {
            try { long v = Long.parseLong(a.getText().toString()); JSONObject e = new JSONObject(); e.put("a", v); e.put("t", n.getText().toString()); env.optJSONObject(k).optJSONArray("e").put(e); save(); } catch (Exception x) { Toast.makeText(this, "اكتب مبلغ صحيح", Toast.LENGTH_SHORT).show(); } }).setNegativeButton("إلغاء", null).show();
    }

    void edit(final int k) {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = in("اسم الظرف", false), b = in("الميزانية الشهرية", true); if (k >= 0) { n.setText(env.optJSONObject(k).optString("n")); b.setText("" + env.optJSONObject(k).optLong("b")); } f.addView(n); f.addView(b);
        AlertDialog.Builder ab = new AlertDialog.Builder(this).setTitle(k >= 0 ? "تعديل الظرف" : "ظرف جديد").setView(f).setPositiveButton("حفظ", (d, w) -> {
            try { long v = Long.parseLong(b.getText().toString()); if (n.getText().toString().trim().isEmpty()) return;
                JSONObject o; if (k >= 0) o = env.optJSONObject(k); else { o = new JSONObject(); o.put("e", new JSONArray()); env.put(o); } o.put("n", n.getText().toString().trim()); o.put("b", v); save(); } catch (Exception x) { Toast.makeText(this, "اكتب ميزانية صحيحة", Toast.LENGTH_SHORT).show(); } }).setNegativeButton("إلغاء", null);
        if (k >= 0) ab.setNeutralButton("حذف", (d, w) -> { env.remove(k); save(); }); ab.show();
    }
}
