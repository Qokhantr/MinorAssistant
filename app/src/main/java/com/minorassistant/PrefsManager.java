package com.minorassistant;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static final String PREF_NAME = "minor_assistant_prefs";
    private static final String KEY_MINOR_INTERVAL_MS = "minor_interval_ms";
    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        // Move installs using the previous default (~12 taps/second) to the new 3/second default.
        if (!prefs.getBoolean("minor_speed_3_per_second_migrated", false)) {
            if (prefs.getInt(KEY_MINOR_INTERVAL_MS, 333) == 83) {
                prefs.edit().putInt(KEY_MINOR_INTERVAL_MS, 333).apply();
            }
            prefs.edit().putBoolean("minor_speed_3_per_second_migrated", true).apply();
        }
    }

    // Nokta 1: MINOR
    public float getMinorX() { return prefs.getFloat("minor_x", 500f); }
    public float getMinorY() { return prefs.getFloat("minor_y", 500f); }
    public boolean isMinorSet() { return prefs.getBoolean("minor_set", false); }
    public int getMinorIntervalMs() { return prefs.getInt(KEY_MINOR_INTERVAL_MS, 333); } // 3/sn default

    public void saveMinorPos(float x, float y) {
        prefs.edit()
                .putFloat("minor_x", x)
                .putFloat("minor_y", y)
                .putBoolean("minor_set", true)
                .apply();
    }

    public void setMinorIntervalMs(int ms) {
        // 3–15 taps/second: approximately 333–67 ms per tap.
        prefs.edit().putInt(KEY_MINOR_INTERVAL_MS, Math.max(67, Math.min(333, ms))).apply();
    }

    // Nokta 2: POT
    public float getPotX() { return prefs.getFloat("pot_x", 700f); }
    public float getPotY() { return prefs.getFloat("pot_y", 500f); }
    public boolean isPotSet() { return prefs.getBoolean("pot_set", false); }
    public int getPotIntervalMs() { return prefs.getInt("pot_interval_ms", 500); } // 2/sn

    public void savePotPos(float x, float y) {
        prefs.edit()
                .putFloat("pot_x", x)
                .putFloat("pot_y", y)
                .putBoolean("pot_set", true)
                .apply();
    }

    public void setPotIntervalMs(int ms) {
        prefs.edit().putInt("pot_interval_ms", Math.max(100, ms)).apply();
    }

    public boolean isJoystickSet() { return prefs.getBoolean("joy_set", false); }
    public float getJoystickX() { return prefs.getFloat("joy_x", 0); }
    public float getJoystickY() { return prefs.getFloat("joy_y", 0); }
    public float getJoystickRadius() { return prefs.getFloat("joy_radius", 100); }
    public void saveJoystick(float x, float y, float radius) {
        prefs.edit().putFloat("joy_x", x).putFloat("joy_y", y).putFloat("joy_radius", radius).putBoolean("joy_set", true).apply();
    }
    public boolean isControlSet() { return prefs.getBoolean("control_set", false); }
    public float getControlX() { return prefs.getFloat("control_x", 0); }
    public float getControlY() { return prefs.getFloat("control_y", 0); }
    public void saveControl(float x, float y) { prefs.edit().putFloat("control_x", x).putFloat("control_y", y).putBoolean("control_set", true).apply(); }
    // Panel konumu
    public int getPanelX() { return prefs.getInt("panel_x", 60); }
    public int getPanelY() { return prefs.getInt("panel_y", 220); }

    public void savePanelPos(int x, int y) {
        prefs.edit()
                .putInt("panel_x", x)
                .putInt("panel_y", y)
                .apply();
    }
}
