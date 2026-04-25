package com.greenmachine.app.util;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

public final class Haptics {
    private Haptics() {}

    public enum Impact { LIGHT, MEDIUM, HEAVY }

    public static void impact(Context ctx, Impact style) {
        Vibrator v = vibrator(ctx);
        if (v == null || !v.hasVibrator()) return;
        int amp = style == Impact.HEAVY ? 180 : style == Impact.MEDIUM ? 110 : 60;
        long dur = style == Impact.HEAVY ? 25 : style == Impact.MEDIUM ? 15 : 10;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(dur, amp));
        } else {
            v.vibrate(dur);
        }
    }

    public static void success(Context ctx) {
        Vibrator v = vibrator(ctx);
        if (v == null || !v.hasVibrator()) return;
        long[] pattern = {0, 15, 40, 15};
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } else {
            v.vibrate(pattern, -1);
        }
    }

    private static Vibrator vibrator(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager m = (VibratorManager)
                    ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return m != null ? m.getDefaultVibrator() : null;
        }
        return (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
    }
}
