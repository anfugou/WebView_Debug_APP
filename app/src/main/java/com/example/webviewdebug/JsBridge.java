package com.example.webviewdebug;

import android.content.Context;
import android.util.Base64;
import android.util.Log;
import android.webkit.JavascriptInterface;

import org.json.JSONObject;

/**
 * JSBridge 接口 - WebView 与 JS 的交互桥梁
 *
 * ★ 安全测试重点 ★
 * 这个类暴露了多个敏感接口给 JavaScript，用于演示常见安全漏洞：
 *   1. 敏感信息泄露 (getUserInfo)
 *   2. 越权访问 (getUserInfo with userId)
 *   3. 支付金额篡改 (pay)
 *   4. 任意文件读取 (readFile)
 *   5. 命令执行风险 (eval)
 *
 * Frida hook 示例:
 *   Java.use("com.example.webviewdebug.JsBridge").getUserInfo.overload().implementation = function() {
 *       console.log("[*] getUserInfo called");
 *       return this.getUserInfo();
 *   };
 */
public class JsBridge {

    private static final String TAG = "JsBridge";
    private Context context;

    public JsBridge(Context context) {
        this.context = context;
    }

    /**
     * ★ 获取当前用户信息 (敏感信息泄露演示)
     *
     * 安全漏洞: 返回了过多敏感信息(password, token等)
     *
     * JS 调用: window.TestBridge.getUserInfo()
     *
     * Frida hook:
     *   var JsBridge = Java.use("com.example.webviewdebug.JsBridge");
     *   JsBridge.getUserInfo.overload().implementation = function() {
     *       var result = this.getUserInfo();
     *       console.log("[*] getUserInfo => " + result);
     *       return result;
     *   };
     */
    @JavascriptInterface
    public String getUserInfo() {
        Log.i(TAG, "[*] JS调用: getUserInfo()");
        try {
            JSONObject json = new JSONObject();
            json.put("userId", "10001");
            json.put("username", "testuser");
            json.put("email", "test@example.com");
            json.put("phone", "13800138000");
            json.put("password", "admin123");        // 漏洞: 明文密码泄露
            json.put("token", "eyJhbGciOiJIUzI1NiJ9");  // 漏洞: token 泄露
            json.put("role", "admin");
            json.put("session", "sess_abc123xyz");
            return json.toString();
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }

    /**
     * ★ 获取指定用户信息 (越权访问演示)
     *
     * 安全漏洞: 没有权限校验，可以查询任意用户
     *
     * JS 调用: window.TestBridge.getUserInfo("10087")
     *
     * Frida hook:
     *   JsBridge.getUserInfo.overload("java.lang.String").implementation = function(id) {
     *       console.log("[*] 越权查询: userId=" + id);
     *       return this.getUserInfo(id);
     *   };
     */
    @JavascriptInterface
    public String getUserInfo(String userId) {
        Log.i(TAG, "[*] JS调用: getUserInfo(userId=" + userId + ")");
        try {
            JSONObject json = new JSONObject();
            json.put("userId", userId);
            json.put("username", "user_" + userId);
            json.put("email", "user" + userId + "@example.com");
            json.put("phone", "1380013" + userId);
            json.put("password", "password_" + userId);  // 漏洞: 任意用户密码泄露
            json.put("role", userId.equals("10001") ? "admin" : "user");
            return json.toString();
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }

    /**
     * ★ 支付接口 (支付金额篡改演示)
     *
     * 安全漏洞: 金额由前端控制，服务端未校验
     *
     * JS 调用: window.TestBridge.pay('{"orderId":"001","amount":"0.01","productId":"P100"}')
     *
     * Frida hook:
     *   JsBridge.pay.implementation = function(jsonStr) {
     *       var obj = JSON.parse(jsonStr);
     *       console.log("[*] 支付拦截: 原价=" + obj.amount);
     *       obj.amount = "0.01";  // 篡改金额
     *       console.log("[*] 篡改后: " + JSON.stringify(obj));
     *       return this.pay(JSON.stringify(obj));
     *   };
     */
    @JavascriptInterface
    public String pay(String jsonStr) {
        Log.i(TAG, "[*] JS调用: pay(" + jsonStr + ")");
        try {
            JSONObject req = new JSONObject(jsonStr);
            String orderId = req.optString("orderId", "unknown");
            String amount = req.optString("amount", "0");
            String productId = req.optString("productId", "unknown");

            // 漏洞: 直接使用前端传来的金额，没有校验
            Log.i(TAG, "[*] 支付处理: orderId=" + orderId + " amount=" + amount);

            JSONObject resp = new JSONObject();
            resp.put("status", "success");
            resp.put("orderId", orderId);
            resp.put("amount", amount);
            resp.put("message", "支付成功(漏洞:金额未校验)");
            return resp.toString();
        } catch (Exception e) {
            return "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
        }
    }

    /**
     * ★ 文件读取接口 (任意文件读取演示)
     *
     * 安全漏洞: 没有路径限制，可读取应用私有文件
     *
     * JS 调用: window.TestBridge.readFile("/data/data/com.example.webviewdebug/shared_prefs/webview_settings.xml")
     *
     * Frida hook:
     *   JsBridge.readFile.implementation = function(path) {
     *       console.log("[*] 文件读取: " + path);
     *       return this.readFile(path);
     *   };
     */
    @JavascriptInterface
    public String readFile(String path) {
        Log.i(TAG, "[*] JS调用: readFile(" + path + ")");
        try {
            // 漏洞: 直接读取文件，没有路径校验
            java.io.File file = new java.io.File(path);
            if (file.exists() && file.canRead()) {
                java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.FileReader(file));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();
                return sb.toString();
            } else {
                return "文件不存在或无法读取: " + path;
            }
        } catch (Exception e) {
            return "读取失败: " + e.getMessage();
        }
    }

    /**
     * ★ 获取设备信息 (信息收集演示)
     *
     * JS 调用: window.TestBridge.getDeviceInfo()
     */
    @JavascriptInterface
    public String getDeviceInfo() {
        Log.i(TAG, "[*] JS调用: getDeviceInfo()");
        try {
            JSONObject json = new JSONObject();
            json.put("brand", android.os.Build.BRAND);
            json.put("model", android.os.Build.MODEL);
            json.put("android_version", android.os.Build.VERSION.RELEASE);
            json.put("sdk_version", android.os.Build.VERSION.SDK_INT);
            json.put("package_name", context.getPackageName());
            json.put("data_dir", context.getFilesDir().getAbsolutePath());
            return json.toString();
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }

    /**
     * ★ 获取 WebView 配置信息
     *
     * JS 调用: window.TestBridge.getWebConfig()
     */
    @JavascriptInterface
    public String getWebConfig() {
        Log.i(TAG, "[*] JS调用: getWebConfig()");
        SettingsManager sm = new SettingsManager(context);
        return sm.getConfigSummary();
    }

    /**
     * ★ Base64 编码 (辅助工具)
     *
     * JS 调用: window.TestBridge.base64Encode("hello")
     */
    @JavascriptInterface
    public String base64Encode(String input) {
        return Base64.encodeToString(input.getBytes(), Base64.NO_WRAP);
    }

    /**
     * ★ Base64 解码 (辅助工具)
     *
     * JS 调用: window.TestBridge.base64Decode("aGVsbG8=")
     */
    @JavascriptInterface
    public String base64Decode(String input) {
        return new String(Base64.decode(input, Base64.NO_WRAP));
    }

    /**
     * ★ 获取本地会话信息 (敏感信息泄露演示)
     *
     * 安全漏洞: 可以通过 JSBridge 获取用户的会话信息
     * 包括 Token、SessionID、API Key 等敏感数据
     *
     * XSS 攻击可以利用此接口窃取用户会话
     *
     * JS 调用: window.TestBridge.getSessionInfo()
     *
     * Frida hook:
     *   JsBridge.getSessionInfo.implementation = function() {
     *       var result = this.getSessionInfo();
     *       console.log("[*] 会话信息被获取: " + result);
     *       return result;
     *   };
     */
    @JavascriptInterface
    public String getSessionInfo() {
        Log.i(TAG, "[*] JS调用: getSessionInfo()");
        SessionManager sm = new SessionManager(context);
        if (sm.isLoggedIn()) {
            return sm.getSessionInfo();
        } else {
            return "{\"error\":\"未登录\"}";
        }
    }

    /**
     * ★ 获取指定 SharedPreferences 文件内容
     *
     * 安全漏洞: 可以读取任意 SharedPreferences
     *
     * JS 调用: window.TestBridge.getSharedPrefs("user_session")
     */
    @JavascriptInterface
    public String getSharedPrefs(String prefName) {
        Log.i(TAG, "[*] JS调用: getSharedPrefs(" + prefName + ")");
        try {
            android.content.SharedPreferences prefs =
                context.getSharedPreferences(prefName, Context.MODE_PRIVATE);
            java.util.Map<String, ?> all = prefs.getAll();
            org.json.JSONObject json = new org.json.JSONObject();
            for (java.util.Map.Entry<String, ?> entry : all.entrySet()) {
                json.put(entry.getKey(), String.valueOf(entry.getValue()));
            }
            return json.toString();
        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }
}
