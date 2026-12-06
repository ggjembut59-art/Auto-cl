package com.demo.panelpengembang;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class ClickService extends AccessibilityService {
    public static ClickService instance;
    private static final int MARK = 46;

    private WindowManager wm;
    private SharedPreferences sp;
    private final Handler h = new Handler(Looper.getMainLooper());
    private LinearLayout panel;
    private WindowManager.LayoutParams plp;
    private TextView playBtn;
    private TextView info;
    private final ArrayList<int[]> pts = new ArrayList<>();
    private final ArrayList<TextView> marks = new ArrayList<>();
    private final ArrayList<WindowManager.LayoutParams> mlps = new ArrayList<>();
    private boolean running = false;
    private boolean shown = false;
    private int token = 0;
    private int idx = 0;
    private int cycles = 0;
    private long taps = 0;
    private long runStart = 0;
    private long lastUi = 0;

    private int dp(int v) {
        return Ui.dp(this, v);
    }

    private int flags() {
        return WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        sp = getSharedPreferences("ac", MODE_PRIVATE);
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        loadPoints();
        if (sp.getBoolean("panel", true)) {
            showPanel();
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public boolean onUnbind(Intent intent) {
        removeViews();
        instance = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        removeViews();
        instance = null;
        super.onDestroy();
    }

    public boolean isPanelShown() {
        return shown;
    }

    public void showPanel() {
        if (shown || wm == null) {
            return;
        }
        buildPanel();
        for (int i = 0; i < pts.size(); i++) {
            addMarker(i);
        }
        shown = true;
        sp.edit().putBoolean("panel", true).apply();
        updateInfo();
    }

    public void hidePanel() {
        removeViews();
        sp.edit().putBoolean("panel", false).apply();
    }

    private void removeViews() {
        stopRun();
        for (TextView m : marks) {
            try {
                wm.removeView(m);
            } catch (Exception ignored) {
            }
        }
        marks.clear();
        mlps.clear();
        if (panel != null) {
            try {
                wm.removeView(panel);
            } catch (Exception ignored) {
            }
            panel = null;
        }
        shown = false;
    }

    private TextView round(String s, int size, boolean primary) {
        TextView t = Ui.text(this, s, 16, primary ? Ui.DARK : Ui.TX, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.oval(this, 0x14FFFFFF, Ui.LINE, primary));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(size), dp(size));
        p.setMargins(dp(3), 0, dp(3), 0);
        t.setLayoutParams(p);
        return t;
    }

    private void buildPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setBackground(Ui.box(this, 0xF0141821, 30, Ui.LINE));
        panel.setPadding(dp(8), dp(6), dp(8), dp(6));

        TextView grip = Ui.text(this, "\u22EE", 20, Ui.MU, true);
        grip.setPadding(dp(8), dp(4), dp(8), dp(4));
        playBtn = round("\u25B6", 44, true);
        TextView add = round("+", 38, false);
        TextView del = round("\u2212", 38, false);
        info = Ui.text(this, "", 12, Ui.MU, false);
        info.setGravity(Gravity.CENTER);
        info.setMinWidth(dp(72));
        TextView gear = round("\u2699", 34, false);
        TextView close = round("\u2715", 34, false);

        panel.addView(grip);
        panel.addView(playBtn);
        panel.addView(add);
        panel.addView(del);
        panel.addView(info);
        panel.addView(gear);
        panel.addView(close);

        plp = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, flags(), PixelFormat.TRANSLUCENT);
        plp.gravity = Gravity.TOP | Gravity.START;
        plp.x = sp.getInt("px", dp(16));
        plp.y = sp.getInt("py", dp(140));

        grip.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy;
            float tx, ty;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        sx = plp.x;
                        sy = plp.y;
                        tx = e.getRawX();
                        ty = e.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        plp.x = sx + (int) (e.getRawX() - tx);
                        plp.y = sy + (int) (e.getRawY() - ty);
                        wm.updateViewLayout(panel, plp);
                        return true;
                    case MotionEvent.ACTION_UP:
                        sp.edit().putInt("px", plp.x).putInt("py", plp.y).apply();
                        return true;
                }
                return false;
            }
        });

        playBtn.setOnClickListener(v -> {
            if (running) {
                stopRun();
            } else {
                startRun();
            }
        });
        add.setOnClickListener(v -> addTarget());
        del.setOnClickListener(v -> removeTarget());
        gear.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });
        close.setOnClickListener(v -> hidePanel());

        wm.addView(panel, plp);
    }

    private void addMarker(final int i) {
        final TextView m = Ui.text(this, String.valueOf(i + 1), 14, Ui.TX, true);
        m.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(0x88101826);
        g.setStroke(dp(2), Ui.A1);
        m.setBackground(g);
        final int size = dp(MARK);
        final WindowManager.LayoutParams lp = new WindowManager.LayoutParams(size, size,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, flags(), PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        int[] p = pts.get(i);
        lp.x = p[0] - size / 2;
        lp.y = p[1] - size / 2;
        if (running) {
            lp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            m.setAlpha(0.45f);
        }
        m.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy;
            float tx, ty;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                if (running) {
                    return false;
                }
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        sx = lp.x;
                        sy = lp.y;
                        tx = e.getRawX();
                        ty = e.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = sx + (int) (e.getRawX() - tx);
                        lp.y = sy + (int) (e.getRawY() - ty);
                        wm.updateViewLayout(m, lp);
                        pts.set(i, new int[]{lp.x + size / 2, lp.y + size / 2});
                        return true;
                    case MotionEvent.ACTION_UP:
                        savePoints();
                        return true;
                }
                return false;
            }
        });
        wm.addView(m, lp);
        marks.add(m);
        mlps.add(lp);
    }

    public void addTarget() {
        if (!shown || running) {
            return;
        }
        if (pts.size() >= 30) {
            toast("Maksimal 30 target");
            return;
        }
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int n = pts.size();
        int cx = dm.widthPixels / 2 + (n % 5 - 2) * dp(32);
        int cy = dm.heightPixels / 2 + (n / 5) * dp(32);
        pts.add(new int[]{cx, cy});
        addMarker(n);
        savePoints();
        updateInfo();
    }

    public void removeTarget() {
        if (!shown || running || pts.isEmpty()) {
            return;
        }
        int i = pts.size() - 1;
        try {
            wm.removeView(marks.get(i));
        } catch (Exception ignored) {
        }
        marks.remove(i);
        mlps.remove(i);
        pts.remove(i);
        savePoints();
        updateInfo();
    }

    public void clearTargets() {
        stopRun();
        for (TextView m : marks) {
            try {
                wm.removeView(m);
            } catch (Exception ignored) {
            }
        }
        marks.clear();
        mlps.clear();
        pts.clear();
        savePoints();
        updateInfo();
    }

    private void savePoints() {
        StringBuilder sb = new StringBuilder();
        for (int[] p : pts) {
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(p[0]).append(',').append(p[1]);
        }
        sp.edit().putString("pts", sb.toString()).apply();
    }

    private void loadPoints() {
        pts.clear();
        String s = sp.getString("pts", "");
        if (s.length() == 0) {
            return;
        }
        for (String part : s.split(";")) {
            String[] xy = part.split(",");
            if (xy.length == 2) {
                try {
                    pts.add(new int[]{Integer.parseInt(xy[0]), Integer.parseInt(xy[1])});
                } catch (Exception ignored) {
                }
            }
        }
    }

    private void setMarkersLocked(boolean lock) {
        for (int i = 0; i < marks.size(); i++) {
            WindowManager.LayoutParams lp = mlps.get(i);
            if (lock) {
                lp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            } else {
                lp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            }
            marks.get(i).setAlpha(lock ? 0.45f : 1f);
            try {
                wm.updateViewLayout(marks.get(i), lp);
            } catch (Exception ignored) {
            }
        }
    }

    private void updateInfo() {
        if (info == null) {
            return;
        }
        info.setText(running ? (taps + " tap") : (pts.size() + " target"));
    }

    private void startRun() {
        if (running) {
            return;
        }
        if (pts.isEmpty()) {
            toast("Tambah target dulu dengan tombol +");
            return;
        }
        running = true;
        token++;
        final int t = token;
        idx = 0;
        cycles = 0;
        taps = 0;
        setMarkersLocked(true);
        if (playBtn != null) {
            playBtn.setText("\u25A0");
        }
        long delay = Math.max(0, sp.getLong("delay", 0)) * 1000L;
        waitStart(t, SystemClock.uptimeMillis() + delay);
    }

    private void waitStart(final int t, final long startAt) {
        if (!running || t != token) {
            return;
        }
        long left = startAt - SystemClock.uptimeMillis();
        if (left > 0) {
            if (info != null) {
                info.setText("Mulai " + (left / 1000 + 1) + " dtk");
            }
            h.postDelayed(() -> waitStart(t, startAt), 200);
            return;
        }
        runStart = SystemClock.uptimeMillis();
        updateInfo();
        tick(t);
    }

    private void stopRun() {
        if (!running) {
            return;
        }
        running = false;
        token++;
        setMarkersLocked(false);
        if (playBtn != null) {
            playBtn.setText("\u25B6");
        }
        updateInfo();
    }

    private void tick(final int t) {
        if (!running || t != token || pts.isEmpty()) {
            return;
        }
        long dur = sp.getLong("dur", 0) * 1000L;
        if (dur > 0 && SystemClock.uptimeMillis() - runStart >= dur) {
            stopRun();
            return;
        }
        int[] p = pts.get(idx % pts.size());
        Path path = new Path();
        path.moveTo(p[0], p[1]);
        long hold = Math.max(1, Math.min(60000, sp.getLong("hold", 20)));
        GestureDescription.Builder b = new GestureDescription.Builder();
        b.addStroke(new GestureDescription.StrokeDescription(path, 0, hold));
        boolean ok = dispatchGesture(b.build(), new AccessibilityService.GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription gestureDescription) {
                after(t, true);
            }

            @Override
            public void onCancelled(GestureDescription gestureDescription) {
                after(t, false);
            }
        }, null);
        if (!ok) {
            after(t, false);
        }
    }

    private void after(final int t, boolean ok) {
        if (!running || t != token) {
            return;
        }
        if (ok) {
            taps++;
        }
        idx++;
        if (idx >= pts.size()) {
            idx = 0;
            cycles++;
            long loops = sp.getLong("loops", 0);
            if (loops > 0 && cycles >= loops) {
                stopRun();
                return;
            }
        }
        long now = SystemClock.uptimeMillis();
        if (now - lastUi > 150) {
            lastUi = now;
            updateInfo();
        }
        long iv = sp.getLong("interval", 100);
        long wait = ok ? iv : Math.max(iv, 30);
        if (wait <= 0) {
            h.post(() -> tick(t));
        } else {
            h.postDelayed(() -> tick(t), wait);
        }
    }
          }
