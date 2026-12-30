/**
 * Frida 脚本: Hook JsBridge 所有方法
 *
 * 拦截所有 JS -> Native 的调用, 记录参数和返回值
 *
 * 使用方法:
 *   frida -U com.example.webviewdebug -l hook_jsbridge.js
 */

Java.perform(function() {
    console.log("[*] JsBridge Hook - 已加载");

    var JsBridge = Java.use("com.example.webviewdebug.JsBridge");

    // Hook getUserInfo() 无参版本
    JsBridge.getUserInfo.overload().implementation = function() {
        console.log("\n[📞] JS调用: getUserInfo()");
        var result = this.getUserInfo();
        console.log("[📤] 返回: " + result);
        return result;
    };

    // Hook getUserInfo(String) 有参版本
    JsBridge.getUserInfo.overload("java.lang.String").implementation = function(userId) {
        console.log("\n[📞] JS调用: getUserInfo(userId=" + userId + ")");
        var result = this.getUserInfo(userId);
        console.log("[📤] 返回: " + result);
        return result;
    };

    // Hook pay()
    JsBridge.pay.implementation = function(jsonStr) {
        console.log("\n[💰] JS调用: pay(" + jsonStr + ")");

        // 可选: 篡改金额
        try {
            var obj = JSON.parse(jsonStr);
            console.log("[*] 原始金额: " + obj.amount);
            // 取消下面的注释来篡改金额:
            // obj.amount = "0.01";
            // jsonStr = JSON.stringify(obj);
            // console.log("[*] 篡改金额: " + obj.amount);
        } catch(e) {}

        var result = this.pay(jsonStr);
        console.log("[📤] 返回: " + result);
        return result;
    };

    // Hook readFile()
    JsBridge.readFile.implementation = function(path) {
        console.log("\n[📁] JS调用: readFile(" + path + ")");
        var result = this.readFile(path);
        console.log("[📤] 返回: " + result.substring(0, 200) + (result.length > 200 ? "..." : ""));
        return result;
    };

    // Hook getDeviceInfo()
    JsBridge.getDeviceInfo.implementation = function() {
        console.log("\n[📱] JS调用: getDeviceInfo()");
        var result = this.getDeviceInfo();
        console.log("[📤] 返回: " + result);
        return result;
    };

    console.log("[✅] JsBridge 所有方法已 Hook");
    console.log("[*] 在 APP 中操作 JSBridge 接口查看日志");
});
