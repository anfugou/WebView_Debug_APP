package com.example.webviewdebug;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * 设置管理器 - 管理所有 WebView 安全配置项
 *
 * 所有配置通过 SharedPreferences 持久化存储
 */
public class SettingsManager {

    private static final String PREF_NAME = "webview_settings";
    private SharedPreferences prefs;

    public SettingsManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // ========== WebView 调试 ==========

    public boolean isWebDebuggingEnabled() {
        return prefs.getBoolean("web_debugging", false);
    }

    public void setWebDebuggingEnabled(boolean enabled) {
        prefs.edit().putBoolean("web_debugging", enabled).apply();
    }

    // ========== JavaScript ==========

    public boolean isJavaScriptEnabled() {
        return prefs.getBoolean("javascript", true);
    }

    public void setJavaScriptEnabled(boolean enabled) {
        prefs.edit().putBoolean("javascript", enabled).apply();
    }

    // ========== DOM Storage ==========

    public boolean isDomStorageEnabled() {
        return prefs.getBoolean("dom_storage", true);
    }

    public void setDomStorageEnabled(boolean enabled) {
        prefs.edit().putBoolean("dom_storage", enabled).apply();
    }

    // ========== 文件访问 ==========

    public boolean isFileAccessEnabled() {
        return prefs.getBoolean("file_access", false);
    }

    public void setFileAccessEnabled(boolean enabled) {
        prefs.edit().putBoolean("file_access", enabled).apply();
    }

    public boolean isUniversalFileAccessEnabled() {
        return prefs.getBoolean("universal_file_access", false);
    }

    public void setUniversalFileAccessEnabled(boolean enabled) {
        prefs.edit().putBoolean("universal_file_access", enabled).apply();
    }

    // ========== 缓存 ==========

    public boolean isCacheEnabled() {
        return prefs.getBoolean("cache", true);
    }

    public void setCacheEnabled(boolean enabled) {
        prefs.edit().putBoolean("cache", enabled).apply();
    }

    // ========== Cookie ==========

    public boolean isCookieEnabled() {
        return prefs.getBoolean("cookie", true);
    }

    public void setCookieEnabled(boolean enabled) {
        prefs.edit().putBoolean("cookie", enabled).apply();
    }

    // ========== 混合内容 ==========

    public boolean isMixedContentEnabled() {
        return prefs.getBoolean("mixed_content", false);
    }

    public void setMixedContentEnabled(boolean enabled) {
        prefs.edit().putBoolean("mixed_content", enabled).apply();
    }

    // ========== User-Agent ==========

    public String getCustomUserAgent() {
        return prefs.getString("user_agent", "");
    }

    public void setCustomUserAgent(String ua) {
        prefs.edit().putString("user_agent", ua).apply();
    }

    // ========== 获取所有配置摘要 ==========

    public String getConfigSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== WebView 安全配置摘要 ===\n\n");
        sb.append("调试模式: ").append(isWebDebuggingEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("JavaScript: ").append(isJavaScriptEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("DOM Storage: ").append(isDomStorageEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("文件访问: ").append(isFileAccessEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("Universal文件访问: ").append(isUniversalFileAccessEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("缓存: ").append(isCacheEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("Cookie: ").append(isCookieEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("混合内容: ").append(isMixedContentEnabled() ? "✅ 开启" : "❌ 关闭").append("\n");
        sb.append("\nUser-Agent: ").append(
            getCustomUserAgent().isEmpty() ? "(默认)" : getCustomUserAgent()
        ).append("\n");
        return sb.toString();
    }
}
