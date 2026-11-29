package vn.fffloatingswipe;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;

public class SwipeAccessibilityService extends AccessibilityService {
    private static SwipeAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager wm;
    private WindowManager.LayoutParams params;
    private TextView button;
    private SharedPreferences pref;
    private boolean visible = false;
    private boolean busy = false;
    private boolean connected = false;
    private boolean wantedVisible = false;
    private int swipeVersion = 0;

    public static SwipeAccessibilityService getInstance() { return instance; }
    public boolean isButtonVisible() { return visible; }

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        connected = true;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        pref = getSharedPreferences("swipe_settings", MODE_PRIVATE);
    }

    private int dp(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }

    private int buttonPixels() {
        return dp(pref.getInt("size", 62));
    }

    public void showFloatingButton() {
        if (!connected || wm == null) return;
        wantedVisible = true;
        if (busy) return;
        if (button == null) createFloatingButton();
        if (visible) return;
        try {
            wm.addView(button, params);
            visible = true;
        } catch (Exception ignored) {
            visible = false;
        }
    }

    public void hideFloatingButton() {
        wantedVisible = false;
        swipeVersion++;
        busy = false;
        removeOverlay();
    }

    private void removeOverlay() {
        if (wm != null && button != null && visible) {
            try { wm.removeViewImmediate(button); } catch (Exception ignored) { }
        }
        visible = false;
    }

    public void refreshButtonSize() {
        if (params == null) return;
        params.width = params.height = buttonPixels();
        if (visible && wm != null && button != null) {
            try { wm.updateViewLayout(button, params); } catch (Exception ignored) { }
        }
    }

    private void createFloatingButton() {
        button = new TextView(this);
        button.setText("VUỐT\n↑");
        button.setTextColor(Color.WHITE);
        button.setTextSize(15);
        button.setGravity(Gravity.CENTER);
        button.setTypeface(null, 1);
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(Color.argb(205, 224, 49, 63));
        background.setStroke(dp(2), Color.WHITE);
        button.setBackground(background);

        int size = buttonPixels();
        params = new WindowManager.LayoutParams(size, size,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = pref.getInt("button_x", dp(15));
        params.y = pref.getInt("button_y", dp(300));

        final int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        button.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            boolean dragged;

            @Override public boolean onTouch(View v, MotionEvent event) {
                if (busy) return true;
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = params.x;
                    startY = params.y;
                    dragged = false;
                    return true;
                }
                if (action == MotionEvent.ACTION_MOVE) {
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;
                    if (Math.abs(dx) > slop || Math.abs(dy) > slop) dragged = true;
                    if (dragged) {
                        int maxX = Math.max(0, getResources().getDisplayMetrics().widthPixels - params.width);
                        int maxY = Math.max(0, getResources().getDisplayMetrics().heightPixels - params.height);
                        params.x = Math.max(0, Math.min(maxX, startX + Math.round(dx)));
                        params.y = Math.max(0, Math.min(maxY, startY + Math.round(dy)));
                        if (visible) {
                            try { wm.updateViewLayout(button, params); } catch (Exception ignored) { }
                        }
                    }
                    return true;
                }
                if (action == MotionEvent.ACTION_UP) {
                    if (dragged) {
                        pref.edit().putInt("button_x", params.x)
                            .putInt("button_y", params.y).apply();
                    } else {
                        float sx = params.x + params.width / 2f;
                        float sy = params.y + params.height / 2f;
                        sendSwipe(sx, sy);
                    }
                    return true;
                }
                return true;
            }
        });
    }

    private void sendSwipe(float x, float y) {
        if (!connected || busy || !wantedVisible) return;
        busy = true;
        final int token = ++swipeVersion;
        int distance = Math.max(20, Math.min(400, pref.getInt("distance", 130)));
        int duration = Math.max(50, Math.min(450, pref.getInt("duration", 140)));
        float endY = Math.max(2f, y - distance);

        // Remove the accessibility overlay before injecting a gesture.
        // This does not override Android's restricted-setting protections.
        removeOverlay();
        handler.postDelayed(() -> {
            if (!connected || !wantedVisible || swipeVersion != token) return;
            Path path = new Path();
            path.moveTo(x, y);
            path.lineTo(x, endY);
            GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, duration))
                .build();
            boolean accepted = dispatchGesture(gesture,
                new GestureResultCallback() {
                    @Override public void onCompleted(GestureDescription description) {
                        restoreButton(token);
                    }
                    @Override public void onCancelled(GestureDescription description) {
                        restoreButton(token);
                    }
                }, handler);
            if (!accepted) restoreButton(token);
            handler.postDelayed(() -> restoreButton(token), duration + 500L);
        }, 65);
    }

    private void restoreButton(int token) {
        if (token != swipeVersion || !busy) return;
        busy = false;
        if (connected && wantedVisible) showFloatingButton();
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    @Override public void onDestroy() {
        connected = false;
        hideFloatingButton();
        handler.removeCallbacksAndMessages(null);
        if (instance == this) instance = null;
        super.onDestroy();
    }
}
