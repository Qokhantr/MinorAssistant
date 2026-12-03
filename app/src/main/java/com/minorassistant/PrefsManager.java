package com.minorassistant;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {
    private static final String PREF_NAME = "minor_assistant_prefs";
    private static final String KEY_MINOR_INTERVAL_MS = "minor_interval_ms";
    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        // Normalize saved values from older versions without changing valid speeds.
        int savedMinorMs = prefs.getInt(KEY_MINOR_INTERVAL_MS, 333);
        int normalizedMinorMs = clampMinorInterval(savedMinorMs);
        if (savedMinorMs != normalizedMinorMs) {
            prefs.edit().putInt(KEY_MINOR_INTERVAL_MS, normalizedMinorMs).apply();
        }
    }

    private static int clampMinorInterval(int ms) {
        return Math.max(67, Math.min(333, ms));
    }

    public float getMinorX() { return prefs.getFloat("minor_x", 500f); }
    public float getMinorY() { return prefs.getFloat("minor_y", 500f); }
    public boolean isMinorSet() { return prefs.getBoolean("minor_set", false); }
    public int getMinorIntervalMs() { return clampMinorInterval(prefs.getInt(KEY_MINOR_INTERVAL_MS, 333)); }

    public void saveMinorPos(float x, float y) {
        prefs.edit().putFloat("minor_x", x).putFloat("minor_y", y)
                .putBoolean("minor_set", true).apply();
    }

    public void setMinorIntervalMs(int ms) {
        prefs.edit().putInt(KEY_MINOR_INTERVAL_MS, clampMinorInterval(ms)).apply();
    }

    public float getPotX() { return prefs.getFloat("pot_x", 700f); }
    public float getPotY() { return prefs.getFloat("pot_y", 500f); }
    public boolean isPotSet() { return prefs.getBoolean("pot_set", false); }
    public int getPotIntervalMs() { return prefs.getInt("pot_interval_ms", 500); }

    public void savePotPos(float x, float y) {
        prefs.edit().putFloat("pot_x", x).putFloat("pot_y", y)
                .putBoolean("pot_set", true).apply();
    }

    public void setPotIntervalMs(int ms) {
        prefs.edit().putInt("pot_interval_ms", Math.max(100, ms)).apply();
    }

    public int getPanelX() { return prefs.getInt("panel_x", 60); }
    public int getPanelY() { return prefs.getInt("panel_y", 220); }

    public void savePanelPos(int x, int y) {
        prefs.edit().putInt("panel_x", x).putInt("panel_y", y).apply();
    }
}
