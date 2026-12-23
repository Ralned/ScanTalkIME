package com.huixia.scanime;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;

import me.jessyan.autosize.AutoSizeConfig;

/**
 * Real-screen based layout metrics for the existing iFlytek keyboard.
 *
 * The supplied iFlytek watch IME hard-codes its design width to 160dp and runs
 * full-screen. On a landscape pen/phone that makes every dp 3-5x too large and
 * leaves no sensible relation to the window height. We instead use a compact
 * landscape keyboard panel:
 *
 *   - window height: about 62% of a normal screen; on ultra-short landscape
 *     panels (measured target: 640x180) it grows to leave only ~36px for the
 *     focused app;
 *   - content width: always the full screen width. The measured target is
 *     640x180 (aspect 3.56:1), where a 1.88x width cap produced a tiny key
 *     area in the middle of the screen;
 *   - logical design height: 200dp, making every key/font scale with the real
 *     window height rather than the screen width.
 */
final class ImeLayoutMetrics {
    static final float DESIGN_HEIGHT_DP = 200.0f;
    private static final float LANDSCAPE_HEIGHT_FRACTION = 0.62f;
    private static final float PORTRAIT_HEIGHT_FRACTION = 0.60f;

    private ImeLayoutMetrics() {
    }

    private static DisplayMetrics systemMetrics() {
        return Resources.getSystem().getDisplayMetrics();
    }

    static boolean isLandscape() {
        DisplayMetrics m = systemMetrics();
        return m.widthPixels > m.heightPixels;
    }

    /** @return {window width px, window height px} of the IME window. */
    static int[] windowPixels() {
        DisplayMetrics m = systemMetrics();
        int w = Math.max(1, m.widthPixels);
        int h = Math.max(1, m.heightPixels);
        boolean landscape = w > h;
        float fraction = landscape ? LANDSCAPE_HEIGHT_FRACTION : PORTRAIT_HEIGHT_FRACTION;
        int winH = Math.max(1, Math.min(h, Math.round(h * fraction)));
        // On very short landscape panels (the target VORMOR-X12 is 640x180)
        // leave at least 36px for the input-field app and give the rest to
        // the keyboard, capped at a 150px keyboard height.
        winH = Math.min(h, Math.max(winH, Math.min(150, h - 36)));
        int contentW = w;
        return new int[]{Math.max(1, contentW), Math.max(1, winH)};
    }

    static int[] logicalWindowPixels() {
        int[] px = windowPixels();
        float density = targetDensity(px[1]);
        return new int[]{
                Math.max(1, Math.round(px[0] / density)),
                Math.max(1, Math.round(px[1] / density))
        };
    }

    static float targetDensity(int windowHeightPx) {
        return windowHeightPx / DESIGN_HEIGHT_DP;
    }

    static DisplayMetrics scaledMetrics(int contentWidthPx, int windowHeightPx) {
        DisplayMetrics sys = systemMetrics();
        DisplayMetrics dm = new DisplayMetrics();
        dm.setTo(sys);
        float density = targetDensity(windowHeightPx);
        float fontScale = sys.density > 0f ? sys.scaledDensity / sys.density : 1.0f;
        if (fontScale <= 0f || Float.isNaN(fontScale)) {
            fontScale = 1.0f;
        }
        dm.density = density;
        dm.scaledDensity = density * fontScale;
        dm.densityDpi = Math.max(1, Math.round(density * 160f));
        dm.xdpi = dm.densityDpi;
        dm.ydpi = dm.densityDpi;
        dm.widthPixels = contentWidthPx;
        dm.heightPixels = windowHeightPx;
        return dm;
    }

    static Resources adjustedResources(Resources base) {
        int[] px = windowPixels();
        DisplayMetrics dm = scaledMetrics(px[0], px[1]);
        Configuration cfg = new Configuration(base.getConfiguration());
        cfg.orientation = isLandscape()
                ? Configuration.ORIENTATION_LANDSCAPE
                : Configuration.ORIENTATION_PORTRAIT;
        cfg.densityDpi = dm.densityDpi;
        cfg.screenWidthDp = Math.max(1, Math.round(px[0] / dm.density));
        cfg.screenHeightDp = Math.max(1, Math.round(px[1] / dm.density));
        Resources result = new Resources(base.getAssets(), dm, cfg);
        // The constructor is the authority, but make sure legacy ROMs that
        // ignore the supplied DisplayMetrics are overridden too.
        try {
            result.updateConfiguration(cfg, dm);
        } catch (Throwable ignored) {
        }
        return result;
    }

    /**
     * The original app globally scales every Activity to a 160dp-wide watch
     * canvas. Point AutoSize at the real screen dp size instead, so original
     * iFlytek settings screens open as normal sized screens. Our own Activities
     * additionally opt out via CancelAdapt.
     */
    static void adaptGlobalDesignSize() {
        try {
            DisplayMetrics sys = systemMetrics();
            if (sys.density <= 0f || sys.widthPixels <= 0 || sys.heightPixels <= 0) {
                return;
            }
            float widthDp = sys.widthPixels / sys.density;
            float heightDp = sys.heightPixels / sys.density;
            if (widthDp >= 200f && heightDp >= 200f) {
                AutoSizeConfig.getInstance().getUnitsManager()
                        .setDesignSize(widthDp, heightDp);
            }
        } catch (Throwable ignored) {
        }
    }
}
