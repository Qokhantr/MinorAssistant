package com.minorassistant;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity {

    private TextView txtShizuku;
    private final android.os.Handler statusHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable statusTick = new Runnable() {
        public void run() { refreshStatus(); statusHandler.postDelayed(this, 1000); }
    };
    private final rikka.shizuku.Shizuku.OnRequestPermissionResultListener permissionResult = (code, result) -> runOnUiThread(() -> {
        refreshStatus();
        if (MinorService.getInstance() != null) MinorService.getInstance().connectShell();
    });
    private TextView txtOverlayStatus;
    private TextView txtAccessStatus;

    private int dp(int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()
        );
    }

    private GradientDrawable cardBg(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0D1117"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));

        TextView title = new TextView(this);
        title.setText("Minor Assistant");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Retromyko için Çift Noktalı Otomatik Tıklama Yardımcısı (MINOR + POT)");
        subtitle.setTextColor(Color.parseColor("#8B949E"));
        subtitle.setTextSize(14);
        subtitle.setPadding(0, dp(4), 0, dp(20));
        root.addView(subtitle);

        // İzin Kartı
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(cardBg(Color.parseColor("#161B22"), 12));

        txtOverlayStatus = new TextView(this);
        txtOverlayStatus.setTextSize(15);
        card.addView(txtOverlayStatus);

        Button btnOverlay = new Button(this);
        btnOverlay.setText("1. Ekran Üstü Gösterim İznini Aç");
        btnOverlay.setAllCaps(false);
        btnOverlay.setTextColor(Color.WHITE);
        btnOverlay.setBackground(cardBg(Color.parseColor("#1F6FEB"), 8));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp1.topMargin = dp(8);
        lp1.bottomMargin = dp(16);
        btnOverlay.setLayoutParams(lp1);
        btnOverlay.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        });
        card.addView(btnOverlay);

        txtAccessStatus = new TextView(this);
        txtAccessStatus.setTextSize(15);
        card.addView(txtAccessStatus);

        Button btnAccess = new Button(this);
        btnAccess.setText("2. Erişilebilirlik Servisini Aç");
        btnAccess.setAllCaps(false);
        btnAccess.setTextColor(Color.WHITE);
        btnAccess.setBackground(cardBg(Color.parseColor("#238636"), 8));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.topMargin = dp(8);
        btnAccess.setLayoutParams(lp2);
        btnAccess.setOnClickListener(v -> {
            Toast.makeText(this, "İndirilen uygulamalar kısmından Minor Assistant'ı aktif edin", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        });
        card.addView(btnAccess);

        txtShizuku = new TextView(this);
        card.addView(txtShizuku);
        Button shizukuButton = new Button(this);
        shizukuButton.setText("3. Shizuku izni ver / bağlan");
        shizukuButton.setOnClickListener(v -> {
            try {
                if (!rikka.shizuku.Shizuku.pingBinder()) { Toast.makeText(this, "Shizuku uygulamasını başlatın", Toast.LENGTH_SHORT).show(); return; }
                if (rikka.shizuku.Shizuku.checkSelfPermission() != 0) rikka.shizuku.Shizuku.requestPermission(42);
                else if (MinorService.getInstance() != null) MinorService.getInstance().connectShell();
                refreshStatus();
            } catch (Exception e) { Toast.makeText(this, "Shizuku bağlantı hatası", Toast.LENGTH_SHORT).show(); }
        });
        card.addView(shizukuButton);
        rikka.shizuku.Shizuku.addRequestPermissionResultListener(permissionResult);
        root.addView(card);

        Button btnShowPanel = new Button(this);
        btnShowPanel.setText("Kayan Paneli Ekrana Getir");
        btnShowPanel.setAllCaps(false);
        btnShowPanel.setTextColor(Color.WHITE);
        btnShowPanel.setBackground(cardBg(Color.parseColor("#8957E5"), 10));
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp3.topMargin = dp(20);
        btnShowPanel.setLayoutParams(lp3);
        btnShowPanel.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Önce ekran üstü gösterim izni verin", Toast.LENGTH_SHORT).show();
                return;
            }
            MinorService svc = MinorService.getInstance();
            if (svc == null) {
                Toast.makeText(this, "Önce Erişilebilirlik Servisini aktif edin", Toast.LENGTH_SHORT).show();
                return;
            }
            svc.showFloatingPanel();
            Toast.makeText(this, "Kayan panel aktif! Şimdi Chrome'a geçebilirsiniz.", Toast.LENGTH_SHORT).show();
        });
        root.addView(btnShowPanel);

        TextView guide = new TextView(this);
        guide.setText("\nKullanım:\n"
                + "• Üç izni de verin ve kayan paneli açın.\n"
                + "• Paneldeki ⚙ simgesine basarak MINOR ve POT noktalarını ekranda seçin.\n"
                + "• MINOR (3–15/sn) ve POT (100–2000ms) düğmeleriyle tek dokunuşla başlatıp durdurun.\n"
                + "• Poco X7 Pro (HyperOS/MIUI): Erişilebilirlik ayarı kısıtlıysa Uygulama Bilgisi > Sağ üst menü > Kısıtlı ayarlara izin ver seçeneğini açın.");
        guide.setTextColor(Color.parseColor("#C9D1D9"));
        guide.setTextSize(13);
        guide.setPadding(0, dp(16), 0, 0);
        root.addView(guide);

        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        statusHandler.removeCallbacks(statusTick);
        statusHandler.post(statusTick);
        if (MinorService.getInstance() != null) MinorService.getInstance().connectShell();
        refreshStatus();
        if (Settings.canDrawOverlays(this) && MinorService.getInstance() != null) {
            MinorService.getInstance().showFloatingPanel();
        }
    }

    private void refreshStatus() {
        boolean shizukuOk = false;
        try { shizukuOk = rikka.shizuku.Shizuku.pingBinder() && rikka.shizuku.Shizuku.checkSelfPermission() == 0; } catch (Exception ignored) {}
        MinorService service = MinorService.getInstance();
        txtShizuku.setText(shizukuOk ? "Shizuku: İZİN VAR / " + (service == null ? "ERİŞİLEBİLİRLİK BEKLENİYOR" : service.getConnectionStatus()) : "Shizuku: BAĞLANTI / İZİN GEREKLİ");
        txtShizuku.setTextColor(Color.WHITE);
        boolean overlayOk = Settings.canDrawOverlays(this);
        txtOverlayStatus.setText(overlayOk
                ? "Ekran Üstü Gösterim: AKTİF ✓"
                : "Ekran Üstü Gösterim: KAPALI ✗");
        txtOverlayStatus.setTextColor(overlayOk
                ? Color.parseColor("#3FB950")
                : Color.parseColor("#F85149"));

        boolean accessOk = isAccessibilityEnabled();
        txtAccessStatus.setText(accessOk
                ? "Erişilebilirlik Servisi: AKTİF ✓"
                : "Erişilebilirlik Servisi: KAPALI ✗");
        txtAccessStatus.setTextColor(accessOk
                ? Color.parseColor("#3FB950")
                : Color.parseColor("#F85149"));
    }

    @Override protected void onPause() {
        statusHandler.removeCallbacks(statusTick);
        super.onPause();
    }

    @Override protected void onDestroy() {
        statusHandler.removeCallbacks(statusTick);
        rikka.shizuku.Shizuku.removeRequestPermissionResultListener(permissionResult);
        super.onDestroy();
    }

    private boolean isAccessibilityEnabled() {
        AccessibilityManager am = (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (am == null) return false;
        List<AccessibilityServiceInfo> list = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
        for (AccessibilityServiceInfo info : list) {
            if (info.getId() != null && info.getId().contains(getPackageName())) {
                return true;
            }
        }
        return false;
    }
}
