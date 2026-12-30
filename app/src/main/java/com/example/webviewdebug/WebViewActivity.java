package com.example.webviewdebug;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

/**
 * WebView 页面 Activity
 *
 * ★ 安全测试核心 ★
 * 根据 SettingsManager 中的配置动态设置 WebView 属性
 *
 * Frida 重点 hook 方法:
 *   - configureWebView()         ← 总配置入口
 *   - applySettings(WebSettings) ← 应用设置
 *   - enableDebugMode()          ← 开启调试
 *   - disableDebugMode()         ← 关闭调试
 */
public class WebViewActivity extends AppCompatActivity {

    private static final String TAG = "WebViewActivity";
    private WebView webView;
    private SettingsManager settingsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        webView = findViewById(R.id.webView);
        settingsManager = new SettingsManager(this);

        // === 工具栏按钮 ===

        // 返回按钮 - 返回主页
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // 关闭当前 Activity，返回主页
            }
        });

        // WebView 后退按钮
        final Button btnWebBack = findViewById(R.id.btnWebViewBack);
        btnWebBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (webView.canGoBack()) {
                    webView.goBack();
                }
            }
        });

        // 主页按钮
        Button btnHome = findViewById(R.id.btnHome);
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(WebViewActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            }
        });

        // 处理系统返回键 (新版 API)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });

        // 配置 WebView
        configureWebView();

        // 加载页面
        String url = getIntent().getStringExtra("url");
        String title = "WebView";
        if (url != null) {
            // 设置标题
            if (url.contains("xss")) title = "XSS 测试";
            else if (url.contains("jsbridge")) title = "JSBridge 测试";
            else if (url.contains("payment")) title = "支付测试";
            else if (url.contains("auth")) title = "越权测试";
            else if (url.contains("file")) title = "文件读取";
            else if (url.contains("redirect")) title = "URL跳转";
            else if (url.contains("vulnerability_guide")) title = "漏洞测试大全";
            else if (url.contains("guide")) title = "调试教程";
            else if (url.startsWith("http")) title = "远程页面";

            if (url.startsWith("http://") || url.startsWith("https://")) {
                webView.loadUrl(url);
            } else {
                // 加版本号防止 WebView 使用缓存的旧版本 HTML
                webView.loadUrl("file:///android_asset/" + url + "?v=" + System.currentTimeMillis());
            }
        } else {
            webView.loadUrl("file:///android_asset/index.html");
        }

        // 显示标题
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText(title);
    }

    /**
     * ★ 配置 WebView (总入口)
     * ★ Frida 可以直接 hook 这个方法控制所有配置 ★
     */
    private void configureWebView() {
        Log.i(TAG, "[*] 配置 WebView...");

        WebSettings settings = webView.getSettings();

        // 清除缓存，确保加载最新版本的 HTML (防止旧版 XSS 自动执行)
        webView.clearCache(true);

        // 应用用户设置
        applySettings(settings);

        // 设置 Client
        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                TextView tvTitle = findViewById(R.id.tvTitle);
                if (tvTitle != null && title != null && !title.startsWith("file://")) {
                    tvTitle.setText(title);
                }
            }
        });

        // 添加 JSBridge 接口
        webView.addJavascriptInterface(new JsBridge(this), "TestBridge");

        // 显示当前调试状态
        boolean debugEnabled = settingsManager.isWebDebuggingEnabled();
        Toast.makeText(this,
            "WebView 调试: " + (debugEnabled ? "已开启" : "已关闭") +
            "\nchrome://inspect 可连接",
            Toast.LENGTH_LONG).show();

        Log.i(TAG, "[*] WebView 配置完成");
    }

    /**
     * ★ 应用安全设置到 WebView
     * ★ Frida hook 点: 可以单独 hook 这个方法来控制所有配置 ★
     *
     * Frida 强制开启所有危险配置:
     *   var WVA = Java.use("com.example.webviewdebug.WebViewActivity");
     *   WVA.applySettings.implementation = function(settings) {
     *       console.log("[*] Frida: 强制开启所有配置");
     *       settings.setJavaScriptEnabled(true);
     *       settings.setDomStorageEnabled(true);
     *       settings.setAllowFileAccess(true);
     *       settings.setAllowUniversalAccessFromFileURLs(true);
     *       settings.setMixedContentMode(0); // MIXED_CONTENT_ALWAYS_ALLOW
     *   };
     */
    private void applySettings(WebSettings settings) {
        // JavaScript
        settings.setJavaScriptEnabled(settingsManager.isJavaScriptEnabled());

        // DOM Storage
        settings.setDomStorageEnabled(settingsManager.isDomStorageEnabled());

        // 文件访问
        settings.setAllowFileAccess(settingsManager.isFileAccessEnabled());
        settings.setAllowUniversalAccessFromFileURLs(settingsManager.isUniversalFileAccessEnabled());
        settings.setAllowFileAccessFromFileURLs(settingsManager.isUniversalFileAccessEnabled());

        // 缓存
        if (settingsManager.isCacheEnabled()) {
            settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        } else {
            settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        }

        // Cookie (通过 CookieManager 控制)
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(settingsManager.isCookieEnabled());
        cookieManager.setAcceptThirdPartyCookies(webView, settingsManager.isCookieEnabled());

        // 混合内容
        if (settingsManager.isMixedContentEnabled()) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        } else {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        }

        // User-Agent
        String customUA = settingsManager.getCustomUserAgent();
        if (customUA != null && !customUA.isEmpty()) {
            settings.setUserAgentString(customUA);
        }

        // 调试模式 (全局设置, 在 MyApplication 中)
        MyApplication.setWebViewDebuggingEnabled(settingsManager.isWebDebuggingEnabled());

        Log.i(TAG, "[*] 设置已应用:");
        Log.i(TAG, "    JS=" + settings.getJavaScriptEnabled());
        Log.i(TAG, "    DOM=" + settings.getDomStorageEnabled());
        Log.i(TAG, "    File=" + settings.getAllowFileAccess());
        Log.i(TAG, "    Debug=" + MyApplication.isWebViewDebuggingEnabled());
    }

    /**
     * ★ 运行时开启调试模式
     * ★ Frida 直接调用: Java.use("...WebViewActivity").enableDebugMode() ★
     */
    public void enableDebugMode() {
        Log.i(TAG, "[*] 开启调试模式...");
        settingsManager.setWebDebuggingEnabled(true);
        MyApplication.setWebViewDebuggingEnabled(true);
        runOnUiThread(() ->
            Toast.makeText(this, "✅ WebView调试已开启\n访问 chrome://inspect 连接",
                Toast.LENGTH_LONG).show()
        );
    }

    /**
     * ★ 运行时关闭调试模式
     * ★ Frida 直接调用: Java.use("...WebViewActivity").disableDebugMode() ★
     */
    public void disableDebugMode() {
        Log.i(TAG, "[*] 关闭调试模式...");
        settingsManager.setWebDebuggingEnabled(false);
        MyApplication.setWebViewDebuggingEnabled(false);
        runOnUiThread(() ->
            Toast.makeText(this, "❌ WebView调试已关闭",
                Toast.LENGTH_SHORT).show()
        );
    }

    /**
     * ★ 获取当前 WebView 实例
     * ★ Frida 可以获取此实例来动态修改配置 ★
     *
     * Frida 示例:
     *   Java.choose("com.example.webviewdebug.WebViewActivity", {
     *       onMatch: function(instance) {
     *           var webView = instance.getWebView();
     *           webView.evaluateJavascript("alert(1)", null);
     *       },
     *       onComplete: function() {}
     *   });
     */
    public WebView getWebView() {
        return webView;
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
