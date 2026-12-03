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

    private final Handler minorHandler = new Handler(Looper.getMainLooper());
    private final Handler potHandler = new Handler(Looper.getMainLooper());

    private PrefsManager prefs;
    private FloatingPanel floatingPanel;

    private boolean minorRunning = false;
    private boolean potRunning = false;

    // Tek seferde yalnızca bir enjeksiyon aktiftir; kullanıcı parmağındaki
    // hareket ve dokunuşlar diğer zamanlayıcı tarafından kesilmez.
    private boolean gestureInProgress = false;

    private static final long TAP_DURATION_MS = 40L;

    public static MinorService getInstance() {
        return instance;
    }

    private final Runnable minorRunnable = new Runnable() {
        @Override
        public void run() {
            if (!minorRunning) return;

            if (!gestureInProgress && prefs.isMinorSet()) {
                performTap(prefs.getMinorX(), prefs.getMinorY());
            }

            minorHandler.postDelayed(this, Math.max(67, prefs.getMinorIntervalMs()));
        }
    };

    private final Runnable potRunnable = new Runnable() {
        @Override
        public void run() {
            if (!potRunning) return;

            if (!gestureInProgress && prefs.isPotSet()) {
                performTap(prefs.getPotX(), prefs.getPotY());
            }

            potHandler.postDelayed(this, Math.max(100, prefs.getPotIntervalMs()));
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
        if (minorRunning) stopMinor();
        else startMinor();
        return minorRunning;
    }

    public void startMinor() {
        if (minorRunning) return;
        minorRunning = true;
        minorHandler.removeCallbacks(minorRunnable);
        minorHandler.post(minorRunnable);
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    public void stopMinor() {
        minorRunning = false;
        minorHandler.removeCallbacks(minorRunnable);
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    public boolean togglePot() {
        if (potRunning) stopPot();
        else startPot();
        return potRunning;
    }

    public void startPot() {
        if (potRunning) return;
        potRunning = true;
        potHandler.removeCallbacks(potRunnable);
        potHandler.post(potRunnable);
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    public void stopPot() {
        potRunning = false;
        potHandler.removeCallbacks(potRunnable);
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
        if (x < 0f || y < 0f) return;

        gestureInProgress = true;

        Path path = new Path();
        path.moveTo(x, y);

        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0L, TAP_DURATION_MS);

        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(stroke);

        dispatchGesture(builder.build(), new GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription gestureDescription) {
                gestureInProgress = false;
            }

            @Override
            public void onCancelled(GestureDescription gestureDescription) {
                gestureInProgress = false;
            }
        }, minorHandler);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
        gestureInProgress = false;
        stopAll();
    }

    @Override
    public void onDestroy() {
        stopAll();
        minorHandler.removeCallbacksAndMessages(null);
        potHandler.removeCallbacksAndMessages(null);

        if (floatingPanel != null) {
            floatingPanel.destroy();
            floatingPanel = null;
        }

        instance = null;
        super.onDestroy();
    }
}
