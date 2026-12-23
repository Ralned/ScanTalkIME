package com.huixia.scanime;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Camera;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import me.jessyan.autosize.AutoSize;
import me.jessyan.autosize.internal.CancelAdapt;

/**
 * Launcher/help screen. It implements CancelAdapt so the iFlytek AutoSize
 * library does NOT force this screen onto a 160dp-wide watch canvas.
 */
public class SetupActivity extends Activity implements CancelAdapt {
    private static final int REQ_PERMISSIONS = 5001;
    private static final String SETTINGS_PREFS = "scanime_settings";
    private static final String KEY_CAMERA_ID = "camera_id";
    private static final String KEY_CAMERA_SCHEMA = "camera_pref_schema";
    private static final int CAMERA_SCHEMA_VERSION = 2;
    private TextView mStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ImeLayoutMetrics.adaptGlobalDesignSize();
        super.onCreate(savedInstanceState);
        try {
            AutoSize.cancelAdapt(this);
        } catch (Throwable ignored) {
        }
        setContentView(buildContentView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            AutoSize.cancelAdapt(this);
        } catch (Throwable ignored) {
        }
        refreshStatus();
    }

    private View buildContentView() {
        boolean landscape = isLandscape();
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFillViewport(true);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        if (landscape) {
            page.setPadding(dp(16), dp(8), dp(16), dp(8));
        } else {
            page.setPadding(dp(22), dp(20), dp(22), dp(22));
        }
        scroll.addView(page, new ScrollView.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(this);
        title.setText("ScanTalk");
        title.setTextSize(landscape ? 27 : 30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.WHITE);
        page.addView(title);

        View.OnClickListener enableListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
                } catch (Throwable t) {
                    Toast.makeText(SetupActivity.this,
                            "无法打开输入法设置：" + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        };
        View.OnClickListener selectListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    InputMethodManager imm = (InputMethodManager)
                            getSystemService(INPUT_METHOD_SERVICE);
                    imm.showInputMethodPicker();
                } catch (Throwable t) {
                    Toast.makeText(SetupActivity.this,
                            "无法打开输入法选择器，请在系统设置里选择：" + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            }
        };
        View.OnClickListener permissionListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestRuntimePermissions();
            }
        };
        View.OnClickListener testScanListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SetupActivity.this, ScanActivity.class));
            }
        };
        View.OnClickListener moreListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent i = new Intent();
                    i.setClassName(SetupActivity.this,
                            "com.iflytek.inputmethod.wear.LauncherSettingsActivity");
                    startActivity(i);
                } catch (Throwable t) {
                    Toast.makeText(SetupActivity.this,
                            "无法打开讯飞设置：" + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        };
        View.OnClickListener inputTestListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SetupActivity.this, InputTestActivity.class));
            }
        };
        View.OnClickListener cameraListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCameraSettings();
            }
        };
        View.OnClickListener diagnosticsListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showScanDiagnostics();
            }
        };

        if (landscape) {
            LinearLayout columns = new LinearLayout(this);
            columns.setOrientation(LinearLayout.HORIZONTAL);
            columns.setBaselineAligned(false);

            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            LinearLayout right = new LinearLayout(this);
            right.setOrientation(LinearLayout.VERTICAL);

            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.28f);
            LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
            rightLp.leftMargin = dp(16);
            columns.addView(left, leftLp);
            columns.addView(right, rightLp);
            page.addView(columns);

            mStatus = makeStatusView(15.5f, dp(4));
            addWrapped(left, mStatus, 0);
            addButtonRow(left,
                    makeActionButton("① 启用输入法", 15.5f, enableListener),
                    makeActionButton("② 切换输入法", 15.5f, selectListener), 4);
            addButtonRow(left,
                    makeActionButton("③ 授权麦克风/相机", 15.5f, permissionListener),
                    makePrimaryButton("④ 测试扫描取字", 15.5f, testScanListener), 4);
            addButtonRow(left,
                    makeActionButton("镜头设置", 15.5f, cameraListener),
                    makeActionButton("扫描诊断", 15.5f, diagnosticsListener), 4);
            addButtonRow(left,
                    makeActionButton("讯飞键盘/语音设置", 15.5f, moreListener),
                    makeActionButton("输入测试", 15.5f, inputTestListener), 4);
            addHelp(right, true);
        } else {
            mStatus = makeStatusView(17.5f, 8);
            addWrapped(page, mStatus, 0);
            addWrapped(page, makeActionButton("① 在系统设置中启用输入法", 17.5f, enableListener), 9);
            addWrapped(page, makeActionButton("② 选择「ScanTalk」", 17.5f, selectListener), 9);
            addWrapped(page, makeActionButton("③ 授予麦克风与相机权限", 17.5f, permissionListener), 9);
            addWrapped(page, makePrimaryButton("④ 测试扫描取字", 17.5f, testScanListener), 9);
            addWrapped(page, makeActionButton("镜头设置（默认镜头01）", 17.5f, cameraListener), 9);
            addWrapped(page, makeActionButton("扫描诊断", 17.5f, diagnosticsListener), 9);
            addWrapped(page, makeActionButton("更多语音 / 键盘设置（讯飞原设置）",
                    17.5f, moreListener), 9);
            addWrapped(page, makeActionButton("输入测试输入框", 17.5f, inputTestListener), 9);
            addHelp(page, false);
        }
        return scroll;
    }

    private TextView makeStatusView(float textSize, int padding) {
        TextView status = new TextView(this);
        status.setTextSize(textSize);
        status.setTextColor(0xFFD0D0D5);
        status.setLineSpacing(dp(2), 1f);
        status.setPadding(0, padding, 0, padding);
        return status;
    }

    private Button makeActionButton(String text, float textSizeSp,
                                    View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(textSizeSp);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(5), 0, dp(5), 0);
        button.setMinHeight(0);
        button.setMinWidth(0);
        button.setBackground(rounded(0xFF1E1E20, dp(12), 0x33FFFFFF));
        button.setOnClickListener(listener);
        return button;
    }

    private Button makePrimaryButton(String text, float textSizeSp,
                                     View.OnClickListener listener) {
        Button button = makeActionButton(text, textSizeSp, listener);
        button.setBackground(rounded(0xFF2F7DF6, dp(12), 0));
        return button;
    }

    private void addWrapped(LinearLayout parent, View child, int topMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                topMarginDp == 0 && child instanceof Button ? dp(36)
                        : (child instanceof Button ? dp(42) : LinearLayout.LayoutParams.WRAP_CONTENT));
        lp.topMargin = dp(topMarginDp);
        parent.addView(child, lp);
    }

    private void addButtonRow(LinearLayout parent, Button left, Button right, int marginDp) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBaselineAligned(false);
        LinearLayout.LayoutParams lpLeft = new LinearLayout.LayoutParams(
                0, dp(40), 1f);
        lpLeft.topMargin = dp(marginDp);
        lpLeft.rightMargin = dp(3);
        LinearLayout.LayoutParams lpRight = new LinearLayout.LayoutParams(
                0, dp(40), 1f);
        lpRight.topMargin = dp(marginDp);
        lpRight.leftMargin = dp(3);
        row.addView(left, lpLeft);
        row.addView(right, lpRight);
        parent.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void addHelp(LinearLayout parent, boolean landscape) {
        TextView heading = new TextView(this);
        heading.setText("使用方法");
        heading.setTextSize(landscape ? 17f : 19f);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setTextColor(Color.WHITE);
        heading.setPadding(0, 0, 0, dp(landscape ? 3 : 5));
        parent.addView(heading, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView help = new TextView(this);
        help.setText("键盘左下角切换键 → 扫描输入 / 语音输入\n"
                + "按笔侧键或点「开始」扫描\n"
                + "停止后点文字可改，再点「插入」");
        help.setTextSize(landscape ? 15.5f : 17.5f);
        help.setTextColor(0xFFC7C7CC);
        help.setLineSpacing(dp(landscape ? 3 : 5), 1f);
        parent.addView(help, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private boolean isLandscape() {
        DisplayMetrics m = Resources.getSystem().getDisplayMetrics();
        return m.widthPixels > m.heightPixels
                && getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    private void refreshStatus() {
        if (mStatus == null) {
            return;
        }
        String enabledList = null;
        String current = null;
        try {
            enabledList = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_INPUT_METHODS);
            current = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.DEFAULT_INPUT_METHOD);
        } catch (Throwable ignored) {
        }
        ComponentName own = new ComponentName(this, ScanFlyIME.class);
        boolean enabled = containsIme(enabledList, own) || isEnabledViaManager();
        boolean selected = containsIme(current, own);
        boolean mic = hasPermission(Manifest.permission.RECORD_AUDIO);
        boolean camera = hasPermission(Manifest.permission.CAMERA);
        String text;
        boolean ok;
        if (!enabled) {
            text = "输入法未启用 · 点「① 启用输入法」";
            ok = false;
        } else if (!selected) {
            text = "输入法已启用但未选中 · 点「② 切换输入法」";
            ok = false;
        } else if (!mic || !camera) {
            text = "输入法已选中 · "
                    + (!mic && !camera ? "麦克风、相机" : (!mic ? "麦克风" : "相机"))
                    + "未授权 · 点「③ 授权」";
            ok = false;
        } else {
            text = "✓ 输入法已启用并选中 · 麦克风/相机已授权";
            ok = true;
        }
        mStatus.setText(text);
        mStatus.setTextColor(ok ? 0xFFD0D0D5 : 0xFFFFCC80);
    }

    private String scanServiceSummary() {
        StringBuilder result = new StringBuilder();
        PackageManager pm = getPackageManager();
        try {
            Intent spen = new Intent("com.spen.service.spenOcr");
            spen.setPackage("com.spen");
            if (pm.resolveService(spen, 0) != null) {
                result.append("检测到 SPEN");
            }
        } catch (Throwable ignored) {
        }
        try {
            pm.getServiceInfo(new ComponentName("com.dosmono.sdk1",
                    "com.dosmono.sdk.ScanOcrService"), 0);
            if (result.length() > 0) {
                result.append(" / ");
            }
            result.append("检测到 JXW");
        } catch (Throwable ignored) {
        }
        if (result.length() == 0) {
            return "未检测到（仍可在扫描页重试连接）";
        }
        return result.toString();
    }

    // ------------------------------------------------------------------
    // Default scan camera (kept in the same prefs as ScanActivity)
    // ------------------------------------------------------------------

    private int cameraCount() {
        try {
            return Camera.getNumberOfCameras();
        } catch (Throwable t) {
            return 0;
        }
    }

    private int preferredCameraId() {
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

    /** Currently selected default: schema-2 pref, otherwise lens 01 on this device. */
    private int currentCameraId() {
        int count = cameraCount();
        if (count <= 0) {
            return -1;
        }
        try {
            SharedPreferences sp = getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE);
            int saved = sp.getInt(KEY_CAMERA_ID, -1);
            boolean migrated = sp.getInt(KEY_CAMERA_SCHEMA, 0) >= CAMERA_SCHEMA_VERSION;
            if (migrated && saved >= 0 && saved < count) {
                return saved;
            }
        } catch (Throwable ignored) {
        }
        return preferredCameraId();
    }

    private String cameraFacing(int id) {
        try {
            Camera.CameraInfo info = new Camera.CameraInfo();
            Camera.getCameraInfo(id, info);
            return info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT ? "前置" : "后置";
        } catch (Throwable t) {
            return "方向未知";
        }
    }

    private String cameraLabel(int id) {
        return String.format(java.util.Locale.US, "镜头 %02d（ID %d，%s）",
                id, id, cameraFacing(id));
    }

    private String cameraSummary() {
        int count = cameraCount();
        if (count <= 0) {
            return "未检测到相机";
        }
        int id = currentCameraId();
        if (id < 0) {
            return "自动（本机 " + count + " 个）";
        }
        return cameraLabel(id) + "（本机 " + count + " 个）";
    }

    private void showCameraSettings() {
        final int count = cameraCount();
        if (count <= 0) {
            Toast.makeText(this, "本机未检测到相机", Toast.LENGTH_LONG).show();
            return;
        }
        final int current = currentCameraId();
        String[] labels = new String[count];
        for (int i = 0; i < count; i++) {
            labels[i] = cameraLabel(i) + (i == current ? "   当前默认" : "");
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("选择默认扫描镜头（默认 镜头01）")
                .setSingleChoiceItems(labels, current, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        try {
                            getSharedPreferences(SETTINGS_PREFS, MODE_PRIVATE).edit()
                                    .putInt(KEY_CAMERA_ID, which)
                                    .putInt(KEY_CAMERA_SCHEMA, CAMERA_SCHEMA_VERSION)
                                    .commit();
                            Toast.makeText(SetupActivity.this,
                                    "默认镜头已设为 " + cameraLabel(which), Toast.LENGTH_SHORT).show();
                            refreshStatus();
                        } catch (Throwable t) {
                            Toast.makeText(SetupActivity.this,
                                    "保存镜头设置失败：" + t, Toast.LENGTH_LONG).show();
                        }
                        d.dismiss();
                    }
                })
                .setNegativeButton("取消", null)
                .create();
        dialog.show();
    }

    // ------------------------------------------------------------------
    // Diagnostics (moved out of the scan screen into SetupActivity)
    // ------------------------------------------------------------------

    private String buildScanDiagnostics() {
        StringBuilder r = new StringBuilder();
        try {
            r.append("版本：").append(getPackageManager()
                    .getPackageInfo(getPackageName(), 0).versionName).append('\n');
        } catch (Throwable ignored) {
        }
        r.append("机型：").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append("；Android ").append(Build.VERSION.RELEASE)
                .append(" / API ").append(Build.VERSION.SDK_INT).append('\n');
        DisplayMetrics sys = Resources.getSystem().getDisplayMetrics();
        r.append("屏幕：").append(sys.widthPixels).append('×').append(sys.heightPixels)
                .append(" px，density ")
                .append(String.format(java.util.Locale.US, "%.3f", sys.density)).append('\n');

        String enabledList = null;
        String current = null;
        try {
            enabledList = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.ENABLED_INPUT_METHODS);
            current = Settings.Secure.getString(getContentResolver(),
                    Settings.Secure.DEFAULT_INPUT_METHOD);
        } catch (Throwable ignored) {
        }
        ComponentName own = new ComponentName(this, ScanFlyIME.class);
        r.append("输入法：")
                .append((containsIme(enabledList, own) || isEnabledViaManager()) ? "已启用" : "未启用")
                .append("，").append(containsIme(current, own) ? "已选中" : "未选中").append('\n');
        r.append("权限：麦克风 ").append(hasPermission(Manifest.permission.RECORD_AUDIO) ? "已授权" : "未授权")
                .append("；相机 ").append(hasPermission(Manifest.permission.CAMERA) ? "已授权" : "未授权")
                .append('\n');
        r.append("扫描服务：").append(scanServiceSummary()).append('\n');
        try {
            r.append("JXW 版本：").append(getPackageManager()
                    .getPackageInfo("com.dosmono.sdk1", 0).versionName).append('\n');
        } catch (Throwable ignored) {
        }

        int count = cameraCount();
        r.append("相机数量：").append(count).append('\n');
        if (count > 0) {
            r.append("默认镜头：").append(cameraLabel(currentCameraId())).append('\n');
            for (int i = 0; i < count; i++) {
                r.append("  ").append(cameraLabel(i)).append('\n');
            }
        }
        try {
            String last = getSharedPreferences("scanime_diag", MODE_PRIVATE)
                    .getString("last_scan", null);
            if (last != null && last.length() > 0) {
                r.append("\n上次扫描摘要：\n").append(last).append('\n');
            }
        } catch (Throwable ignored) {
        }
        r.append("实时扫描状态在扫描页查看；本页显示当前环境、权限、镜头和上次扫描摘要。\n\n");
        r.append("排查建议：\n")
                .append("1. 确认相机已被本输入法授权；若扫不到字，先在「镜头设置」使用默认镜头01。\n")
                .append("2. 关掉可能占用相机的原扫描笔/搜题应用，回到「测试扫描取字」重试。\n")
                .append("3. 扫描结束仍异常时，在扫描页查看状态提示后再回到本页复制诊断。");
        return r.toString();
    }

    private void showScanDiagnostics() {
        refreshStatus();
        final String report = buildScanDiagnostics();
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("扫描诊断")
                .setMessage(report)
                .setPositiveButton("复制诊断", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        try {
                            ClipboardManager clipboard = (ClipboardManager)
                                    getSystemService(CLIPBOARD_SERVICE);
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(ClipData.newPlainText("扫描诊断", report));
                                Toast.makeText(SetupActivity.this, "扫描诊断已复制",
                                        Toast.LENGTH_SHORT).show();
                            }
                        } catch (Throwable t) {
                            Toast.makeText(SetupActivity.this, "复制诊断失败：" + t,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("关闭", null)
                .create();
        dialog.show();
    }

    private boolean isEnabledViaManager() {
        try {
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(INPUT_METHOD_SERVICE);
            for (android.view.inputmethod.InputMethodInfo info : imm.getEnabledInputMethodList()) {
                if (getPackageName().equals(info.getPackageName())
                        && ScanFlyIME.class.getName().equals(info.getServiceName())) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean containsIme(String list, ComponentName own) {
        if (TextUtils.isEmpty(list)) {
            return false;
        }
        return list.contains(own.flattenToString())
                || list.contains(own.flattenToShortString());
    }

    private boolean hasPermission(String permission) {
        return Build.VERSION.SDK_INT < 23
                || checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestRuntimePermissions() {
        if (Build.VERSION.SDK_INT < 23) {
            Toast.makeText(this, "当前系统无需动态申请权限", Toast.LENGTH_SHORT).show();
            return;
        }
        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO,
                Manifest.permission.CAMERA}, REQ_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSIONS) {
            refreshStatus();
            Toast.makeText(this, "权限状态已更新；如被永久拒绝，请到系统应用权限页手动开启",
                    Toast.LENGTH_LONG).show();
        }
    }

    private GradientDrawable rounded(int color, int radius, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        if (strokeColor != 0) {
            d.setStroke(1, strokeColor);
        }
        return d;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
