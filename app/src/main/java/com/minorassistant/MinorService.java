package com.minorassistant;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

public class MinorService extends AccessibilityService {

    private static MinorService instance;

    // AccessibilityService.dispatchGesture aynı anda birden fazla ayrı gesture
    // çalıştırmaz. Bu nedenle tek bir zamanlayıcı kullanıp aynı ana denk gelen
    // MINOR ve POT dokunuşlarını tek GestureDescription içinde iki stroke olarak
    // gönderiyoruz. Farklı zamanlara denk gelenler sırayla gönderilir.
    private final Handler tapHandler = new Handler(Looper.getMainLooper());
    private static final long TAP_DURATION_MS = 40L;
    private static final long RETRY_DELAY_MS = 25L;

    private PrefsManager prefs;
    private FloatingPanel floatingPanel;

    private boolean minorRunning = false;
    private boolean potRunning = false;
    private boolean gestureInProgress = false;
    private boolean pendingMinorTap = false;
    private boolean pendingPotTap = false;

    private long nextMinorAt = 0L;
    private long nextPotAt = 0L;

    public static MinorService getInstance() {
        return instance;
    }

    private final Runnable tapScheduler = this::runTapScheduler;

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
        pendingMinorTap = false;
        nextMinorAt = SystemClock.uptimeMillis();
        requestScheduler();
        updatePanel();
    }

    public void stopMinor() {
        minorRunning = false;
        pendingMinorTap = false;
        tapHandler.removeCallbacks(tapScheduler);
        requestScheduler();
        updatePanel();
    }

    public boolean togglePot() {
        if (potRunning) stopPot();
        else startPot();
        return potRunning;
    }

    public void startPot() {
        if (potRunning) return;
        potRunning = true;
        pendingPotTap = false;
        nextPotAt = SystemClock.uptimeMillis();
        requestScheduler();
        updatePanel();
    }

    public void stopPot() {
        potRunning = false;
        pendingPotTap = false;
        tapHandler.removeCallbacks(tapScheduler);
        requestScheduler();
        updatePanel();
    }

    public void stopAll() {
        minorRunning = false;
        potRunning = false;
        pendingMinorTap = false;
        pendingPotTap = false;
        tapHandler.removeCallbacks(tapScheduler);
        updatePanel();
    }

    public boolean isMinorRunning() {
        return minorRunning;
    }

    public boolean isPotRunning() {
        return potRunning;
    }

    private void updatePanel() {
        if (floatingPanel != null) floatingPanel.updateStates();
    }

    private void requestScheduler() {
        tapHandler.removeCallbacks(tapScheduler);
        if (minorRunning || potRunning || pendingMinorTap || pendingPotTap) {
            tapHandler.post(tapScheduler);
        }
    }

    private void runTapScheduler() {
        if (prefs == null || gestureInProgress) return;

        long now = SystemClock.uptimeMillis();

        // Zamanı gelen her kanal için en fazla bir bekleyen dokunuş tutuyoruz.
        // Gecikme olduğunda peş peşe telafi dokunuşları göndererek oyunu
        // beklenmedik şekilde hızlandırmıyoruz.
        if (minorRunning && prefs.isMinorSet() && now >= nextMinorAt) {
            pendingMinorTap = true;
            nextMinorAt = now + Math.max(67, prefs.getMinorIntervalMs());
        }
        if (potRunning && prefs.isPotSet() && now >= nextPotAt) {
            pendingPotTap = true;
            nextPotAt = now + Math.max(100, prefs.getPotIntervalMs());
        }

        if (pendingMinorTap || pendingPotTap) {
            dispatchPendingTaps();
            return;
        }

        long nextAt = Long.MAX_VALUE;
        if (minorRunning && prefs.isMinorSet()) nextAt = Math.min(nextAt, nextMinorAt);
        if (potRunning && prefs.isPotSet()) nextAt = Math.min(nextAt, nextPotAt);
        if (nextAt != Long.MAX_VALUE) {
            tapHandler.postDelayed(tapScheduler, Math.max(1L, nextAt - now));
        }
    }

    private void dispatchPendingTaps() {
        GestureDescription.Builder builder = new GestureDescription.Builder();
        boolean sentMinor = pendingMinorTap && minorRunning && prefs.isMinorSet();
        boolean sentPot = pendingPotTap && potRunning && prefs.isPotSet();

        if (!sentMinor && !sentPot) {
            pendingMinorTap = false;
            pendingPotTap = false;
            requestScheduler();
            return;
        }

        if (sentMinor) {
            builder.addStroke(createTapStroke(prefs.getMinorX(), prefs.getMinorY()));
        }
        if (sentPot) {
            builder.addStroke(createTapStroke(prefs.getPotX(), prefs.getPotY()));
        }

        // Sadece kabul edilen gesture'ın bekleyen işaretlerini temizliyoruz.
        // dispatchGesture false dönerse 25 ms sonra yeniden denenecek.
        gestureInProgress = true;
        boolean accepted = dispatchGesture(builder.build(), new GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription gestureDescription) {
                gestureInProgress = false;
                requestScheduler();
            }

            @Override
            public void onCancelled(GestureDescription gestureDescription) {
                gestureInProgress = false;
                // İptal edilen dokunuşları, ilgili kanal hâlâ açıksa yeniden sıraya al.
                // Kullanıcı kanalı kapattıysa sonradan tekrar dokunma gönderme.
                if (sentMinor && minorRunning) pendingMinorTap = true;
                if (sentPot && potRunning) pendingPotTap = true;
                if (pendingMinorTap || pendingPotTap) {
                    tapHandler.postDelayed(tapScheduler, RETRY_DELAY_MS);
                } else {
                    requestScheduler();
                }
            }
        }, tapHandler);

        if (accepted) {
            if (sentMinor) pendingMinorTap = false;
            if (sentPot) pendingPotTap = false;
        } else {
            gestureInProgress = false;
            tapHandler.postDelayed(tapScheduler, RETRY_DELAY_MS);
        }
    }

    private GestureDescription.StrokeDescription createTapStroke(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);
        return new GestureDescription.StrokeDescription(path, 0L, TAP_DURATION_MS);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
        stopAll();
        gestureInProgress = false;
    }

    @Override
    public void onDestroy() {
        stopAll();
        tapHandler.removeCallbacksAndMessages(null);

        if (floatingPanel != null) {
            floatingPanel.destroy();
            floatingPanel = null;
        }

        instance = null;
        super.onDestroy();
    }
}
