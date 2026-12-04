package com.minorassistant;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class FloatingPanel implements SeekBar.OnSeekBarChangeListener {

    private final MinorService service;
    private final PrefsManager prefs;
    private final WindowManager windowManager;

    private LinearLayout rootLayout;
    private LinearLayout settingsContainer;
    private WindowManager.LayoutParams panelParams;

    private Button btnMinorToggle;
    private Button btnPotToggle;
    private TextView txtMinorSpeedBadge;
    private TextView txtPotSpeedBadge;
    private TextView txtMinorCoords;
    private TextView txtPotCoords;
    private TextView txtMinorSliderLabel;
    private TextView txtPotSliderLabel;

    private View targetOverlay;
    private RoundJoystick roundJoystick;
    private boolean expanded = false;

    public FloatingPanel(MinorService service, PrefsManager prefs) {
        this.service = service;
        this.prefs = prefs;
        this.windowManager = (WindowManager) service.getSystemService(Context.WINDOW_SERVICE);
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                service.getResources().getDisplayMetrics()
        );
    }

    private GradientDrawable roundBg(int color, int radiusDp, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private int getOverlayType() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
    }

    @SuppressLint("ClickableViewAccessibility")
    public void show() {
        if (rootLayout != null) return;

        rootLayout = new LinearLayout(service);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setPadding(dp(8), dp(8), dp(8), dp(8));
        rootLayout.setBackground(roundBg(Color.parseColor("#E6161B22"), 14,
                Color.parseColor("#30363D")));

        LinearLayout topRow = new LinearLayout(service);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView dragHandle = new TextView(service);
        dragHandle.setText("⠿");
        dragHandle.setTextColor(Color.parseColor("#8B949E"));
        dragHandle.setTextSize(18);
        dragHandle.setPadding(dp(4), dp(4), dp(6), dp(4));

        LinearLayout minorBox = new LinearLayout(service);
        minorBox.setOrientation(LinearLayout.VERTICAL);
        minorBox.setGravity(Gravity.CENTER);

        btnMinorToggle = new Button(service);
        btnMinorToggle.setAllCaps(false);
        btnMinorToggle.setTextSize(12);
        btnMinorToggle.setTextColor(Color.WHITE);
        btnMinorToggle.setPadding(dp(10), dp(4), dp(10), dp(4));
        btnMinorToggle.setMinimumWidth(0);
        btnMinorToggle.setMinWidth(0);
        btnMinorToggle.setMinimumHeight(0);
        btnMinorToggle.setMinHeight(0);
        btnMinorToggle.setOnClickListener(v -> {
            if (!prefs.isMinorSet()) {
                Toast.makeText(service, "Önce Ayarlar'dan MINOR konumunu seçin",
                        Toast.LENGTH_SHORT).show();
                toggleExpand(true);
                return;
            }
            service.toggleMinor();
        });

        txtMinorSpeedBadge = new TextView(service);
        txtMinorSpeedBadge.setTextColor(Color.parseColor("#79C0FF"));
        txtMinorSpeedBadge.setTextSize(10);
        txtMinorSpeedBadge.setGravity(Gravity.CENTER);
        minorBox.addView(btnMinorToggle);
        minorBox.addView(txtMinorSpeedBadge);

        LinearLayout potBox = new LinearLayout(service);
        potBox.setOrientation(LinearLayout.VERTICAL);
        potBox.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams potMargin = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        potMargin.leftMargin = dp(6);
        potBox.setLayoutParams(potMargin);

        btnPotToggle = new Button(service);
        btnPotToggle.setAllCaps(false);
        btnPotToggle.setTextSize(12);
        btnPotToggle.setTextColor(Color.WHITE);
        btnPotToggle.setPadding(dp(10), dp(4), dp(10), dp(4));
        btnPotToggle.setMinimumWidth(0);
        btnPotToggle.setMinWidth(0);
        btnPotToggle.setMinimumHeight(0);
        btnPotToggle.setMinHeight(0);
        btnPotToggle.setOnClickListener(v -> {
            if (!prefs.isPotSet()) {
                Toast.makeText(service, "Önce Ayarlar'dan POT konumunu seçin",
                        Toast.LENGTH_SHORT).show();
                toggleExpand(true);
                return;
            }
            service.togglePot();
        });

        txtPotSpeedBadge = new TextView(service);
        txtPotSpeedBadge.setTextColor(Color.parseColor("#FFA657"));
        txtPotSpeedBadge.setTextSize(10);
        txtPotSpeedBadge.setGravity(Gravity.CENTER);
        potBox.addView(btnPotToggle);
        potBox.addView(txtPotSpeedBadge);

        Button btnSettings = new Button(service);
        btnSettings.setText("⚙");
        btnSettings.setTextSize(14);
        btnSettings.setTextColor(Color.WHITE);
        btnSettings.setBackground(roundBg(Color.parseColor("#21262D"), 8,
                Color.parseColor("#30363D")));
        btnSettings.setPadding(dp(8), dp(4), dp(8), dp(4));
        btnSettings.setMinimumWidth(0);
        btnSettings.setMinWidth(0);
        btnSettings.setMinimumHeight(0);
        btnSettings.setMinHeight(0);
        LinearLayout.LayoutParams setMargin = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        setMargin.leftMargin = dp(6);
        btnSettings.setLayoutParams(setMargin);
        btnSettings.setOnClickListener(v -> toggleExpand(!expanded));

        topRow.addView(dragHandle);
        topRow.addView(minorBox);
        topRow.addView(potBox);
        topRow.addView(btnSettings);
        rootLayout.addView(topRow);

        Button joyStop = new Button(service);
        joyStop.setText("Joystick durdur");
        joyStop.setOnClickListener(v -> service.setJoystick(0, 0));
        rootLayout.addView(joyStop);
        settingsContainer = buildSettingsView();
        settingsContainer.setVisibility(View.GONE);
        rootLayout.addView(settingsContainer);

        panelParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                getOverlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
        );
        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = prefs.getPanelX();
        panelParams.y = prefs.getPanelY();

        setupDrag(dragHandle);
        windowManager.addView(rootLayout, panelParams);
        clampPanelToScreen();
        showJoystick();
        updateStates();
    }

    private LinearLayout buildSettingsView() {
        LinearLayout box = new LinearLayout(service);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(4), dp(8), dp(4), dp(2));

        TextView h1 = new TextView(service);
        h1.setText("1. NOKTA – MINOR (Skill)");
        h1.setTextColor(Color.parseColor("#58A6FF"));
        h1.setTextSize(12);
        box.addView(h1);

        txtMinorCoords = new TextView(service);
        txtMinorCoords.setTextColor(Color.parseColor("#C9D1D9"));
        txtMinorCoords.setTextSize(11);
        box.addView(txtMinorCoords);

        Button btnPickMinor = new Button(service);
        btnPickMinor.setText("Minor Konumu Seç");
        btnPickMinor.setAllCaps(false);
        btnPickMinor.setTextSize(11);
        btnPickMinor.setTextColor(Color.WHITE);
        btnPickMinor.setBackground(roundBg(Color.parseColor("#1F6FEB"), 8, 0));
        btnPickMinor.setOnClickListener(v -> startTargetPicker(0));
        box.addView(btnPickMinor);

        txtMinorSliderLabel = new TextView(service);
        txtMinorSliderLabel.setTextColor(Color.WHITE);
        txtMinorSliderLabel.setTextSize(11);
        box.addView(txtMinorSliderLabel);

        SeekBar seekMinor = new SeekBar(service);
        seekMinor.setMax(12);
        int currentMinorCps = Math.min(15,
                Math.max(3, Math.round(1000f / prefs.getMinorIntervalMs())));
        seekMinor.setProgress(currentMinorCps - 3);
        seekMinor.setTag("minor");
        seekMinor.setOnSeekBarChangeListener(this);
        box.addView(seekMinor);

        TextView h2 = new TextView(service);
        h2.setText("\n2. NOKTA – POT");
        h2.setTextColor(Color.parseColor("#FFA657"));
        h2.setTextSize(12);
        box.addView(h2);

        txtPotCoords = new TextView(service);
        txtPotCoords.setTextColor(Color.parseColor("#C9D1D9"));
        txtPotCoords.setTextSize(11);
        box.addView(txtPotCoords);

        Button btnPickPot = new Button(service);
        btnPickPot.setText("Pot Konumu Seç");
        btnPickPot.setAllCaps(false);
        btnPickPot.setTextSize(11);
        btnPickPot.setTextColor(Color.WHITE);
        btnPickPot.setBackground(roundBg(Color.parseColor("#D29922"), 8, 0));
        btnPickPot.setOnClickListener(v -> startTargetPicker(1));
        box.addView(btnPickPot);

        txtPotSliderLabel = new TextView(service);
        txtPotSliderLabel.setTextColor(Color.WHITE);
        txtPotSliderLabel.setTextSize(11);
        box.addView(txtPotSliderLabel);

        SeekBar seekPot = new SeekBar(service);
        seekPot.setMax(19);
        int potProgress = Math.min(19,
                Math.max(0, (prefs.getPotIntervalMs() / 100) - 1));
        seekPot.setProgress(potProgress);
        seekPot.setTag("pot");
        seekPot.setOnSeekBarChangeListener(this);
        box.addView(seekPot);

        Button pickJoy = new Button(service);
        pickJoy.setText("Joystick merkezini seç");
        pickJoy.setOnClickListener(v -> startTargetPicker(2));
        box.addView(pickJoy);
        Button pickControl = new Button(service);
        pickControl.setText("Yuvarlak joystick yerini seç");
        pickControl.setOnClickListener(v -> startTargetPicker(3));
        box.addView(pickControl);
        TextView joyInfo = new TextView(service);
        joyInfo.setText("Tek yuvarlak kontrol: yönü sürükleyip bırakın; 3 saniye hareket. Merkeze dokunarak durdurun. Kontrolü oyun hedeflerinden ayrı yerleştirin.");
        joyInfo.setTextColor(Color.WHITE); box.addView(joyInfo);
        Button btnStopAll = new Button(service);
        btnStopAll.setText("Tümünü Durdur");
        btnStopAll.setAllCaps(false);
        btnStopAll.setTextSize(11);
        btnStopAll.setTextColor(Color.WHITE);
        btnStopAll.setBackground(roundBg(Color.parseColor("#DA3633"), 8, 0));
        LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        stopLp.topMargin = dp(8);
        btnStopAll.setLayoutParams(stopLp);
        btnStopAll.setOnClickListener(v -> service.stopAll());
        box.addView(btnStopAll);

        return box;
    }

    private void toggleExpand(boolean open) {
        expanded = open;
        if (settingsContainer != null) {
            settingsContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);
        }
        if (rootLayout != null) {
            rootLayout.post(() -> {
                clampPanelToScreen();
                prefs.savePanelPos(panelParams.x, panelParams.y);
            });
        }
    }

    private void clampPanelToScreen() {
        if (rootLayout == null || panelParams == null) return;

        int screenWidth = service.getResources().getDisplayMetrics().widthPixels;
        int screenHeight = service.getResources().getDisplayMetrics().heightPixels;
        int panelWidth = rootLayout.getWidth() > 0
                ? rootLayout.getWidth()
                : screenWidth;
        int panelHeight = rootLayout.getHeight() > 0
                ? rootLayout.getHeight()
                : dp(80);

        panelParams.x = Math.max(0, Math.min(panelParams.x,
                Math.max(0, screenWidth - panelWidth)));
        panelParams.y = Math.max(0, Math.min(panelParams.y,
                Math.max(0, screenHeight - panelHeight)));

        try {
            windowManager.updateViewLayout(rootLayout, panelParams);
        } catch (IllegalArgumentException ignored) {
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupDrag(View handle) {
        handle.setOnTouchListener(new AnonHandler1());
    }

    @SuppressLint("ClickableViewAccessibility")
    private void startTargetPicker(int target) {
        service.stopAll();
        hideJoystick();
        if (targetOverlay != null) {
            windowManager.removeView(targetOverlay);
            targetOverlay = null;
        }

        LinearLayout overlay = new LinearLayout(service);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setGravity(Gravity.CENTER);
        overlay.setBackgroundColor(Color.parseColor("#66000000"));

        TextView info = new TextView(service);
        info.setText(target == 3 ? "Yuvarlak kontrol için boş bir alan seçin" : target == 2 ? "Oyundaki joystick merkezine dokunun" : target == 0
                ? "Ekranda Mavi Skill (MINOR) üzerine 1 kez dokunun"
                : "Ekranda POT ikonunun üzerine 1 kez dokunun");
        info.setTextColor(Color.WHITE);
        info.setTextSize(16);
        info.setPadding(dp(16), dp(12), dp(16), dp(12));
        info.setBackground(roundBg(Color.parseColor("#CC0D1117"), 12, Color.WHITE));
        overlay.addView(info);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                getOverlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );

        overlay.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                float rawX = event.getRawX();
                float rawY = event.getRawY();

                if (target == 3) {
                    prefs.saveControl(rawX, rawY);
                } else if (target == 2) {
                    prefs.saveJoystick(rawX, rawY, dp(48));
                    Toast.makeText(service, "Joystick merkezi kaydedildi", Toast.LENGTH_SHORT).show();
                } else if (target == 0) {
                    prefs.saveMinorPos(rawX, rawY);
                    Toast.makeText(service, "MINOR konumu kaydedildi",
                            Toast.LENGTH_SHORT).show();
                } else {
                    prefs.savePotPos(rawX, rawY);
                    Toast.makeText(service, "POT konumu kaydedildi",
                            Toast.LENGTH_SHORT).show();
                }

                windowManager.removeView(overlay);
                targetOverlay = null;
                showJoystick();
                updateStates();
                return true;
            }
            return false;
        });

        targetOverlay = overlay;
        windowManager.addView(overlay, params);
    }

    private void hideJoystick() {
        service.setControlTouch(false);
        if (roundJoystick != null) {
            try { windowManager.removeView(roundJoystick); } catch (IllegalArgumentException ignored) {}
            roundJoystick = null;
        }
    }

    private void showJoystick() {
        hideJoystick();

        int size = dp(112);
        android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
        windowManager.getDefaultDisplay().getRealMetrics(dm);
        int x = Math.max(0, Math.min(prefs.isControlSet() ? (int)prefs.getControlX()-size/2 : dp(16), dm.widthPixels-size));
        int y = Math.max(0, Math.min(prefs.isControlSet() ? (int)prefs.getControlY()-size/2 : dm.heightPixels/2-size/2, dm.heightPixels-size));
        if (blocked(x,y,size)) {
            boolean found=false;
            for (int yy=0; yy<=dm.heightPixels-size && !found; yy+=Math.max(1,size/2)) {
                for(int xx=0;xx<=dm.widthPixels-size;xx+=Math.max(1,size/2)) {
                    if (!blocked(xx,yy,size)) { x=xx; y=yy; found=true; break; }
                }
            }
            if (!found) { Toast.makeText(service,"Joystick için boş alan bulunamadı",Toast.LENGTH_LONG).show(); return; }
            Toast.makeText(service,"Joystick hedeflerle çakıştığı için boş alana taşındı",Toast.LENGTH_LONG).show();
        }
        roundJoystick = new RoundJoystick(service);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(size,size,getOverlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT; lp.x=x; lp.y=y;
        windowManager.addView(roundJoystick,lp);
    }
    private boolean blocked(int x,int y,int size) {
        return (prefs.isJoystickSet() && overlaps(x,y,size,prefs.getJoystickX(),prefs.getJoystickY(),prefs.getJoystickRadius()))
                || (prefs.isMinorSet() && overlaps(x,y,size,prefs.getMinorX(),prefs.getMinorY(),0))
                || (prefs.isPotSet() && overlaps(x,y,size,prefs.getPotX(),prefs.getPotY(),0));
    }
    private boolean overlaps(int x,int y,int size,float tx,float ty,float r) {
        return tx+r>=x && tx-r<=x+size && ty+r>=y && ty-r<=y+size;
    }
    private class RoundJoystick extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(3);
        private float dx,dy;
        RoundJoystick(Context c) { super(c); setContentDescription("360 derece joystick"); }
        @Override protected void onDraw(android.graphics.Canvas c) {
            super.onDraw(c); float r=getWidth()/2f, center=r;
            paint.setColor(0x553B82F6); paint.setStyle(android.graphics.Paint.Style.FILL); c.drawCircle(center,center,r-2,paint);
            paint.setColor(0xCCFFFFFF); paint.setStyle(android.graphics.Paint.Style.STROKE); paint.setStrokeWidth(dp(2)); c.drawCircle(center,center,r-3,paint);
            paint.setStyle(android.graphics.Paint.Style.FILL); paint.setColor(0xCC60A5FA); c.drawCircle(center+dx*r*.65f,center+dy*r*.65f,r*.29f,paint);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            int action=e.getActionMasked();
            if(action==MotionEvent.ACTION_DOWN) service.setControlTouch(true);
            if(action==MotionEvent.ACTION_CANCEL) service.setControlTouch(false);
            if (action==MotionEvent.ACTION_DOWN || action==MotionEvent.ACTION_MOVE || action==MotionEvent.ACTION_UP) {
                float r=getWidth()/2f; if(r<=0) return true;
                dx=(e.getX()-r)/(r*.65f); dy=(e.getY()-r)/(r*.65f);
                float len=(float)Math.hypot(dx,dy); if(len>1){dx/=len;dy/=len;} else if(len<.15f){dx=0;dy=0;}
                if(action==MotionEvent.ACTION_UP){
                    if (prefs.isJoystickSet()) service.setJoystick(dx,dy); else Toast.makeText(service,"Önce oyun joystick merkezini seçin",Toast.LENGTH_SHORT).show();
                    dx=0;dy=0;service.setControlTouch(false);performClick();
                }
                invalidate(); return true;
            }
            if(action==MotionEvent.ACTION_CANCEL){ dx=0;dy=0;  invalidate(); return true; }
            return true;
        }
        @Override public boolean performClick(){super.performClick();return true;}
    }

    public void updateStates() {
        if (rootLayout == null) return;

        boolean mRun = service.isMinorRunning();
        btnMinorToggle.setText(mRun ? "MINOR: AÇIK" : "MINOR: KAPALI");
        btnMinorToggle.setBackground(roundBg(
                mRun ? Color.parseColor("#238636") : Color.parseColor("#21262D"),
                8,
                mRun ? Color.parseColor("#3FB950") : Color.parseColor("#30363D")
        ));

        int mMs = prefs.getMinorIntervalMs();
        float mCps = 1000f / mMs;
        txtMinorSpeedBadge.setText(String.format(Locale.US, "%.0f/sn (%dms)", mCps, mMs));

        boolean pRun = service.isPotRunning();
        btnPotToggle.setText(pRun ? "POT: AÇIK" : "POT: KAPALI");
        btnPotToggle.setBackground(roundBg(
                pRun ? Color.parseColor("#D29922") : Color.parseColor("#21262D"),
                8,
                pRun ? Color.parseColor("#E3B341") : Color.parseColor("#30363D")
        ));

        int pMs = prefs.getPotIntervalMs();
        float pCps = 1000f / pMs;
        txtPotSpeedBadge.setText(String.format(Locale.US, "%.1f/sn (%dms)", pCps, pMs));

        if (txtMinorCoords != null) {
            txtMinorCoords.setText(prefs.isMinorSet()
                    ? String.format(Locale.US, "Konum: X=%.0f, Y=%.0f",
                    prefs.getMinorX(), prefs.getMinorY())
                    : "Konum: Henüz seçilmedi");
        }
        if (txtPotCoords != null) {
            txtPotCoords.setText(prefs.isPotSet()
                    ? String.format(Locale.US, "Konum: X=%.0f, Y=%.0f",
                    prefs.getPotX(), prefs.getPotY())
                    : "Konum: Henüz seçilmedi");
        }
        if (txtMinorSliderLabel != null) {
            txtMinorSliderLabel.setText(String.format(Locale.US,
                    "Hız: %.0f tıklama/sn (%d ms)", mCps, mMs));
        }
        if (txtPotSliderLabel != null) {
            txtPotSliderLabel.setText(String.format(Locale.US,
                    "Aralık: %d ms (%.1f kez/sn)", pMs, pCps));
        }
    }

    public void destroy() {
        hideJoystick();
        if (targetOverlay != null) {
            windowManager.removeView(targetOverlay);
            targetOverlay = null;
        }
        if (rootLayout != null) {
            try {
                windowManager.removeView(rootLayout);
            } catch (IllegalArgumentException ignored) {
            }
            rootLayout = null;
        }
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        Object tag = seekBar.getTag();
        if ("minor".equals(tag)) {
            int cps = 3 + progress;
            int ms = Math.round(1000f / cps);
            prefs.setMinorIntervalMs(ms);
            updateStates();
        } else if ("pot".equals(tag)) {
            int ms = 100 + (progress * 100);
            prefs.setPotIntervalMs(ms);
            updateStates();
        }
    }

    @Override public void onStartTrackingTouch(SeekBar seekBar) {}
    @Override public void onStopTrackingTouch(SeekBar seekBar) {}

    private class AnonHandler1 implements View.OnTouchListener {
        private int initialX, initialY;
        private float initialTouchX, initialTouchY;

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    initialX = panelParams.x;
                    initialY = panelParams.y;
                    initialTouchX = event.getRawX();
                    initialTouchY = event.getRawY();
                    return true;

                case MotionEvent.ACTION_MOVE:
                    panelParams.x = initialX
                            + (int) (event.getRawX() - initialTouchX);
                    panelParams.y = initialY
                            + (int) (event.getRawY() - initialTouchY);
                    clampPanelToScreen();
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    clampPanelToScreen();
                    prefs.savePanelPos(panelParams.x, panelParams.y);
                    return true;
            }
            return false;
        }
    }
}
