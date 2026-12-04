package com.minorassistant;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.widget.Toast;
import rikka.shizuku.Shizuku;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

public class MinorService extends AccessibilityService {

    private static MinorService instance;

    private final Handler tapHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private ITapService shell;
    private boolean bound;
    private boolean destroyed;
    private ServiceConnection connection;
    private String connectionStatus = "BEKLENİYOR";
    private final Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(
        new ComponentName("com.minorassistant", "com.minorassistant.ShellTapService"))
        .daemon(false).processNameSuffix("tap").version(3);
    private final Runnable retry = this::connectShell;
    private final Runnable timeout = () -> {
        if (shell == null && bound) failConnection("Bağlantı zaman aşımı", null);
    };
    private final Shizuku.OnBinderDeadListener dead = () -> tapHandler.post(() -> failConnection("Shizuku bağlantısı kesildi", null));
    private final Shizuku.OnBinderReceivedListener received = () -> tapHandler.post(this::connectShell);
    public String getConnectionStatus() { return connectionStatus; }
    private void failConnection(String reason, Throwable error) {
        if (destroyed) return;
        android.util.Log.w("MinorService", reason, error);
        connectionStatus = reason;
        shell = null;
        stopAll();
        releaseConnection();
        tapHandler.removeCallbacks(retry);
        tapHandler.postDelayed(retry, 5000);
    }
    private void releaseConnection() {
        tapHandler.removeCallbacks(timeout);
        ServiceConnection old = connection;
        connection = null;
        bound = false;
        if (old != null) {
            try { Shizuku.unbindUserService(args, old, true); }
            catch (Exception e) { android.util.Log.w("MinorService", "unbind", e); }
        }
    }
    public void connectShell() {
        if (destroyed || bound || shell != null) return;
        tapHandler.removeCallbacks(retry);
        try {
            if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != 0) {
                connectionStatus = "İZİN / SHIZUKU GEREKLİ";
                tapHandler.postDelayed(retry, 5000);
                return;
            }
            connectionStatus = "BAĞLANIYOR";
            connection = new ServiceConnection() {
                public void onServiceConnected(ComponentName name, IBinder binder) {
                    tapHandler.post(() -> {
                        if (destroyed || connection != this) return;
                        tapHandler.removeCallbacks(timeout);
                        try {
                            binder.linkToDeath(() -> tapHandler.post(() -> {
                                if (connection == this) failConnection("Binder bağlantısı kesildi", null);
                            }), 0);
                            shell = ITapService.Stub.asInterface(binder);
                            connectionStatus = "BAĞLI";
                            android.util.Log.i("MinorService", "ShellTapService connected");
                        } catch (Exception e) { failConnection("Binder hatası", e); }
                    });
                }
                public void onServiceDisconnected(ComponentName name) {
                    tapHandler.post(() -> { if (connection == this) failConnection("Servis ayrıldı", null); });
                }
            };
            bound = true;
            android.util.Log.i("MinorService", "Binding ShellTapService");
            Shizuku.bindUserService(args, connection);
            tapHandler.postDelayed(timeout, 12000);
        } catch (Exception e) { failConnection("Bağlantı hatası", e); }
    }
    private boolean ready() {
        if (shell != null && shell.asBinder().isBinderAlive()) return true;
        if (shell != null) failConnection("Binder geçersiz", null);
        connectShell();
        Toast.makeText(this, connectionStatus, Toast.LENGTH_SHORT).show();
        return false;
    }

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
        Shizuku.addBinderDeadListener(dead);
        Shizuku.addBinderReceivedListener(received);
        connectShell();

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
        if (minorRunning || !ready()) return;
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
        if (potRunning || !ready()) return;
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

    private boolean lastWasMinor;
    private void dispatchPendingTaps() {
        final boolean m = pendingMinorTap && minorRunning && prefs.isMinorSet();
        final boolean p = pendingPotTap && potRunning && prefs.isPotSet();
        pendingMinorTap = pendingPotTap = false;
        if (!m && !p) { requestScheduler(); return; }
        final ITapService target = shell;
        if (target == null) { stopAll(); return; }
        final boolean chooseMinor = m && (!p || !lastWasMinor);
        lastWasMinor = chooseMinor;
        final int x = Math.round(chooseMinor ? prefs.getMinorX() : prefs.getPotX());
        final int y = Math.round(chooseMinor ? prefs.getMinorY() : prefs.getPotY());
        // Tek uçuşta tek komut: kuyruk birikmez. İkinci kanal sıradaki turda işlenir.
        if (m && p) { if (chooseMinor) pendingPotTap = true; else pendingMinorTap = true; }
        gestureInProgress = true;
        worker.execute(() -> {
            boolean ok = false;
            try { ok = target.tap(x, y); } catch (Exception e) { android.util.Log.e("MinorService", "tap failed", e); }
            final boolean success = ok;
            tapHandler.post(() -> {
                gestureInProgress = false;
                if (!success) { stopAll(); Toast.makeText(this, "Shizuku dokunma hatası", Toast.LENGTH_SHORT).show(); }
                else requestScheduler();
            });
        });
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
        Shizuku.removeBinderDeadListener(dead);
        destroyed = true;
        Shizuku.removeBinderReceivedListener(received);
        releaseConnection();
        shell = null;
        worker.shutdownNow();
        tapHandler.removeCallbacksAndMessages(null);

        if (floatingPanel != null) {
            floatingPanel.destroy();
            floatingPanel = null;
        }

        instance = null;
        super.onDestroy();
    }
}
