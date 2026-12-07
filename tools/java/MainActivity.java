package com.demo.panelpengembang;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private SharedPreferences sp;
    private LinearLayout root;
    private View statusDot;
    private TextView statusText;
    private TextView openBtn;
    private TextView panelBtn;
    private TextView targetText;
    private EditText intervalField;

    static class LogoView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        LogoView(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            float s = w / 108f;
            float rad = w * 0.23f;
            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(0, 0, 0, h, 0xFF1F2536, 0xFF090B10, Shader.TileMode.CLAMP));
            c.drawRoundRect(new RectF(0, 0, w, h), rad, rad, p);
            p.setShader(null);
            p.setStyle(Paint.Style.STROKE);
            p.setColor(0x26FFFFFF);
            p.setStrokeWidth(2f);
            c.drawRoundRect(new RectF(1, 1, w - 1, h - 1), rad, rad, p);
            p.setShader(new LinearGradient(0, 0, w, h, Ui.A1, Ui.A2, Shader.TileMode.CLAMP));
            p.setStrokeWidth(3f * s);
            p.setAlpha(120);
            c.drawCircle(54f * s, 54f * s, 25f * s, p);
            p.setAlpha(255);
            Path a = new Path();
            a.moveTo(44f * s, 38f * s);
            a.lineTo(44f * s, 70f * s);
            a.lineTo(51.5f * s, 62.5f * s);
            a.lineTo(56.5f * s, 73f * s);
            a.lineTo(61.5f * s, 70.8f * s);
            a.lineTo(56.6f * s, 60.5f * s);
            a.lineTo(67f * s, 60.5f * s);
            a.close();
            p.setStyle(Paint.Style.FILL);
            c.drawPath(a, p);
            p.setShader(null);
        }
    }

    private int dp(int v) {
        return Ui.dp(this, v);
    }

    private LinearLayout.LayoutParams lay(int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH, WRAP);
        p.setMargins(dp(l), dp(t), dp(r), dp(b));
        return p;
    }

    private LinearLayout hrow() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private LinearLayout card(String title) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(Ui.box(this, Ui.CARD, 18, Ui.LINE));
        c.setPadding(dp(16), dp(14), dp(16), dp(16));
        TextView t = Ui.text(this, title, 11, Ui.MU, true);
        t.setLetterSpacing(0.12f);
        c.addView(t, lay(0, 0, 0, 8));
        root.addView(c, lay(0, 0, 0, 12));
        return c;
    }

    private TextView button(String s) {
        TextView t = Ui.text(this, s, 14, Ui.TX, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(8), dp(13), dp(8), dp(13));
        t.setBackground(Ui.box(this, 0x0DFFFFFF, 14, Ui.LINE));
        return t;
    }

    private EditText numField(final String key, long def) {
        final EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_NUMBER);
        e.setText(String.valueOf(sp.getLong(key, def)));
        e.setTextColor(Ui.TX);
        e.setTextSize(15);
        e.setGravity(Gravity.CENTER);
        e.setBackground(Ui.box(this, 0x0DFFFFFF, 12, Ui.LINE));
        e.setPadding(dp(8), dp(10), dp(8), dp(10));
        e.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                long v = 0;
                try {
                    v = Long.parseLong(s.toString().trim());
                } catch (Exception ex) {
                    v = 0;
                }
                if (v < 0) {
                    v = 0;
                }
                if (v > 86400000L) {
                    v = 86400000L;
                }
                sp.edit().putLong(key, v).apply();
            }
        });
        return e;
    }

    private void fieldRow(LinearLayout parent, String label, String hint, EditText e) {
        LinearLayout row = hrow();
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.addView(Ui.text(this, label, 14, Ui.TX, false));
        left.addView(Ui.text(this, hint, 11, Ui.MU, false));
        row.addView(left, new LinearLayout.LayoutParams(0, WRAP, 1f));
        row.addView(e, new LinearLayout.LayoutParams(dp(110), WRAP));
        parent.addView(row, lay(0, 6, 0, 6));
    }

    @Override
    protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
        super.onCreate(state);
        sp = getSharedPreferences("ac", MODE_PRIVATE);
        getWindow().setBackgroundDrawable(new ColorDrawable(Ui.BG));
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);

        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        sv.setBackgroundColor(Ui.BG);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(dp(18), dp(20), dp(18), dp(28));
        sv.addView(root, new ViewGroup.LayoutParams(MATCH, WRAP));

        LinearLayout head = hrow();
        head.addView(new LogoView(this), new LinearLayout.LayoutParams(dp(56), dp(56)));
        LinearLayout tt = new LinearLayout(this);
        tt.setOrientation(LinearLayout.VERTICAL);
        tt.setPadding(dp(14), 0, 0, 0);
        tt.addView(Ui.text(this, "Auto Clicker", 22, Ui.TX, true));
        tt.addView(Ui.text(this, "Ketuk otomatis tanpa batas", 13, Ui.MU, false));
        head.addView(tt);
        root.addView(head, lay(0, 0, 0, 16));

        LinearLayout c0 = card("STATUS");
        LinearLayout sr = hrow();
        statusDot = new View(this);
        sr.addView(statusDot, new LinearLayout.LayoutParams(dp(10), dp(10)));
        statusText = Ui.text(this, "", 15, Ui.TX, true);
        statusText.setPadding(dp(10), 0, 0, 0);
        sr.addView(statusText);
        c0.addView(sr, lay(0, 0, 0, 10));
        openBtn = Ui.text(this, "Buka pengaturan aksesibilitas", 14, Ui.DARK, true);
        openBtn.setGravity(Gravity.CENTER);
        openBtn.setPadding(dp(8), dp(14), dp(8), dp(14));
        openBtn.setBackground(Ui.grad(this, 14));
        openBtn.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        c0.addView(openBtn, lay(0, 0, 0, 0));
        panelBtn = Ui.text(this, "", 14, Ui.DARK, true);
        panelBtn.setGravity(Gravity.CENTER);
        panelBtn.setPadding(dp(8), dp(14), dp(8), dp(14));
        panelBtn.setOnClickListener(v -> {
            ClickService s = ClickService.instance;
            if (s == null) {
                return;
            }
            if (s.isPanelShown()) {
                s.hidePanel();
            } else {
                s.showPanel();
            }
            refreshStatus();
        });
        c0.addView(panelBtn, lay(0, 0, 0, 0));
        c0.addView(Ui.text(this, "Aktifkan layanan Auto Clicker di Aksesibilitas. Kalau pilihannya abu-abu: "
                + "Info aplikasi, titik tiga di kanan atas, lalu Izinkan pengaturan dibatasi.", 11, Ui.MU, false),
                lay(0, 10, 0, 0));

        LinearLayout c1 = card("KECEPATAN");
        intervalField = numField("interval", 100);
        fieldRow(c1, "Jeda antar ketukan (ms)", "0 = secepat mungkin", intervalField);
        LinearLayout chips = hrow();
        final long[] vals = {0, 10, 50, 100, 500, 1000};
        String[] names = {"Maks", "10", "50", "100", "500", "1000"};
        for (int i = 0; i < vals.length; i++) {
            final long val = vals[i];
            TextView t = Ui.text(this, names[i], 12, Ui.TX, false);
            t.setGravity(Gravity.CENTER);
            t.setPadding(dp(2), dp(9), dp(2), dp(9));
            t.setBackground(Ui.box(this, 0x0DFFFFFF, 10, Ui.LINE));
            t.setOnClickListener(v -> intervalField.setText(String.valueOf(val)));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, WRAP, 1f);
            p.setMargins(dp(2), dp(4), dp(2), dp(4));
            chips.addView(t, p);
        }
        c1.addView(chips);
        fieldRow(c1, "Lama tekan (ms)", "Minimal 1", numField("hold", 20));
        c1.addView(Ui.text(this, "Tanpa batas dari aplikasi. Kecepatan nyata ditentukan Android dan perangkatmu.",
                11, Ui.MU, false), lay(0, 6, 0, 0));

        LinearLayout c2 = card("OTOMATIS");
        fieldRow(c2, "Jumlah putaran", "0 = terus sampai dihentikan", numField("loops", 0));
        fieldRow(c2, "Jeda sebelum mulai (detik)", "Hitung mundur setelah menekan Mulai", numField("delay", 0));
        fieldRow(c2, "Berhenti otomatis (detik)", "0 = tidak dibatasi", numField("dur", 0));

        LinearLayout c3 = card("TARGET");
        targetText = Ui.text(this, "", 14, Ui.TX, false);
        c3.addView(targetText, lay(0, 0, 0, 8));
        TextView clear = button("Hapus semua target");
        clear.setOnClickListener(v -> {
            ClickService s = ClickService.instance;
            if (s != null) {
                s.clearTargets();
            } else {
                sp.edit().putString("pts", "").apply();
            }
            Toast.makeText(this, "Semua target dihapus", Toast.LENGTH_SHORT).show();
            refreshStatus();
        });
        c3.addView(clear, lay(0, 0, 0, 0));
        c3.addView(Ui.text(this, "Di panel melayang: tombol + menambah target, tombol minus menghapus yang terakhir. "
                + "Geser lingkaran bernomor ke titik yang mau diketuk. Target diketuk berurutan sesuai nomor.",
                11, Ui.MU, false), lay(0, 10, 0, 0));

        setContentView(sv);
        refreshStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private int countTargets() {
        String s = sp.getString("pts", "");
        if (s.length() == 0) {
            return 0;
        }
        int n = 0;
        for (String part : s.split(";")) {
            if (part.length() > 2) {
                n++;
            }
        }
        return n;
    }

    private void refreshStatus() {
        boolean on = ClickService.instance != null;
        statusDot.setBackground(Ui.oval(this, on ? Ui.OK : Ui.BAD, 0, false));
        statusText.setText(on ? "Layanan aktif" : "Layanan belum aktif");
        openBtn.setVisibility(on ? View.GONE : View.VISIBLE);
        panelBtn.setVisibility(on ? View.VISIBLE : View.GONE);
        boolean shown = on && ClickService.instance.isPanelShown();
        panelBtn.setText(shown ? "Sembunyikan panel" : "Tampilkan panel");
        panelBtn.setTextColor(shown ? Ui.TX : Ui.DARK);
        panelBtn.setBackground(shown ? Ui.box(this, 0x1AFFFFFF, 14, Ui.LINE) : Ui.grad(this, 14));
        targetText.setText(countTargets() + " target tersimpan");
    }
}
