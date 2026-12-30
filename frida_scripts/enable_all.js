/**
 * Frida 脚本: 强制开启所有 WebView 危险配置
 *
 * 使用方法:
 *   frida -U com.example.webviewdebug -l enable_all.js
 */

Java.perform(function() {
    console.log("[*] 强制开启所有 WebView 配置 - 已加载");

    // 1. 开启调试
    var WebView = Java.use("android.webkit.WebView");
    WebView.setWebContentsDebuggingEnabled(true);
    console.log("[✅] WebView 调试已开启");

    // 2. Hook WebViewActivity.applySettings 强制开启所有配置
    try {
        var WebViewActivity = Java.use("com.example.webviewdebug.WebViewActivity");

        // 直接调用 enableDebugMode
        Java.choose("com.example.webviewdebug.WebViewActivity", {
            onMatch: function(instance) {
                console.log("[*] 找到 WebViewActivity 实例");
                instance.enableDebugMode();
                console.log("[✅] enableDebugMode() 已调用");

                // 获取 WebView 并修改配置
                var wv = instance.getWebView();
                if (wv) {
                    var settings = wv.getSettings();
                    settings.setJavaScriptEnabled(true);
                    settings.setDomStorageEnabled(true);
                    settings.setAllowFileAccess(true);
                    settings.setAllowUniversalAccessFromFileURLs(true);
                    settings.setMixedContentMode(0); // MIXED_CONTENT_ALWAYS_ALLOW
                    console.log("[✅] WebView 所有危险配置已开启");
                }
            },
            onComplete: function() {
                console.log("[*] 搜索完成");
            }
        });
    } catch(e) {
        console.log("[!] 操作 WebViewActivity 失败: " + e);
    }

    // 3. Hook WebSettings 的各个方法, 让它们始终返回"开启"状态
    var WebSettings = Java.use("android.webkit.WebSettings");

    WebSettings.setJavaScriptEnabled.implementation = function(flag) {
        console.log("[*] setJavaScriptEnabled(" + flag + ") -> 强制 true");
        this.setJavaScriptEnabled(true);
    };

    WebSettings.setAllowFileAccess.implementation = function(flag) {
        console.log("[*] setAllowFileAccess(" + flag + ") -> 强制 true");
        this.setAllowFileAccess(true);
    };

    WebSettings.setAllowUniversalAccessFromFileURLs.implementation = function(flag) {
        console.log("[*] setAllowUniversalAccessFromFileURLs(" + flag + ") -> 强制 true");
        this.setAllowUniversalAccessFromFileURLs(true);
    };

    console.log("[✅] 所有 Hook 已就绪");
});
