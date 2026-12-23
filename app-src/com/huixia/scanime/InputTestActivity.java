package com.huixia.scanime;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import me.jessyan.autosize.AutoSize;
import me.jessyan.autosize.internal.CancelAdapt;

/**
 * A tiny local test field. It helps verify scanning/voice/commitText end to end
 * without relying on a third-party app's editor behaviour.
 */
public class InputTestActivity extends Activity implements CancelAdapt {
    private EditText mEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ImeLayoutMetrics.adaptGlobalDesignSize();
        super.onCreate(savedInstanceState);
        try {
            AutoSize.cancelAdapt(this);
        } catch (Throwable ignored) {
        }
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(6), dp(2), dp(6), dp(2));
        root.setBackgroundColor(0xFF000000);

        TextView label = new TextView(this);
        label.setText("输入测试 · 点键盘左下角切换 → 扫描 / 语音");
        label.setTextColor(0xFFC7C7CC);
        label.setTextSize(12.5f);
        root.addView(label, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        mEdit = new EditText(this);
        mEdit.setSingleLine(true);
        mEdit.setTextSize(18);
        mEdit.setTextColor(0xFFFFFFFF);
        mEdit.setHintTextColor(0xFF8E8E93);
        mEdit.setBackgroundColor(0xFF101013);
        mEdit.setHint("测试文字会出现在这里");
        mEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE);
        mEdit.setSelectAllOnFocus(false);
        mEdit.setGravity(Gravity.CENTER_VERTICAL);
        mEdit.setPadding(dp(5), dp(1), dp(5), dp(1));
        mEdit.setMinHeight(0);
        root.addView(mEdit, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(34)));

        setContentView(root);
        mEdit.requestFocus();
        mEdit.postDelayed(new Runnable() {
            @Override
            public void run() {
                InputMethodManager imm = (InputMethodManager)
                        getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(mEdit, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        }, 300L);
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            AutoSize.cancelAdapt(this);
        } catch (Throwable ignored) {
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
