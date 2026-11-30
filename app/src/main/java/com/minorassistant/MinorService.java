package com.minorassistant;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

public class MinorService extends AccessibilityService {

    private static MinorService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private PrefsManager prefs;
    private FloatingPanel floatingPanel;

    private boolean minorRunning = false;
    private boolean potRunning = false;

    public static MinorService getInstance() {
        return instance;
    }

    private final Runnable minorRunnable = new Runnable() {
        @Override
        public void run() {
            if (!minorRunning) return;
            performTap(prefs.getMinorX(), prefs.getMinorY());
            handler.postDelayed(this, prefs.getMinorIntervalMs());
        }
    };

    private final Runnable potRunnable = new Runnable() {
        @Override
        public void run() {
            if (!potRunning) return;
            performTap(prefs.getPotX(), prefs.getPotY());
            handler.postDelayed(this, prefs.getPotIntervalMs());
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        prefs = new PrefsManager(this);
        if (Settings.canDrawOverlays(this)) {
            showFloatingPanel();
        }
    }

    public void showFloatingPanel() {
        if (floatingPanel == null && Settings.canDrawOverlays(this)) {
            floatingPanel = new FloatingPanel(this, prefs);
            floatingPanel.show();
        }
    }

    public void hideFloatingPanel() {
        stopAll();
        if (floatingPanel != null) {
            floatingPanel.destroy();
            floatingPanel = null;
        }
    }

    public boolean toggleMinor() {
        if (minorRunning) {
            stopMinor();
        } else {
            startMinor();
        }
        return minorRunning;
    }

    public void startMinor() {
        if (minorRunning) return;
        minorRunning = true;
        handler.removeCallbacks(minorRunnable);
        handler.post(minorRunnable);
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    public void stopMinor() {
        minorRunning = false;
        handler.removeCallbacks(minorRunnable);
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    public boolean togglePot() {
        if (potRunning) {
            stopPot();
        } else {
            startPot();
        }
        return potRunning;
    }

    public void startPot() {
        if (potRunning) return;
        potRunning = true;
        handler.removeCallbacks(potRunnable);
        handler.post(potRunnable);
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    public void stopPot() {
        potRunning = false;
        handler.removeCallbacks(potRunnable);
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    public void stopAll() {
        stopMinor();
        stopPot();
    }

    public boolean isMinorRunning() {
        return minorRunning;
    }

    public boolean isPotRunning() {
        return potRunning;
    }

    private void performTap(float x, float y) {
        if (x < 0 || y < 0) return;
        Path path = new Path();
        path.moveTo(x, y);
        // Kısa (12ms) tek dokunuş darbesi: diğer parmağın dokunuşunu en az etkileyecek süre
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0, 12);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(stroke);
        dispatchGesture(builder.build(), null, null);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
        stopAll();
    }

    @Override
    public void onDestroy() {
        stopAll();
        hideFloatingPanel();
        instance = null;
        super.onDestroy();
    }
}
