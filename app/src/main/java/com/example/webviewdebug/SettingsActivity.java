package com.example.webviewdebug;

import android.os.Bundle;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 安全设置 Activity
 *
 * ★ 核心功能: 控制所有 WebView 安全配置 ★
 *
 * 所有开关对应一个 WebSettings 属性, 修改后立即生效
 *
 * Frida 可以 hook 这些开关的 getter/setter 来强制修改配置
 */
public class SettingsActivity extends AppCompatActivity {

    private SettingsManager settingsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        settingsManager = new SettingsManager(this);

        // 初始化所有开关
        initSwitches();

        // 显示 WebView 信息
        updateWebViewInfo();

        // 保存按钮
        findViewById(R.id.btnSaveSettings).setOnClickListener(v -> {
            saveAllSettings();
            Toast.makeText(this, "✅ 设置已保存", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void initSwitches() {
        // WebView 调试
        Switch swDebug = findViewById(R.id.switchWebDebug);
        swDebug.setChecked(settingsManager.isWebDebuggingEnabled());
        swDebug.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settingsManager.setWebDebuggingEnabled(isChecked);
            MyApplication.setWebViewDebuggingEnabled(isChecked);
        });

        // JavaScript
        Switch swJs = findViewById(R.id.switchJavaScript);
        swJs.setChecked(settingsManager.isJavaScriptEnabled());
        swJs.setOnCheckedChangeListener((buttonView, isChecked) ->
            settingsManager.setJavaScriptEnabled(isChecked));

        // DOM Storage
        Switch swDom = findViewById(R.id.switchDomStorage);
        swDom.setChecked(settingsManager.isDomStorageEnabled());
        swDom.setOnCheckedChangeListener((buttonView, isChecked) ->
            settingsManager.setDomStorageEnabled(isChecked));

        // 文件访问
        Switch swFile = findViewById(R.id.switchFileAccess);
        swFile.setChecked(settingsManager.isFileAccessEnabled());
        swFile.setOnCheckedChangeListener((buttonView, isChecked) ->
            settingsManager.setFileAccessEnabled(isChecked));

        // Universal 文件访问
        Switch swUniFile = findViewById(R.id.switchUniversalFileAccess);
        swUniFile.setChecked(settingsManager.isUniversalFileAccessEnabled());
        swUniFile.setOnCheckedChangeListener((buttonView, isChecked) ->
            settingsManager.setUniversalFileAccessEnabled(isChecked));

        // 缓存
        Switch swCache = findViewById(R.id.switchCache);
        swCache.setChecked(settingsManager.isCacheEnabled());
        swCache.setOnCheckedChangeListener((buttonView, isChecked) ->
            settingsManager.setCacheEnabled(isChecked));

        // Cookie
        Switch swCookie = findViewById(R.id.switchCookie);
        swCookie.setChecked(settingsManager.isCookieEnabled());
        swCookie.setOnCheckedChangeListener((buttonView, isChecked) ->
            settingsManager.setCookieEnabled(isChecked));

        // 混合内容
        Switch swMixed = findViewById(R.id.switchMixedContent);
        swMixed.setChecked(settingsManager.isMixedContentEnabled());
        swMixed.setOnCheckedChangeListener((buttonView, isChecked) ->
            settingsManager.setMixedContentEnabled(isChecked));

        // User-Agent
        EditText etUA = findViewById(R.id.etUserAgent);
        etUA.setText(settingsManager.getCustomUserAgent());
    }

    private void saveAllSettings() {
        // User-Agent
        EditText etUA = findViewById(R.id.etUserAgent);
        settingsManager.setCustomUserAgent(etUA.getText().toString());
    }

    private void updateWebViewInfo() {
        TextView tvInfo = findViewById(R.id.tvWebViewInfo);
        StringBuilder sb = new StringBuilder();
        sb.append("WebView 版本: ").append(WebView.getCurrentWebViewPackage() != null ?
            WebView.getCurrentWebViewPackage().versionName : "未知").append("\n\n");
        sb.append(settingsManager.getConfigSummary());
        sb.append("\n=== Frida Hook 指南 ===\n\n");
        sb.append("// 强制开启调试:\n");
        sb.append("Java.use(\"com.example.webviewdebug.MyApplication\")\n");
        sb.append("  .setWebViewDebuggingEnabled(true);\n\n");
        sb.append("// 强制开启JS:\n");
        sb.append("Java.choose(\"android.webkit.WebSettings\", {\n");
        sb.append("  onMatch: function(s) {\n");
        sb.append("    s.setJavaScriptEnabled(true);\n");
        sb.append("  }, onComplete: function() {}\n");
        sb.append("});\n");
        tvInfo.setText(sb.toString());
    }
}
