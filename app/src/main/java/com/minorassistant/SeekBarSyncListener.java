package com.minorassistant;

import android.widget.SeekBar;

public class SeekBarSyncListener implements SeekBar.OnSeekBarChangeListener {
    private final PrefsManager prefs;
    private final Runnable onUpdated;
    private final boolean isMinor;

    public SeekBarSyncListener(PrefsManager prefs, Runnable onUpdated, boolean isMinor) {
        this.prefs = prefs;
        this.onUpdated = onUpdated;
        this.isMinor = isMinor;
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (isMinor) {
            int cps = 10 + progress;
            prefs.setMinorIntervalMs(Math.round(1000f / cps));
        } else {
            prefs.setPotIntervalMs(100 + (progress * 100));
        }
        if (onUpdated != null) {
            onUpdated.run();
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {}

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {}
}
