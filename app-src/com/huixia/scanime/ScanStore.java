package com.huixia.scanime;

import android.content.Context;
import android.content.SharedPreferences;

/** Durable hand-off between the scan screen and the IME service. */
final class ScanStore {
    private static final String PREFS = "scanime_pending";
    private static final String KEY_TEXT = "text";

    private ScanStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void store(Context context, String text) {
        if (text == null || text.length() == 0) {
            return;
        }
        prefs(context).edit().putString(KEY_TEXT, text).commit();
    }

    static String take(Context context) {
        SharedPreferences p = prefs(context);
        String text = p.getString(KEY_TEXT, null);
        if (text != null) {
            p.edit().remove(KEY_TEXT).commit();
        }
        return text;
    }

    static String peek(Context context) {
        return prefs(context).getString(KEY_TEXT, null);
    }

    static void clear(Context context) {
        prefs(context).edit().remove(KEY_TEXT).commit();
    }

    static boolean hasPending(Context context) {
        return prefs(context).contains(KEY_TEXT);
    }
}
