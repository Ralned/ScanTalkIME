package com.huixia.scanime;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Camera;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;
import android.os.SystemClock;
import android.content.res.Resources;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.jxw.scanpen.OcrCallback;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import me.jessyan.autosize.AutoSize;
import me.jessyan.autosize.internal.CancelAdapt;

/**
 * Scan-text screen adapted from com.huixia.penai.ScanActivity.
 *
 * It speaks the same two scanner IPC protocols as the supplied pen app:
 *   1. com.spen / com.spen.service.spenOcr (AIDL + broadcast results)
 *   2. com.dosmono.sdk1/com.dosmono.sdk.ScanOcrService (AIDL + preview frames)
 *
 * The UI is deliberately self-contained and has no EditText, so opening this
 * Activity never steals text input focus from the target editor.
 */
public class ScanActivity extends Activity implements CancelAdapt {
    private static final String TAG = "ScanActivity";
    private static final int B_NONE = 0;
    private static final int B_SPEN = 1;
    private static final int B_JXW = 2;
    private static final String SPEN_PACKAGE = "com.spen";
    private static final String SPEN_ACTION = "com.spen.service.spenOcr";
    private static final String SPEN_BROADCAST = "com.dw.spen_ocr_result";
    private static final String DOSMONO_PACKAGE = "com.dosmono.sdk1";
    private static final String DOSMONO_SERVICE = "com.dosmono.sdk.ScanOcrService";
    private static final int REQ_CAMERA = 4001;
    private static final String SETTINGS_PREFS = "scanime_settings";
    private static final String KEY_CAMERA_ID = "camera_id";
    private static final String KEY_CAMERA_SCHEMA = "camera_pref_schema";
    private static final int CAMERA_SCHEMA_VERSION = 2;
    private static final String SOUTI_PACKAGE = "com.jxw.souti";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final StringBuilder mDone = new StringBuilder();
    private final AtomicBoolean mPushQueued = new AtomicBoolean(false);

    private TextView mStatusView;
    private EditText mResultView;
    private ScrollView mScrollView;
    private Button mToggleBtn;
    private Button mDoneBtn;
    private Button mClearBtn;
    private Button mBackspaceBtn;
    private LinearLayout mRootView;
    private View mTitleRow;
    private View mButtonRow;
    private boolean mEditable;
    private boolean mUpdatingText;
    private boolean mImeEditMode;
    private static final String RESULT_HINT = "识别文字会出现在这里。\n"
            + "按笔侧键或点「开始」扫描；停止后可改字。\n"
            + "确认后点「插入」。";

    private volatile boolean mStopped = true;
    private volatile boolean mScanning;
    private volatile boolean mJxwReady;
    private boolean mReceiverRegistered;
    private boolean mSpenBound;
    private boolean mJxwBound;
    private boolean mPermissionAsked;
    private volatile int mBackend = B_NONE;
    private volatile int mSession;
    private int mCameraId = -1;
    private String mPending;
    private String mLastSegment;
    private long mGraceUntil;
    private String mLastStatusText = "";
    private volatile String mLastOcrRaw = "";
    private volatile String mCameraState = "未打开";
    private int mLastOcrLength;
    private int mSpenEngineStatus = -1;
    private static final long AUTO_STOP_AFTER_TEXT_MS = 2200L;
    private static final long AUTO_STOP_NO_TEXT_MS = 5000L;
    private long mLastMeaningfulAt;
    private boolean mSawMeaningfulThisScan;
    private String mLastSeenOcrText;

    private volatile Camera mCamera;
    private HandlerThread mCamThread;
    private Handler mCamHandler;
    private int mFrameW = 128;
    private int mFrameH = 128;
    private volatile boolean mTorch;
    private volatile ExecutorService mPushExec;

    private volatile com.spen.IOcrAidlInterface mSpenOcr;
    private volatile com.jxw.scanpen.IOcrAidlInterface mJxwOcr;
    private Runnable mCommitRun;

