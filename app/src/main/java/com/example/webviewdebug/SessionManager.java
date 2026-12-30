package com.example.webviewdebug;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.CookieManager;

import java.util.UUID;

/**
 * 会话管理器 - 模拟登录后存储会话信息
 *
 * 用于演示 XSS 窃取本地会话的漏洞
 */
public class SessionManager {

    private static final String PREF_NAME = "user_session";
    private SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * 用户登录 - 生成并存储会话信息
     */
    public void login(String username) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String sessionId = "sess_" + UUID.randomUUID().toString().substring(0, 16);
        long loginTime = System.currentTimeMillis();

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("username", username);
        editor.putString("token", token);
        editor.putString("session_id", sessionId);
        editor.putLong("login_time", loginTime);
        editor.putLong("expire_time", loginTime + 86400000); // 24小时后过期
        editor.putBoolean("is_logged_in", true);

        // 存储一些"敏感"信息用于演示
        editor.putString("user_id", "10001");
        editor.putString("email", username + "@example.com");
        editor.putString("phone", "138****" + (1000 + (int)(Math.random() * 9000)));
        editor.putString("role", "admin");
        editor.putString("api_key", "sk-" + token.substring(0, 24));
        editor.putString("internal_token", "internal_" + token.substring(0, 16));
        editor.apply();

        // 同时设置 Cookie (用于演示 Cookie 窃取)
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setCookie("http://localhost", "token=" + token);
        cookieManager.setCookie("http://localhost", "session=" + sessionId);
        cookieManager.setCookie("http://localhost", "username=" + username);
        cookieManager.setCookie("http://localhost", "role=admin");
        cookieManager.setCookie("http://localhost", "internal_key=secret_" + token.substring(0, 8));
    }

    /**
     * 退出登录
     */
    public void logout() {
        prefs.edit().clear().apply();
        CookieManager.getInstance().removeAllCookies(null);
    }

    /**
     * 是否已登录
     */
    public boolean isLoggedIn() {
        boolean loggedIn = prefs.getBoolean("is_logged_in", false);
        if (loggedIn) {
            long expireTime = prefs.getLong("expire_time", 0);
            if (System.currentTimeMillis() > expireTime) {
                logout();
                return false;
            }
        }
        return loggedIn;
    }

    /**
     * 获取用户名
     */
    public String getUsername() {
        return prefs.getString("username", "");
    }

    /**
     * 获取 Token
     */
    public String getToken() {
        return prefs.getString("token", "");
    }

    /**
     * 获取所有会话信息 (JSON)
     */
    public String getSessionInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"username\":\"").append(prefs.getString("username", "")).append("\",");
        sb.append("\"user_id\":\"").append(prefs.getString("user_id", "")).append("\",");
        sb.append("\"token\":\"").append(prefs.getString("token", "")).append("\",");
        sb.append("\"session_id\":\"").append(prefs.getString("session_id", "")).append("\",");
        sb.append("\"email\":\"").append(prefs.getString("email", "")).append("\",");
        sb.append("\"phone\":\"").append(prefs.getString("phone", "")).append("\",");
        sb.append("\"role\":\"").append(prefs.getString("role", "")).append("\",");
        sb.append("\"api_key\":\"").append(prefs.getString("api_key", "")).append("\",");
        sb.append("\"internal_token\":\"").append(prefs.getString("internal_token", "")).append("\",");
        sb.append("\"login_time\":").append(prefs.getLong("login_time", 0)).append(",");
        sb.append("\"expire_time\":").append(prefs.getLong("expire_time", 0));
        sb.append("}");
        return sb.toString();
    }
}
