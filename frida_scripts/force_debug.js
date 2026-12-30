/**
 * Frida 脚本: 强制开启 WebView 调试
 *
 * 使用方法:
 *   frida -U -f com.example.webviewdebug -l force_debug.js --no-pause
 *   或附加到已运行的进程:
 *   frida -U com.example.webviewdebug -l force_debug.js
 */

Java.perform(function() {
    console.log("[*] WebView Debug Force - 已加载");

    // 方法1: 直接调用 setWebContentsDebuggingEnabled
    var WebView = Java.use("android.webkit.WebView");
    WebView.setWebContentsDebuggingEnabled(true);
    console.log("[✅] WebView.setWebContentsDebuggingEnabled(true) 已执行");

    // 方法2: Hook MyApplication.setWebViewDebuggingEnabled 让它始终返回 true
    try {
        var MyApplication = Java.use("com.example.webviewdebug.MyApplication");
        MyApplication.setWebViewDebuggingEnabled.implementation = function(enabled) {
            console.log("[*] setWebViewDebuggingEnabled 被调用, 原始参数: " + enabled);
            // 强制开启
            this.setWebViewDebuggingEnabled(true);
            console.log("[✅] 已强制开启 WebView 调试");
        };
        console.log("[✅] MyApplication.setWebViewDebuggingEnabled 已 Hook");
    } catch(e) {
        console.log("[!] Hook MyApplication 失败: " + e);
    }

    // 方法3: Hook SettingsManager 的 isWebDebuggingEnabled 始终返回 true
    try {
        var SettingsManager = Java.use("com.example.webviewdebug.SettingsManager");
        SettingsManager.isWebDebuggingEnabled.implementation = function() {
            console.log("[*] isWebDebuggingEnabled 被调用, 强制返回 true");
            return true;
        };
        console.log("[✅] SettingsManager.isWebDebuggingEnabled 已 Hook");
    } catch(e) {
        console.log("[!] Hook SettingsManager 失败: " + e);
    }

    console.log("[*] 现在可以通过 chrome://inspect/#devices 连接 WebView");
});