    private final ViewTreeObserver.OnGlobalLayoutListener mLayoutListener =
            new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    updateImeEditMode();
                }
            };

    /**
     * The JXW engine keeps running when the pen is lifted. The original app
     * only stopped on release of the physical scan key; our touch button is a
     * toggle, so add an idle finish: once the OCR text stops changing (or no
     * text appears at all), stop the engine and turn the torch off.
     */
    private final Runnable mAutoStopWatch = new Runnable() {
        @Override
        public void run() {
            if (mStopped || !mScanning || mBackend != B_JXW) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            long idle = now - mLastMeaningfulAt;
            long limit = mSawMeaningfulThisScan ? AUTO_STOP_AFTER_TEXT_MS
                    : AUTO_STOP_NO_TEXT_MS;
            if (idle >= limit) {
                log("auto stop: no new OCR text for " + idle + "ms");
                doStopScan(true);
                return;
            }
            ui.postDelayed(this, 300L);
        }
    };

    private final Runnable mTryJxw = new Runnable() {
        @Override
        public void run() {
            if (mStopped || mBackend != B_NONE || mSpenOcr != null) {
                return;
            }
            if (mSpenBound) {
                try {
                    unbindService(mSpenConn);
                } catch (Throwable ignored) {
                }
                mSpenBound = false;
            }
            bindJxw();
        }
    };

    private final Runnable mJxwTimeout = new Runnable() {
        @Override
        public void run() {
            if (mStopped || mBackend != B_NONE || mJxwOcr != null) {
                return;
            }
            status("扫描服务连接超时。请确认设备支持词典笔扫描。");
        }
    };

    private final ServiceConnection mSpenConn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (mStopped || mBackend == B_JXW) {
                return;
            }
            ui.removeCallbacks(mTryJxw);
            mBackend = B_SPEN;
            mSpenOcr = com.spen.IOcrAidlInterface.Stub.asInterface(binder);
            try {
                mSpenOcr.setWorkStateOcr(true);
                int engineStatus = mSpenOcr.getOcrEngineStatus();
                mSpenOcr.setSaveOcrImageDebugMode(false);
                if (engineStatus <= 0) {
                    mSpenOcr.loadOcrEngine();
                    engineStatus = mSpenOcr.getOcrEngineStatus();
                }
                mSpenEngineStatus = engineStatus;
                mSpenOcr.openCamera();
                mCameraState = "SPEN 服务内部相机（引擎状态 " + engineStatus + "）";
                log("spen ready, engine=" + engineStatus);
                status("就绪：按笔侧扫描键，或点「开始」沿文字滑动。");
            } catch (Throwable t) {
                mCameraState = "SPEN 初始化失败";
                log("spen init failed: " + t);
                status("扫描服务初始化失败：" + t);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mSpenOcr = null;
            mSpenEngineStatus = -1;
            if (!mStopped && mBackend == B_SPEN) {
                mScanning = false;
                mBackend = B_NONE;
                if (mPending != null) {
                    commit(mPending);
                    mPending = null;
                }
                mEditable = true;
                mGraceUntil = 0L;
                status("扫描服务已断开。");
                refreshResult();
            }
        }
    };

    private final OcrCallback.Stub mJxwCb = new OcrCallback.Stub() {
        @Override
        public void onJpgResult(String s) {
        }

        @Override
        public void onResult(final String text, boolean finished) {
            final int session = mSession;
            if (mStopped || text == null || text.length() == 0) {
                return;
            }
            mLastOcrRaw = describeOcr(text);
            log("onResult len=" + text.length() + " raw=" + mLastOcrRaw
                    + " finished=" + finished);
            if (isBlankOcr(text)) {
                return;
            }
            ui.post(new Runnable() {
                @Override
                public void run() {
                    if (mStopped || session != mSession) {
                        return;
                    }
                    mLastOcrLength = text.length();
                    if (mEditable) {
                        return;
                    }
                    long now = SystemClock.elapsedRealtime();
                    if (!mScanning && (mGraceUntil == 0 || now > mGraceUntil)) {
                        return;
                    }
                    if (mScanning && !text.equals(mLastSeenOcrText)) {
                        mLastSeenOcrText = text;
                        mLastMeaningfulAt = now;
                        mSawMeaningfulThisScan = true;
                    }
                    if (text.equals(mLastSegment)) {
                        return;
                    }
                    mPending = text;
                    if (!mScanning) {
                        commitPendingSoon(Math.min(1500L,
                                Math.max(300L, mGraceUntil - now)));
                    }
                    refreshResult();
                }
            });
        }

        @Override
        public void onSpeakTTSEnd() {
        }

        @Override
        public void onSpeakTTSError() {
        }

        @Override
        public void onSpeakTTSStart() {
        }

        @Override
        public void onTranslateResult(String s) {
        }
    };

    private final ServiceConnection mJxwConn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            if (mStopped || mBackend == B_SPEN) {
                return;
            }
            ui.removeCallbacks(mJxwTimeout);
            mBackend = B_JXW;
            mJxwOcr = com.jxw.scanpen.IOcrAidlInterface.Stub.asInterface(binder);
            final int generation = mSession;
            try {
                mJxwOcr.registerOcrCallback(mJxwCb);
                ensureCamThread();
                ensurePushExecutor();
                mCamHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        initDosmonoPipeline(generation);
                    }
                });
            } catch (Throwable t) {
                log("jxw register failed: " + t);
                status("扫描服务初始化失败：" + t);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mJxwOcr = null;
            mJxwReady = false;
            torch(false);
            if (!mStopped && mBackend == B_JXW) {
                mScanning = false;
                mBackend = B_NONE;
                if (mPending != null) {
                    commit(mPending);
                    mPending = null;
                }
                mEditable = true;
                mGraceUntil = 0L;
                status("扫描服务已断开。");
                refreshResult();
            }
        }
    };

    private final BroadcastReceiver mSpenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (mStopped || mBackend != B_SPEN
                    || !SPEN_BROADCAST.equals(intent.getAction())) {
                return;
            }
            if (mEditable) {
                return;
            }
            String state = intent.getStringExtra("state");
            if ("doing".equals(state)) {
                mPending = intent.getStringExtra("ocringText");
                mLastOcrLength = mPending == null ? 0 : mPending.length();
                refreshResult();
            } else if ("done".equals(state)) {
                commit(intent.getStringExtra("finalText"));
                mPending = null;
                mLastOcrLength = mDone.length();
                refreshResult();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ImeLayoutMetrics.adaptGlobalDesignSize();
        super.onCreate(savedInstanceState);
        try {
            AutoSize.cancelAdapt(this);
        } catch (Throwable ignored) {
        }
        try {
            android.content.SharedPreferences sp =
                    getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE);
            int count = cameraCount();
            int saved = sp.getInt(KEY_CAMERA_ID, -1);
            boolean migrated = sp.getInt(KEY_CAMERA_SCHEMA, 0) >= CAMERA_SCHEMA_VERSION;
            if (migrated && saved >= 0 && saved < count) {
                mCameraId = saved;
            } else {
                mCameraId = preferredDefaultCameraId();
                // v1.3 moves lens choice into the Setup app. Reset the old
                // per-scan-screen choice once so "lens 01" is the default;
                // afterwards the Setup selection is always respected.
                sp.edit().putInt(KEY_CAMERA_ID, mCameraId)
                        .putInt(KEY_CAMERA_SCHEMA, CAMERA_SCHEMA_VERSION).commit();
            }
        } catch (Throwable ignored) {
            mCameraId = -1;
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(buildContentView());
        if (mRootView != null) {
            ViewTreeObserver observer = mRootView.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.addOnGlobalLayoutListener(mLayoutListener);
            }
        }
        mSession = 1;
        mStopped = false;
        refreshResult();
        status("正在查找词典笔扫描服务…");
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            AutoSize.cancelAdapt(this);
        } catch (Throwable ignored) {
        }
        mStopped = false;
        ensurePushExecutor();
        if (BuildVersion.hasMarshmallow()
                && checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            if (!mPermissionAsked) {
                mPermissionAsked = true;
                requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
                return;
            }
        }
        startServices();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA) {
            boolean granted = grantResults != null && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (!granted) {
                Toast.makeText(this, "未授予相机权限，直连相机路径会失败；可稍后在扫描页「诊断」里授权",
                        Toast.LENGTH_LONG).show();
            }
            mStopped = false;
            ensurePushExecutor();
            if (granted && mBackend == B_JXW && mJxwOcr != null) {
                mCameraState = "已授予相机权限，重试应用直连相机";
                status(mCameraState);
                restartCameraPipeline();
            } else {
                startServices();
            }
        }
    }

    @Override
    protected void onPause() {
        if (mScanning) {
            doStopScan();
        } else {
            torch(false);
        }
        super.onPause();
    }

    @Override
    protected void onStop() {
        if (!isFinishing() && !mStopped) {
            if (mPending != null && mPending.length() > 0) {
                commit(mPending);
                mPending = null;
            }
            mEditable = true;
            mGraceUntil = 0L;
            cleanupSession();
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (mRootView != null) {
            ViewTreeObserver observer = mRootView.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(mLayoutListener);
            }
        }
        cleanupSession();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (mImeEditMode) {
            hideKeyboard();
            return;
        }
        cleanupSession();
        super.onBackPressed();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 141) {
            doStopScan();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_CAMERA || keyCode == KeyEvent.KEYCODE_CALL
                || keyCode == KeyEvent.KEYCODE_F1 || keyCode == 286) {
            if (event.getRepeatCount() == 0 && !mScanning) {
                doStartScan();
            }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (keyCode == 141) {
            doStopScan();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_CAMERA || keyCode == KeyEvent.KEYCODE_CALL
                || keyCode == KeyEvent.KEYCODE_F1 || keyCode == 286) {
            doStopScan();
            return true;
        }
        return super.onKeyUp(keyCode, event);
    }

    // ---------------------------------------------------------------------
    // Service wiring
    // ---------------------------------------------------------------------

    private void startServices() {
        if (mStopped || mBackend != B_NONE || mSpenBound || mJxwBound
                || mSpenOcr != null || mJxwOcr != null) {
            return;
        }
        if (!mReceiverRegistered) {
            try {
                registerReceiver(mSpenReceiver, new IntentFilter(SPEN_BROADCAST));
                mReceiverRegistered = true;
            } catch (Throwable t) {
                log("cannot register scan receiver: " + t);
            }
        }
        ensurePushExecutor();
        status("正在查找词典笔扫描服务…");
        Intent intent = new Intent(SPEN_ACTION);
        intent.setPackage(SPEN_PACKAGE);
        try {
            mSpenBound = bindService(intent, mSpenConn, Context.BIND_AUTO_CREATE);
        } catch (Throwable t) {
            mSpenBound = false;
            log("spen bind failed: " + t);
        }
        if (mSpenBound) {
            ui.postDelayed(mTryJxw, 2500L);
        } else {
            bindJxw();
        }
    }

    private void bindJxw() {
        if (mStopped || mJxwBound) {
            return;
        }
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(DOSMONO_PACKAGE, DOSMONO_SERVICE));
        try {
            mJxwBound = bindService(intent, mJxwConn, Context.BIND_AUTO_CREATE);
        } catch (Throwable t) {
            mJxwBound = false;
            log("jxw bind failed: " + t);
        }
        if (mJxwBound) {
            ui.postDelayed(mJxwTimeout, 10000L);
        } else {
            status("未找到词典笔扫描服务。请确认设备已安装扫描服务（com.spen 或 com.dosmono.sdk1）。");
        }
    }

    private void ensureCamThread() {
        if (mCamThread == null) {
            mCamThread = new HandlerThread("scanime-camera");
            mCamThread.start();
            mCamHandler = new Handler(mCamThread.getLooper());
        }
    }

    private void ensurePushExecutor() {
        if (mPushExec == null || mPushExec.isShutdown()) {
            mPushExec = Executors.newSingleThreadExecutor();
        }
    }

    private void initDosmonoPipeline(final int generation) {
        if (mStopped || generation != mSession) {
            return;
        }
        Camera camera = openCameraWithRetry(generation);
        if (camera == null) {
            try {
                if (mJxwOcr != null) {
                    mJxwOcr.stopCamera();
                }
            } catch (Throwable ignored) {
            }
            sleepQuietly(700L);
            if (mStopped || generation != mSession) {
                return;
            }
            camera = openCameraWithRetry(generation);
        }
        if (camera != null) {
            if (mStopped || generation != mSession) {
                releaseCamera(camera);
                return;
            }
            try {
                Camera.Parameters parameters = camera.getParameters();
                pickPreviewSize(parameters);
                parameters.setPreviewFormat(17); // ImageFormat.YV12, as in the pen app
                camera.setParameters(parameters);
                mCamera = camera;
                final int width = mFrameW;
                final int height = mFrameH;
                Camera.PreviewCallback callback = new Camera.PreviewCallback() {
                    @Override
                    public void onPreviewFrame(byte[] data, Camera cam) {
                        try {
                            cam.addCallbackBuffer(data);
                        } catch (Throwable ignored) {
                        }
                        if (mStopped || !mScanning || !mJxwReady
                                || generation != mSession || mJxwOcr == null
                                || data == null) {
                            return;
                        }
                        if (!mPushQueued.compareAndSet(false, true)) {
                            return;
                        }
                        final byte[] frame = Arrays.copyOf(data, data.length);
                        final ExecutorService executor = mPushExec;
                        if (executor == null) {
                            mPushQueued.set(false);
                            return;
                        }
                        try {
                            executor.execute(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        if (!mStopped && mScanning && generation == mSession
                                                && mJxwOcr != null) {
                                            mJxwOcr.pushOcr(frame, 0);
                                        }
                                    } catch (Throwable t) {
                                        log("pushOcr failed: " + t);
                                    } finally {
                                        mPushQueued.set(false);
                                    }
                                }
                            });
                        } catch (Throwable t) {
                            mPushQueued.set(false);
                        }
                    }
                };
                try {
                    camera.setPreviewCallbackWithBuffer(callback);
                    int frameBytes = (width * height * 3) / 2;
                    for (int i = 0; i < 4; i++) {
                        camera.addCallbackBuffer(new byte[frameBytes]);
                    }
                } catch (Throwable t) {
                    camera.setPreviewCallback(callback);
                }
                camera.startPreview();
                log("client camera " + width + "x" + height);
                mCameraState = "应用直连相机（编号 " + effectiveCameraId()
                        + "/" + cameraCount() + "，" + width + "x" + height + "）";
                status("相机就绪（" + mCameraState + "）。按扫描键或点「开始」。");
            } catch (Throwable t) {
                log("camera setup failed: " + t);
                mCameraState = "应用直连相机设置失败";
                releaseCamera(camera);
                if (mCamera == camera) {
                    mCamera = null;
                }
                camera = null;
            }
        }
        if (mStopped || generation != mSession) {
            return;
        }
        if (camera == null) {
            try {
                if (mJxwOcr != null) {
                    mJxwOcr.startCamera();
                }
                mCameraState = "扫描服务相机（应用直连相机未打开）";
                status("已改用扫描服务的相机。按扫描键或点「开始」。");
            } catch (Throwable t) {
                log("service startCamera failed: " + t);
                mCameraState = "相机启动失败";
                status("相机启动失败：" + t);
            }
        }
        try {
            if (mJxwOcr != null) {
                mJxwOcr.initOcrConfig(0, 0, 0, 0, mFrameW, mFrameH, 0, 0, false, true);
                mJxwOcr.initOcrSdk(0, 0, 0, 0, mFrameW, mFrameH, 0, 0);
                mJxwOcr.initAEEEngine();
            }
        } catch (Throwable t) {
            log("OCR engine init failed: " + t);
            status("引擎初始化返回异常，仍可尝试扫描。");
        }
        mJxwReady = true;
        status("就绪（" + mCameraState + "）：按笔侧扫描键或点「开始」。");
    }

    private int cameraCount() {
        try {
            return Camera.getNumberOfCameras();
        } catch (Throwable t) {
            return 0;
        }
    }

    /**
     * VORMOR-X12 exposes two cameras; the 128x128 scan CCD is the front-facing
     * camera (id 1), while Camera.open() picks the back camera (id 0, only
     * 176x144). The supplied pen app stored this choice in its own private
     * prefs. On a dual-camera pen prefer the front camera until the user
     * explicitly picks another one with the「镜头」button.
     */
    private int preferredDefaultCameraId() {
        int count = cameraCount();
        if (count <= 0) {
            return -1;
        }
        for (int i = 0; i < count; i++) {
            try {
                Camera.CameraInfo info = new Camera.CameraInfo();
                Camera.getCameraInfo(i, info);
                if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                    return i;
                }
            } catch (Throwable ignored) {
            }
        }
        return 0;
    }

    private int effectiveCameraId() {
        int count = cameraCount();
        if (mCameraId >= 0 && mCameraId < count) {
            return mCameraId;
        }
        return -1;
    }

    private Camera openCameraWithRetry(int generation) {
        int wanted = effectiveCameraId();
        boolean triedKill = false;
        for (int attempt = 0; attempt < 12; attempt++) {
            if (mStopped || generation != mSession) {
                return null;
            }
            try {
                Camera camera = wanted >= 0 ? Camera.open(wanted) : Camera.open();
                log("Camera.open(" + wanted + ") ok on attempt " + (attempt + 1));
                return camera;
            } catch (Throwable t) {
                log("Camera.open(" + wanted + ") failed: " + t);
                if (attempt >= 1 && !triedKill) {
                    triedKill = true;
                    if (killSoutiIfRunning()) {
                        status("相机被占用，已尝试结束后台的 com.jxw.souti，重试中…");
                        sleepQuietly(700L);
                    }
                }
                sleepQuietly(600L);
            }
        }
        return null;
    }

    /**
     * Same fallback as the pen app: some pens run com.jxw.souti in the
     * background and that app keeps the camera open. A normal user-installed
     * app may lack permission to kill it; failure is non-fatal and reported in
     * diagnostics.
     */
    private boolean killSoutiIfRunning() {
        boolean found = false;
        try {
            Process process = Runtime.getRuntime().exec(new String[]{
                    "sh", "-c", "pidof " + SOUTI_PACKAGE
                    + " || toybox pidof " + SOUTI_PACKAGE});
            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            process.waitFor();
            if (line != null && line.trim().length() > 0) {
                found = true;
                String pid = line.trim().split("\\s+")[0];
                if (!pid.matches("[0-9]+")) {
                    log("souti pid was not numeric: " + pid);
                } else {
                    try {
                        ActivityManager am = (ActivityManager)
                                getSystemService(Context.ACTIVITY_SERVICE);
                        if (am != null) {
                            am.killBackgroundProcesses(SOUTI_PACKAGE);
                        }
                    } catch (Throwable t) {
                        log("killBackgroundProcesses failed: " + t);
                    }
                    try {
                        Process kill = Runtime.getRuntime().exec(new String[]{
                                "sh", "-c", "kill -9 " + pid
                                + " 2>/dev/null; am force-stop " + SOUTI_PACKAGE
                        });
                        kill.waitFor();
                    } catch (Throwable t) {
                        log("force-stop souti failed: " + t);
                    }
                }
            }
        } catch (Throwable t) {
            log("pidof souti failed: " + t);
        }
        log("souti fallback tried, found=" + found);
        return found;
    }

    private void pickPreviewSize(Camera.Parameters parameters) {
        try {
            List<Camera.Size> sizes = parameters.getSupportedPreviewSizes();
            if (sizes != null && !sizes.isEmpty()) {
                Camera.Size chosen = null;
                for (Camera.Size size : sizes) {
                    if (size.width == 128 && size.height == 128) {
                        chosen = size;
                        break;
                    }
                }
                if (chosen == null) {
                    for (Camera.Size size : sizes) {
                        if ((size.width == 176 && size.height == 144)
                                || (size.width == 96 && size.height == 128)) {
                            chosen = size;
                            break;
                        }
                    }
                }
                if (chosen == null) {
                    int bestArea = Integer.MAX_VALUE;
                    for (Camera.Size size : sizes) {
                        int area = size.width * size.height;
                        if (area >= 12288 && area < bestArea) {
                            chosen = size;
                            bestArea = area;
                        }
                    }
                }
                if (chosen != null) {
                    parameters.setPreviewSize(chosen.width, chosen.height);
                    mFrameW = chosen.width;
                    mFrameH = chosen.height;
                }
            }
            Camera.Size current = parameters.getPreviewSize();
            if (current != null) {
                mFrameW = current.width;
                mFrameH = current.height;
            }
        } catch (Throwable t) {
            log("preview size selection failed: " + t);
        }
    }

    // ---------------------------------------------------------------------
    // Scan control
    // ---------------------------------------------------------------------

    private void doStartScan() {
        if (mStopped || mScanning) {
            return;
        }
        boolean useSpen = mBackend == B_SPEN && mSpenOcr != null;
        boolean useJxw = mBackend == B_JXW && mJxwOcr != null;
        if (!useSpen && !useJxw) {
            Toast.makeText(this, "扫描服务尚未连接", Toast.LENGTH_SHORT).show();
            return;
        }
        if (useJxw && !mJxwReady) {
            Toast.makeText(this, "引擎还在准备，请稍候", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            if (mEditable) {
                syncResultTextToDone();
            }
            if (mPending != null) {
                commit(mPending);
            }
            mPending = null;
            removeCommitRun();
            mEditable = false;
            mGraceUntil = 0L;
            mLastSegment = null;
            hideKeyboard();
            setEditableState(false);
            if (useSpen) {
                mScanning = true;
                mSpenOcr.startSpenOcr();
                status("扫描中…沿文字滑动笔头，再按一次扫描键或点「停止」。");
                refreshResult();
                return;
            }
            if (useJxw) {
                mLastMeaningfulAt = SystemClock.elapsedRealtime();
                mSawMeaningfulThisScan = false;
                mLastSeenOcrText = null;
                ui.removeCallbacks(mAutoStopWatch);
                mScanning = true;
                mJxwOcr.SPOCREngineStart();
                torch(true);
                ui.postDelayed(mAutoStopWatch, 300L);
                log("SPOCREngineStart called");
                status("扫描中…沿文字滑动笔头，再按一次扫描键或点「停止」。");
                refreshResult();
                return;
            }
        } catch (Throwable t) {
            mScanning = false;
            torch(false);
            mEditable = mPending == null;
            log("start scan failed: " + t);
            status("启动扫描失败：" + t);
            refreshResult();
        }
    }

    private void doStopScan() {
        doStopScan(false);
    }

    private void doStopScan(boolean automatic) {
        if (mStopped) {
            return;
        }
        ui.removeCallbacks(mAutoStopWatch);
        if (!mScanning) {
            torch(false);
            return;
        }
        mScanning = false;
        // Always switch the LED off, even if the OCR engine's stop call later
        // throws or the remote scanner service has already disappeared.
        torch(false);
        ui.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!mScanning) {
                    torch(false);
                }
            }
        }, 500L);
        try {
            boolean useSpen = mBackend == B_SPEN && mSpenOcr != null;
            boolean useJxw = mBackend == B_JXW && mJxwOcr != null;
            if (useSpen) {
                try {
                    mSpenOcr.stopSpenOcr();
                } catch (Throwable t) {
                    log("stopSpenOcr failed: " + t);
                }
            } else if (useJxw) {
                mGraceUntil = SystemClock.elapsedRealtime() + 5000L;
                try {
                    mJxwOcr.SPOCREngineStop();
                    log("SPOCREngineStop called");
                } catch (Throwable t) {
                    log("SPOCREngineStop failed: " + t);
                } finally {
                    torch(false);
                }
            }
            commitPendingSoon(2500L);
            status(automatic ? "已自动结束扫描并关闭手电筒，正在整理文字…"
                    : "已停止，正在整理文字…");
            refreshResult();
        } catch (Throwable t) {
            log("stop scan failed: " + t);
            torch(false);
            commitPendingSoon(2500L);
            status("停止扫描返回异常，已关闭手电筒：" + t);
            refreshResult();
        }
    }

    private void restartCameraPipeline() {
        if (mBackend != B_JXW || mJxwOcr == null) {
            return;
        }
        if (mScanning) {
            Toast.makeText(this, "请先停止扫描", Toast.LENGTH_SHORT).show();
            return;
        }
        mJxwReady = false;
        removeCommitRun();
        try {
            mJxwOcr.stopCamera();
        } catch (Throwable t) {
            log("stopCamera before camera restart failed: " + t);
        }
        ensureCamThread();
        final int generation = mSession;
        if (mCamHandler == null) {
            return;
        }
        mCamHandler.post(new Runnable() {
            @Override
            public void run() {
                Camera old = mCamera;
                mCamera = null;
                releaseCamera(old);
                mTorch = false;
                sleepQuietly(300L);
                if (!mStopped && generation == mSession) {
                    initDosmonoPipeline(generation);
                }
            }
        });
        refreshResult();
    }

    private void cycleCamera() {
        if (mBackend != B_JXW || mJxwOcr == null) {
            Toast.makeText(this, "只有 JXW 直连相机模式可以切换镜头；SPEN 使用服务内部相机",
                    Toast.LENGTH_LONG).show();
            return;
        }
        int count = cameraCount();
        if (count <= 1) {
            Toast.makeText(this, "本机只有 " + count + " 个相机，无需切换", Toast.LENGTH_SHORT).show();
            return;
        }
        int current = effectiveCameraId();
        if (current < 0) {
            current = 0;
        }
        mCameraId = (current + 1) % count;
        try {
            getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE).edit()
                    .putInt(KEY_CAMERA_ID, mCameraId)
                    .putInt(KEY_CAMERA_SCHEMA, CAMERA_SCHEMA_VERSION).commit();
        } catch (Throwable ignored) {
        }
        mCameraState = "正在切换镜头 " + mCameraId + "/" + count;
        status(mCameraState);
        restartCameraPipeline();
    }

    private boolean hasCameraPermission() {
        return BuildVersion.hasMarshmallow() == false
                || checkSelfPermission(Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private String backendLabel() {
        if (mBackend == B_SPEN) {
            return "SPEN (com.spen)";
        }
        if (mBackend == B_JXW) {
            return "JXW / Dosmono (com.dosmono.sdk1)";
        }
        return "尚未连接";
    }

    private String buildDiagnostics() {
        DisplayMetrics sys = Resources.getSystem().getDisplayMetrics();
        StringBuilder s = new StringBuilder();
        s.append("扫描后端: ").append(backendLabel()).append('\n');
        s.append("扫描服务: SPEN bound=").append(mSpenBound)
                .append(", JXW bound=").append(mJxwBound).append('\n');
        s.append("扫描状态: ").append(mScanning ? "扫描中" : "未扫描")
                .append(", JXW 就绪=").append(mJxwReady).append('\n');
        s.append("相机权限: ").append(hasCameraPermission() ? "已授予" : "未授予").append('\n');
        s.append("相机状态: ").append(mCameraState).append('\n');
        s.append("选择镜头: ").append(mCameraId < 0 ? "自动" : String.valueOf(mCameraId))
                .append(" / 本机共 ").append(cameraCount()).append(" 个\n");
        if (mBackend == B_SPEN) {
            s.append("SPEN 引擎状态: ").append(mSpenEngineStatus).append('\n');
        }
        s.append("识别文字: ").append(mDone.length()).append(" 字，最近回调: ")
                .append(mLastOcrLength).append(" 字\n");
        s.append("最近回调内容: [").append(mLastOcrRaw).append("]\n");
        s.append("最近提示: ").append(mLastStatusText).append('\n');
        s.append("屏幕: ").append(sys.widthPixels).append('x').append(sys.heightPixels)
                .append(" px, density ").append(String.format(java.util.Locale.US, "%.2f", sys.density))
                .append('\n');
        s.append("设备: ").append(android.os.Build.MANUFACTURER).append(' ')
                .append(android.os.Build.MODEL).append(" / Android ")
                .append(android.os.Build.VERSION.RELEASE).append('\n');
        s.append("\n若后端为“尚未连接”：确认扫描服务在设备上存在；若 JXW 已就绪但没有文字：点“镜头”切换相机，并先关闭原扫描笔/搜题应用。\n");
        s.append("若仍失败，请把本页整段文字和一张扫描页截图发给开发者。");
        return s.toString();
    }

    private void showDiagnostics() {
        final String report = buildDiagnostics();
        final boolean cameraGranted = hasCameraPermission();
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle("扫描诊断");
        b.setMessage(report);
        b.setPositiveButton(cameraGranted ? "重新连接" : "授权相机",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (cameraGranted) {
                            retryScanServices();
                        } else {
                            mPermissionAsked = true;
                            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
                        }
                    }
                });
        b.setNeutralButton("复制诊断", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                try {
                    ClipboardManager cm = (ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("ScanTalk diagnostics", report));
                    Toast.makeText(ScanActivity.this, "诊断信息已复制", Toast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Toast.makeText(ScanActivity.this, "复制失败：" + t, Toast.LENGTH_SHORT).show();
                }
            }
        });
        b.setNegativeButton("关闭", null);
        b.show();
    }

    private void retryScanServices() {
        cleanupSession();
        mStopped = false;
        ensurePushExecutor();
        startServices();
    }

    private void removeCommitRun() {
        if (mCommitRun != null) {
            ui.removeCallbacks(mCommitRun);
        }
    }

    private void commitPendingSoon(long delayMs) {
        if (mCommitRun == null) {
            mCommitRun = new Runnable() {
                @Override
                public void run() {
                    if (mPending != null && mPending.length() > 0) {
                        commit(mPending);
                    }
                    mPending = null;
                    if (!mScanning) {
                        mEditable = true;
                        mGraceUntil = 0L;
                    }
                    refreshResult();
                    status("已停止。可点文字修改或「退格」；确认后点「插入」。");
                }
            };
        }
        ui.removeCallbacks(mCommitRun);
        ui.postDelayed(mCommitRun, delayMs);
    }

    private void commit(String raw) {
        if (raw == null) {
            return;
        }
        String text = raw.trim();
        if (isBlankOcr(text) || text.equals(mLastSegment)) {
            return;
        }
        boolean replaced = false;
        if (mLastSegment != null && text.startsWith(mLastSegment)
                && mDone.length() >= mLastSegment.length()) {
            int start = mDone.length() - mLastSegment.length();
            if (start >= 0 && mDone.substring(start).equals(mLastSegment)) {
                mDone.setLength(start);
                if (mDone.length() > 0 && mDone.charAt(mDone.length() - 1) == '\n') {
                    mDone.setLength(mDone.length() - 1);
                }
                replaced = true;
            }
        }
        if (!replaced && mDone.length() > 0) {
            mDone.append('\n');
        }
        mLastSegment = text;
        mDone.append(text);
        log((replaced ? "commit(replace) " : "commit ") + text.length());
    }

    private void finishWithText() {
        if (mEditable) {
            syncResultTextToDone();
        } else if (mPending != null && mPending.length() > 0) {
            commit(mPending);
            mPending = null;
        }
        String text = mDone.toString().trim();
        if (text.length() == 0) {
            Toast.makeText(this, "还没有识别到文字", Toast.LENGTH_SHORT).show();
            return;
        }
        cleanupSession();
        ScanFlyIME.deliverText(getApplicationContext(), text);
        Toast.makeText(getApplicationContext(),
                "已发送到输入法，返回输入框后会自动插入", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void torch(final boolean on) {
        try {
            ensureCamThread();
            if (mCamHandler == null) {
                return;
            }
            mCamHandler.post(new Runnable() {
                @Override
                public void run() {
                    Camera camera = mCamera;
                    if (camera == null) {
                        if (!on) {
                            mTorch = false;
                        }
                        return;
                    }
                    try {
                        if (on && mTorch) {
                            return;
                        }
                        Camera.Parameters parameters = camera.getParameters();
                        List<String> modes = parameters.getSupportedFlashModes();
                        String mode = on ? "torch" : "off";
                        if (modes == null || modes.contains(mode)) {
                            parameters.setFlashMode(mode);
                            camera.setParameters(parameters);
                            mTorch = on;
                            log("torch " + mode + " -> now="
                                    + camera.getParameters().getFlashMode()
                                    + " modes=" + modes);
                        } else {
                            log("torch mode " + mode + " unsupported; modes=" + modes);
                            if (!on) {
                                mTorch = false;
                            }
                        }
                    } catch (Throwable t) {
                        log("torch " + (on ? "on" : "off") + " failed: " + t);
                        if (!on) {
                            try {
                                Camera.Parameters retry = camera.getParameters();
                                retry.setFlashMode(Camera.Parameters.FLASH_MODE_OFF);
                                camera.setParameters(retry);
                                mTorch = false;
                                log("torch off retry ok");
                            } catch (Throwable t2) {
                                log("torch off retry failed: " + t2);
                            }
                        }
                    }
                }
            });
        } catch (Throwable t) {
            log("torch post failed: " + t);
        }
    }

    // ---------------------------------------------------------------------
    // Teardown
    // ---------------------------------------------------------------------

    private void cleanupSession() {
        if (mStopped && mBackend == B_NONE && !mSpenBound && !mJxwBound
                && mJxwOcr == null && mSpenOcr == null) {
            return;
        }
        saveLastScanDiagnostic();
        mStopped = true;
        mSession++;
        mScanning = false;
        ui.removeCallbacksAndMessages(null);
        boolean wasConnected = mBackend != B_NONE;
        try {
            if (mSpenOcr != null) {
                mSpenOcr.stopSpenOcr();
            }
        } catch (Throwable ignored) {
        }
        try {
            if (mJxwOcr != null) {
                if (wasConnected) {
                    mJxwOcr.SPOCREngineStop();
                }
                mJxwOcr.unregisterOcrCallback(mJxwCb);
            }
        } catch (Throwable ignored) {
        }
        final Handler oldCamHandler = mCamHandler;
        final HandlerThread oldCamThread = mCamThread;
        final Camera cameraToRelease = mCamera;
        mCamera = null;
        mCamHandler = null;
        mCamThread = null;
        if (oldCamHandler != null) {
            oldCamHandler.post(new Runnable() {
                @Override
                public void run() {
                    releaseCamera(cameraToRelease);
                }
            });
        }
        if (oldCamThread != null) {
            oldCamThread.quitSafely();
            try {
                if (Looper.myLooper() != oldCamThread.getLooper()) {
                    oldCamThread.join(1500L);
                }
            } catch (Throwable ignored) {
            }
        }
        if (oldCamHandler == null) {
            releaseCamera(cameraToRelease);
        }
        if (mReceiverRegistered) {
            try {
                unregisterReceiver(mSpenReceiver);
            } catch (Throwable ignored) {
            }
            mReceiverRegistered = false;
        }
        if (mSpenBound) {
            try {
                unbindService(mSpenConn);
            } catch (Throwable ignored) {
            }
            mSpenBound = false;
        }
        if (mJxwBound) {
            try {
                unbindService(mJxwConn);
            } catch (Throwable ignored) {
            }
            mJxwBound = false;
        }
        mSpenOcr = null;
        mJxwOcr = null;
        mBackend = B_NONE;
        mJxwReady = false;
        mTorch = false;
        mCameraState = "未打开";
        mLastOcrLength = 0;
        mSpenEngineStatus = -1;
        if (mPushExec != null) {
            mPushExec.shutdownNow();
            mPushExec = null;
        }
        mPushQueued.set(false);
    }

    private void saveLastScanDiagnostic() {
        try {
            String camera = mCameraId >= 0
                    ? String.format(java.util.Locale.US, "镜头 %02d（ID %d）", mCameraId, mCameraId)
                    : "自动";
            String s = "时间：" + new java.text.SimpleDateFormat("MM-dd HH:mm",
                    java.util.Locale.CHINA).format(new java.util.Date()) + "\n"
                    + "后端：" + backendLabel() + "\n"
                    + "镜头：" + camera + "\n"
                    + "相机：" + mCameraState + "\n"
                    + "最后回调：" + (mLastOcrRaw == null || mLastOcrRaw.length() == 0
                            ? "（无）" : mLastOcrRaw) + "\n"
                    + "最后状态：" + (mLastStatusText == null || mLastStatusText.length() == 0
                            ? "（无）" : mLastStatusText) + "\n"
                    + "当前文字：" + mDone.length() + " 字";
            getSharedPreferences("scanime_diag", MODE_PRIVATE).edit()
                    .putString("last_scan", s).commit();
        } catch (Throwable ignored) {
        }
    }

    private void releaseCamera(Camera camera) {
        if (camera == null) {
            return;
        }
        try {
            Camera.Parameters parameters = camera.getParameters();
            List<String> modes = parameters.getSupportedFlashModes();
            if (modes == null || modes.contains(Camera.Parameters.FLASH_MODE_OFF)) {
                parameters.setFlashMode(Camera.Parameters.FLASH_MODE_OFF);
                camera.setParameters(parameters);
            }
        } catch (Throwable ignored) {
        }
        try {
            camera.stopPreview();
        } catch (Throwable ignored) {
        }
        try {
            camera.setPreviewCallback(null);
        } catch (Throwable ignored) {
        }
        try {
            camera.release();
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------------
    // UI
    // ---------------------------------------------------------------------

    private View buildContentView() {
        LinearLayout root = new LinearLayout(this);
        mRootView = root;
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF000000);
        root.setPadding(dp(10), dp(4), dp(10), dp(6));

        LinearLayout titleRow = new LinearLayout(this);
        mTitleRow = titleRow;
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView title = new TextView(this);
        title.setText("扫描取字");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.addView(title, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button close = makeButton("关闭", 0xFF1C1C1E, Color.WHITE);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cleanupSession();
                finish();
            }
        });
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(50), dp(30));
        titleRow.addView(close, closeLp);
        root.addView(titleRow);

        mStatusView = new TextView(this);
        mStatusView.setTextColor(0xFF9E9EA6);
        mStatusView.setTextSize(14);
        mStatusView.setPadding(0, dp(2), 0, dp(2));
        root.addView(mStatusView);

        mScrollView = new ScrollView(this);
        mScrollView.setBackgroundColor(0xFF0C0C0E);
        mScrollView.setPadding(dp(8), dp(5), dp(8), dp(5));
        mResultView = new EditText(this);
        mResultView.setTextColor(Color.WHITE);
        mResultView.setTextSize(24);
        mResultView.setLineSpacing(dp(3), 1f);
        mResultView.setHint(RESULT_HINT);
        mResultView.setHintTextColor(0xFF8E8E93);
        mResultView.setBackground(null);
        mResultView.setGravity(Gravity.TOP | Gravity.START);
        mResultView.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        mResultView.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_ACTION_NONE);
        mResultView.setSingleLine(false);
        mResultView.setVerticalScrollBarEnabled(false);
        mResultView.setPadding(dp(8), dp(5), dp(8), dp(5));
        mResultView.setFocusable(false);
        mResultView.setFocusableInTouchMode(false);
        mResultView.setCursorVisible(false);
        mResultView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (mUpdatingText || !mEditable || mScanning || mPending != null) {
                    return;
                }
                mDone.setLength(0);
                mDone.append(s.toString());
                mLastSegment = null;
                removeCommitRun();
            }
        });
        mScrollView.addView(mResultView, new android.widget.FrameLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(mScrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER_VERTICAL);
        buttons.setPadding(0, dp(5), 0, 0);

        mToggleBtn = makeButton("开始", 0xFF2F7DF6, Color.WHITE);
        mToggleBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mScanning) {
                    doStopScan();
                } else {
                    doStartScan();
                }
            }
        });
        buttons.addView(mToggleBtn, new LinearLayout.LayoutParams(0, dp(36), 1.18f));

        mBackspaceBtn = makeButton("退格", 0xFF1C1C1E, Color.WHITE);
        mBackspaceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                backspaceLastChar();
            }
        });
        buttons.addView(mBackspaceBtn, weightedButtonLp(0.78f));

        mClearBtn = makeButton("清空", 0xFF1C1C1E, Color.WHITE);
        mClearBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mDone.setLength(0);
                mLastSegment = null;
                mPending = null;
                removeCommitRun();
                if (!mScanning) {
                    mEditable = true;
                    mGraceUntil = 0L;
                }
                refreshResult();
            }
        });
        buttons.addView(mClearBtn, weightedButtonLp(0.72f));

        mDoneBtn = makeButton("插入", 0xFF2F7DF6, Color.WHITE);
        mDoneBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishWithText();
            }
        });
        buttons.addView(mDoneBtn, weightedButtonLp(0.86f));
        mButtonRow = buttons;
        root.addView(buttons, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return root;
    }

    private LinearLayout.LayoutParams weightedButtonLp(float weight) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), weight);
        lp.setMargins(dp(5), 0, 0, 0);
        return lp;
    }

    private Button makeButton(String label, int color, int textColor) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(textColor);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinHeight(0);
        button.setBackground(rounded(color, dp(14), 0));
        return button;
    }

    private GradientDrawable rounded(int color, int radius, int strokeWidth) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0) {
            drawable.setStroke(strokeWidth, 0x55FFFFFF);
        }
        return drawable;
    }

    private void refreshResult() {
        if (mResultView == null) {
            return;
        }
        SpannableStringBuilder builder = new SpannableStringBuilder(mDone);
        if (mPending != null && mPending.length() > 0) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            int start = builder.length();
            builder.append(mPending);
            builder.setSpan(new ForegroundColorSpan(0xFF8FB8FF), start, builder.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new RelativeSizeSpan(1.08f), start, builder.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        mUpdatingText = true;
        try {
            mResultView.setText(builder);
            if (builder.length() > 0) {
                mResultView.setSelection(builder.length());
            }
        } finally {
            mUpdatingText = false;
        }
        setEditableState(mEditable && !mScanning && mPending == null);
        if (mToggleBtn != null) {
            mToggleBtn.setText(mScanning ? "停止" : "开始");
            mToggleBtn.setBackground(rounded(mScanning ? 0xFF3A3A3C : 0xFF2F7DF6,
                    dp(14), 0));
        }
        if (mScrollView != null && !mImeEditMode) {
            mScrollView.post(new Runnable() {
                @Override
                public void run() {
                    mScrollView.fullScroll(View.FOCUS_DOWN);
                }
            });
        }
    }

    private void setEditableState(boolean editable) {
        if (mResultView == null) {
            return;
        }
        boolean hasFocus = mResultView.hasFocus();
        mResultView.setFocusable(editable);
        mResultView.setFocusableInTouchMode(editable);
        mResultView.setCursorVisible(editable);
        mResultView.setLongClickable(editable);
        if (!editable && hasFocus) {
            mResultView.clearFocus();
            hideKeyboard();
        }
    }

    private void hideKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null && mResultView != null) {
                imm.hideSoftInputFromWindow(mResultView.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * While the soft keyboard is up the Activity is resized to the top ~36px on
     * this 640x180 device. Hide the scan title/buttons so the editable result
     * gets that whole strip; restore them when the keyboard is dismissed.
     */
    private void updateImeEditMode() {
        if (mRootView == null) {
            return;
        }
        int height = mRootView.getHeight();
        int screenHeight = Resources.getSystem().getDisplayMetrics().heightPixels;
        boolean edit = mEditable && mResultView != null && mResultView.hasFocus()
                && height > 0 && height < screenHeight * 0.70f;
        if (edit == mImeEditMode) {
            return;
        }
        mImeEditMode = edit;
        if (mTitleRow != null) {
            mTitleRow.setVisibility(edit ? View.GONE : View.VISIBLE);
        }
        if (mStatusView != null) {
            mStatusView.setVisibility(edit ? View.GONE : View.VISIBLE);
        }
        if (mButtonRow != null) {
            mButtonRow.setVisibility(edit ? View.GONE : View.VISIBLE);
        }
        mRootView.setPadding(dp(edit ? 4 : 10), dp(edit ? 2 : 6),
                dp(edit ? 4 : 10), dp(edit ? 2 : 8));
        if (mScrollView != null) {
            mScrollView.setPadding(dp(edit ? 4 : 8), dp(edit ? 0 : 5),
                    dp(edit ? 4 : 8), dp(edit ? 0 : 5));
        }
        if (mResultView != null) {
            mResultView.setPadding(dp(edit ? 4 : 8), dp(edit ? 2 : 5),
                    dp(edit ? 4 : 8), dp(edit ? 2 : 5));
        }
    }

    private void syncResultTextToDone() {
        if (!mEditable || mResultView == null) {
            return;
        }
        mUpdatingText = true;
        try {
            mDone.setLength(0);
            mDone.append(mResultView.getText().toString());
        } finally {
            mUpdatingText = false;
        }
    }

    private void backspaceLastChar() {
        if (mScanning) {
            Toast.makeText(this, "请先停止扫描", Toast.LENGTH_SHORT).show();
            return;
        }
        if (mPending != null || !mEditable) {
            Toast.makeText(this, "正在整理文字，请稍候再试", Toast.LENGTH_SHORT).show();
            return;
        }
        if (mDone.length() == 0) {
            return;
        }
        int cut = mDone.toString().offsetByCodePoints(mDone.length(), -1);
        mDone.setLength(cut);
        mLastSegment = null;
        refreshResult();
    }

    private void status(final String message) {
        mLastStatusText = message == null ? "" : message;
        log("status: " + message);
        ui.post(new Runnable() {
            @Override
            public void run() {
                if (mStatusView != null) {
                    mStatusView.setText(message);
                }
            }
        });
    }

    private void log(String message) {
        Log.i(TAG, message);
    }

    private static String describeOcr(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < text.length() && i < 80; i++) {
            char c = text.charAt(i);
            if (c < 32 || Character.isWhitespace(c) || Character.isSpaceChar(c)
                    || c == '\u200B' || c == '\uFEFF') {
                b.append(String.format(java.util.Locale.US, "\\u%04x", (int) c));
            } else {
                b.append(c);
            }
        }
        if (text.length() > 80) {
            b.append("...");
        }
        return b.toString();
    }

    /**
     * Java String.trim() only removes chars <= U+0020. The Dosmono OCR engine
     * returns a lone ideographic/Unicode space while the camera sees no text;
     * without this check that one invisible character replaces the hint and
     * counts as a "callback".
     */
    private static boolean isBlankOcr(String text) {
        if (text == null) {
            return true;
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u200B' || c == '\uFEFF'
                    || Character.isWhitespace(c) || Character.isSpaceChar(c)) {
                continue;
            }
            return false;
        }
        return true;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    /** Small holder so this class still compiles against old Android stubs. */
    private static final class BuildVersion {
        static boolean hasMarshmallow() {
            return android.os.Build.VERSION.SDK_INT >= 23;
        }
    }

}
