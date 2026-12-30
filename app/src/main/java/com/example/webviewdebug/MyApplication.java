package com.example.webviewdebug;

import android.app.Application;
import android.util.Log;
import android.webkit.WebView;

/**
 * Application 类 - 管理全局 WebView 调试状态
 *
 * Frida hook 点:
 *   - setWebViewDebuggingEnabled(boolean)  ← 总开关
 *   - isWebViewDebuggingEnabled()          ← 查询状态
 */
public class MyApplication extends Application {

    private static final String TAG = "WebViewDebug";
    private static MyApplication instance;
    private static boolean webViewDebuggingEnabled = false;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        // 从 SharedPreferences 读取上次的调试设置
        SettingsManager sm = new SettingsManager(this);
        boolean debugEnabled = sm.isWebDebuggingEnabled();
        setWebViewDebuggingEnabled(debugEnabled);

        Log.i(TAG, "[*] App启动, WebView调试=" + webViewDebuggingEnabled);
    }

    public static MyApplication getInstance() {
        return instance;
    }

    /**
     * ★ 设置 WebView 远程调试开关
     * ★ Frida 重点 hook 方法 ★
     *
     * 对应 API: WebView.setWebContentsDebuggingEnabled(boolean)
     *
     * Frida 强制开启:
     *   Java.use("com.example.webviewdebug.MyApplication")
     *       .setWebViewDebuggingEnabled(true);
     */
    public static void setWebViewDebuggingEnabled(boolean enabled) {
        webViewDebuggingEnabled = enabled;
        WebView.setWebContentsDebuggingEnabled(enabled);
        Log.i(TAG, "[*] WebView调试已" + (enabled ? "开启" : "关闭"));
    }

    /**
     * 查询当前调试状态
     */
    public static boolean isWebViewDebuggingEnabled() {
        return webViewDebuggingEnabled;
    }
}
