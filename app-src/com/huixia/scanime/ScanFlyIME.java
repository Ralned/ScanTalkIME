package com.huixia.scanime;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.iflytek.inputmethod.wear.FlyIME;

/**
 * Subclass of the original iFlytek watch IME.
 *
 * The supplied recognition/keyboard classes stay in place. This subclass adds:
 *   - a landscape-aware wrapper around the original input view;
 *   - a "扫描输入" row in the original keyboard options page;
 *   - small 扫描 / 语音 shortcuts in the keyboard header;
 *   - a one-shot hand-off for scanned text.
 */
public class ScanFlyIME extends FlyIME {
    private static final String TAG = "ScanFlyIME";
    private static volatile ScanFlyIME sInstance;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private String pendingText;
    private View inputRoot;
    private View inputWrapper;
    private View innerInputView;
    private boolean commitScheduled;
    private int commitRetries;

    private Resources mFitResources;
    private int mFitWidth;
    private int mFitHeight;
    private float mFitDensity;
    private float mFitFontScale;
    private int mFitOrientation;
    private int mScanButtonId;
    private int mVoiceButtonId;
    private int mScanMenuId;
    private ViewTreeObserver mObserver;

    private final View.OnClickListener scanClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            openScanScreen();
        }
    };

    private final View.OnClickListener voiceClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            openVoicePanel();
        }
    };

    private final Runnable commitRunnable = new Runnable() {
        @Override
        public void run() {
            commitScheduled = false;
            commitPendingFromIme();
        }
    };

    private final ViewTreeObserver.OnGlobalLayoutListener layoutListener =
            new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    bindEntryPoints(inputRoot);
                }
            };

    // ---------------------------------------------------------------------
    // Density/window adaptation
    // ---------------------------------------------------------------------

    /**
     * Never call FlyIME.getResources(): it force-converts the shared resources
     * to a 160dp-wide watch canvas. Return a height-scaled, landscape-aware
     * Resources copy instead. Clicking "toast" in the original engine may reset
     * the previously returned object to 160dp; the density check below rebuilds
     * it on the next call.
     */
    @Override
    public Resources getResources() {
        try {
            Context base = getBaseContext();
            if (base != null) {
                DisplayMetrics sys = Resources.getSystem().getDisplayMetrics();
                if (sys.widthPixels > 0 && sys.heightPixels > 0 && sys.density > 0f) {
                    int[] px = ImeLayoutMetrics.windowPixels();
                    float density = ImeLayoutMetrics.targetDensity(px[1]);
                    float fontScale = sys.scaledDensity / sys.density;
                    int orientation = sys.widthPixels > sys.heightPixels
                            ? Configuration.ORIENTATION_LANDSCAPE
                            : Configuration.ORIENTATION_PORTRAIT;
                    Resources cached = mFitResources;
                    boolean cacheOk = cached != null
                            && mFitWidth == px[0] && mFitHeight == px[1]
                            && mFitOrientation == orientation
                            && Math.abs(mFitDensity - density) < 0.001f
                            && Math.abs(mFitFontScale - fontScale) < 0.001f
                            && Math.abs(cached.getDisplayMetrics().density - density) < 0.001f
                            && cached.getDisplayMetrics().widthPixels == px[0]
                            && cached.getDisplayMetrics().heightPixels == px[1]
                            && cached.getConfiguration().orientation == orientation;
                    if (cacheOk) {
                        return cached;
                    }
                    Resources adjusted = ImeLayoutMetrics.adjustedResources(base.getResources());
                    mFitResources = adjusted;
                    mFitWidth = px[0];
                    mFitHeight = px[1];
                    mFitDensity = density;
                    mFitFontScale = fontScale;
                    mFitOrientation = orientation;
                    return adjusted;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "cannot create landscape resources", t);
        }
        return super.getResources();
    }

    private void applyImeWindowSize() {
        try {
            android.app.Dialog dialog = getWindow();
            Window window = dialog == null ? null : dialog.getWindow();
            if (window == null) {
                return;
            }
            int[] px = ImeLayoutMetrics.windowPixels();
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = px[1];
            lp.gravity = Gravity.BOTTOM | Gravity.FILL_HORIZONTAL;
            window.setAttributes(lp);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, px[1]);
        } catch (Throwable t) {
            Log.w(TAG, "cannot set IME window size", t);
        }
    }

    @Override
    public void onConfigureWindow(Window window, boolean isFullscreen, boolean isCandidatesOnly) {
        applyImeWindowSize();
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        ImeLayoutMetrics.adaptGlobalDesignSize();
        super.onConfigurationChanged(newConfig);
        updateWrapperWidth();
        applyImeWindowSize();
    }

    // ---------------------------------------------------------------------
    // Lifecycle
    // ---------------------------------------------------------------------

    @Override
    public void onCreate() {
        ImeLayoutMetrics.adaptGlobalDesignSize();
        super.onCreate();
        sInstance = this;
    }

    @Override
    public void onDestroy() {
        if (mObserver != null) {
            try {
                mObserver.removeOnGlobalLayoutListener(layoutListener);
            } catch (Throwable ignored) {
            }
            mObserver = null;
        }
        mainHandler.removeCallbacksAndMessages(null);
        if (sInstance == this) {
            sInstance = null;
        }
        super.onDestroy();
    }

    /** Called by ScanActivity when the user presses "插入". */
    static void deliverText(Context context, String text) {
        if (text == null || text.trim().length() == 0) {
            return;
        }
        Log.i(TAG, "deliverText len=" + text.length());
        // Persist first. The IME service may be rebound between the scan
        // screen closing and the editor asking for the keyboard again.
        ScanStore.store(context, text);
        ScanFlyIME ime = sInstance;
        if (ime != null) {
            ime.acceptScannedText(text);
        }
    }

    private void acceptScannedText(String text) {
        pendingText = text;
        commitRetries = 0;
        scheduleCommit(120L);
    }

    private void scheduleCommit(long delayMs) {
        if (pendingText == null && !ScanStore.hasPending(this)) {
            return;
        }
        if (commitScheduled) {
            return;
        }
        commitScheduled = true;
        mainHandler.postDelayed(commitRunnable, delayMs);
    }

    private void commitPendingFromIme() {
        if (pendingText == null) {
            pendingText = ScanStore.peek(this);
        }
        if (pendingText == null) {
            return;
        }
        if (!isInputViewShown()) {
            Log.i(TAG, "scan text is pending until the IME window is shown again");
            if (commitRetries++ < 20) {
                scheduleCommit(250L);
            }
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) {
            Log.i(TAG, "scan text is pending: no InputConnection yet");
            if (commitRetries++ < 5) {
                scheduleCommit(200L);
            }
            return;
        }
        String text = pendingText;
        pendingText = null;
        Log.i(TAG, "commitPending call len=" + text.length());
        boolean committed = ic.commitText(text, 1);
        Log.i(TAG, "commitPending result=" + committed);
        if (committed) {
            ScanStore.clear(this);
            commitRetries = 0;
        } else {
            pendingText = text;
            Log.w(TAG, "InputConnection.commitText returned false; keeping pending text");
        }
    }

    // ---------------------------------------------------------------------
    // Input view wrapper and entry points
    // ---------------------------------------------------------------------

    @Override
    public View onCreateInputView() {
        View inner = super.onCreateInputView();
        if (inner == null) {
            return null;
        }
        innerInputView = inner;
        int[] px = ImeLayoutMetrics.windowPixels();
        FrameLayout wrapper = new FrameLayout(this);
        wrapper.setBackgroundColor(Color.BLACK);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(px[0],
                FrameLayout.LayoutParams.MATCH_PARENT, Gravity.CENTER_HORIZONTAL);
        wrapper.addView(inner, lp);
        inputWrapper = wrapper;
        inputRoot = wrapper;
        if (inner instanceof ViewGroup) {
            ((ViewGroup) inner).setOnHierarchyChangeListener(
                    new ViewGroup.OnHierarchyChangeListener() {
                        @Override
                        public void onChildViewAdded(View parent, View child) {
                            bindEntryPoints(inputRoot);
                        }

                        @Override
                        public void onChildViewRemoved(View parent, View child) {
                        }
                    });
        }
        bindEntryPoints(wrapper);
        ViewTreeObserver observer = wrapper.getViewTreeObserver();
        if (observer.isAlive()) {
            mObserver = observer;
            observer.addOnGlobalLayoutListener(layoutListener);
        }
        return wrapper;
    }

    private void updateWrapperWidth() {
        if (innerInputView == null || inputWrapper == null) {
            return;
        }
        ViewGroup.LayoutParams params = innerInputView.getLayoutParams();
        if (params instanceof FrameLayout.LayoutParams) {
            int width = ImeLayoutMetrics.windowPixels()[0];
            FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) params;
            if (flp.width != width) {
                flp.width = width;
                flp.gravity = Gravity.CENTER_HORIZONTAL;
                innerInputView.setLayoutParams(flp);
            }
        }
        inputWrapper.requestLayout();
    }

    private void bindEntryPoints(View root) {
        if (root == null) {
            return;
        }
        if (mScanMenuId == 0) {
            mScanButtonId = getResources().getIdentifier("btn_scan", "id", getPackageName());
            mVoiceButtonId = getResources().getIdentifier("btn_voice", "id", getPackageName());
            mScanMenuId = getResources().getIdentifier("rl_scan", "id", getPackageName());
        }
        bindEntryPointsRecursive(root);
    }

    private void bindEntryPointsRecursive(View view) {
        if (view == null) {
            return;
        }
        int id = view.getId();
        if (id != 0 && id == mScanButtonId) {
            view.setOnClickListener(scanClickListener);
        } else if (id != 0 && id == mVoiceButtonId) {
            view.setOnClickListener(voiceClickListener);
        } else if (id != 0 && id == mScanMenuId) {
            view.setOnClickListener(scanClickListener);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0, n = group.getChildCount(); i < n; i++) {
                bindEntryPointsRecursive(group.getChildAt(i));
            }
        }
    }

    private View findAppView(View root, String name) {
        if (root == null) {
            return null;
        }
        int id = getResources().getIdentifier(name, "id", getPackageName());
        if (id == 0) {
            Log.w(TAG, "resource id not found: " + name);
            return null;
        }
        return root.findViewById(id);
    }

    private void openScanScreen() {
        try {
            Intent intent = new Intent(this, ScanActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "cannot open ScanActivity", t);
            Toast.makeText(this, "无法打开扫描页面：" + t, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Use the same two clicks a person would use in the original UI:
     * keyboard menu -> the "语音输入" row. No iFlytek code is rewritten.
     */
    private void openVoicePanel() {
        final View root = inputRoot;
        if (root == null) {
            return;
        }
        View switcher = findAppView(root, "btn_keyboard_switcher");
        if (switcher == null) {
            Toast.makeText(this, "当前键盘未提供切换入口", Toast.LENGTH_SHORT).show();
            return;
        }
        switcher.performClick();
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                View speech = findAppView(root, "rl_speech");
                if (speech != null) {
                    speech.performClick();
                } else {
                    Toast.makeText(ScanFlyIME.this, "请在键盘菜单里选择「语音输入」", Toast.LENGTH_SHORT).show();
                }
            }
        }, 140L);
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        bindEntryPoints(inputRoot);
        commitRetries = 0;
        scheduleCommit(100L);
    }

    @Override
    public void onWindowShown() {
        super.onWindowShown();
        scheduleCommit(100L);
    }
}
