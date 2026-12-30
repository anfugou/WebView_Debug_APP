# WebView 安全测试 APP

一个用于学习和演示 WebView 安全漏洞的 Android 应用。

## 核心功能

### 1. WebView 调试开关
- APP 内 **"安全设置"** 可手动开启/关闭 WebView 远程调试
- 开启后通过 `chrome://inspect/#devices` 连接调试
- 支持 **Frida 强制开启** 调试（即使 APP 内关闭）

### 2. 漏洞演示
| 测试页面 | 演示漏洞 |
|---------|---------|
| XSS 测试 | 反射型/存储型/DOM型 XSS, eval 执行 |
| JSBridge 测试 | 敏感信息泄露, 设备信息获取 |
| 支付篡改 | 前端控制金额, 服务端未校验 |
| 越权访问 | 水平/垂直越权, 用户枚举 |
| 文件读取 | 任意文件读取 (应用私有目录) |
| URL 跳转 | 开放重定向, 协议跳转 |

### 3. Frida 支持
所有关键方法都有清晰的命名, 方便 Frida Hook。

## 项目结构

```
WebViewDebugApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/webviewdebug/
│   │   │   ├── MyApplication.java      ← Application 类, 管理调试开关
│   │   │   ├── MainActivity.java       ← 主界面
│   │   │   ├── WebViewActivity.java    ← WebView 页面
│   │   │   ├── SettingsActivity.java   ← 安全设置
│   │   │   ├── SettingsManager.java    ← 配置管理
│   │   │   └── JsBridge.java           ← JSBridge 接口
│   │   ├── assets/                     ← HTML 测试页面
│   │   ├── res/layout/                 ← 布局文件
│   │   ├── res/xml/                    ← 网络安全配置
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── frida_scripts/                      ← Frida 脚本示例
│   ├── force_debug.js                  ← 强制开启调试
│   ├── hook_jsbridge.js                ← Hook JSBridge
│   └── enable_all.js                   ← 强制开启所有配置
├── build.gradle
├── settings.gradle
└── README.md
```

## 编译运行

### 方法1: Android Studio
1. 打开 Android Studio
2. File → Open → 选择 `WebViewDebugApp` 目录
3. 等待 Gradle 同步完成
4. 连接手机, 点击 Run

### 方法2: 命令行
```bash
cd WebViewDebugApp
./gradlew assembleDebug
# APK 输出: app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/debug/app-debug.apk
```

## WebView 调试使用

### 方式1: APP 内开关
1. 打开 APP → 点击 **"安全设置 (调试开关)"**
2. 开启 **"开启 WebView 调试"**
3. 返回主页, 进入任意测试页面
4. 电脑 Chrome 访问 `chrome://inspect/#devices`
5. 点击对应 WebView 的 "inspect" 按钮

### 方式2: Frida 强制开启
```bash
# 启动 APP 并附加 Frida
frida -U -f com.example.webviewdebug -l frida_scripts/force_debug.js --no-pause

# 或附加到已运行的进程
frida -U com.example.webviewdebug -l frida_scripts/force_debug.js
```

### 方式3: Frida 开启所有危险配置
```bash
frida -U com.example.webviewdebug -l frida_scripts/enable_all.js
```

## Frida 脚本说明

### force_debug.js
强制开启 WebView 远程调试, 即使 APP 设置中关闭了调试。

### hook_jsbridge.js
拦截所有 JSBridge 调用, 记录:
- JS → Native 的方法调用
- 传入的参数
- 返回的数据

### enable_all.js
强制开启所有 WebView 危险配置:
- JavaScript 执行
- 文件访问
- Universal 文件访问
- 混合内容
- 远程调试

## 安全测试要点

### JSBridge 安全
```javascript
// 查看暴露的接口
Object.keys(window.TestBridge);

// 获取用户信息 (泄露密码/token)
window.TestBridge.getUserInfo();

// 越权查询
window.TestBridge.getUserInfo("10087");

// 读取私有文件
window.TestBridge.readFile("/data/data/com.example.webviewdebug/shared_prefs/webview_settings.xml");
```

### 支付篡改
```javascript
// 篡改金额
window.TestBridge.pay('{"orderId":"001","amount":"0.01","productId":"PROD_001"}');
```

### XSS 测试
```
// 反射型
在输入框输入: <img src=x onerror=alert(1)>

// DOM型
URL后加: #payload=<script>alert(1)</script>

// 存储型
在评论框输入: <img src=x onerror="alert(document.cookie)">
```

## 关键 Hook 点

| 类名 | 方法 | 说明 |
|-----|------|-----|
| MyApplication | setWebViewDebuggingEnabled(boolean) | 调试开关 |
| WebViewActivity | applySettings(WebSettings) | 配置入口 |
| WebViewActivity | enableDebugMode() | 开启调试 |
| WebViewActivity | getWebView() | 获取 WebView 实例 |
| JsBridge | getUserInfo() | 用户信息 |
| JsBridge | pay(String) | 支付接口 |
| JsBridge | readFile(String) | 文件读取 |
| SettingsManager | isWebDebuggingEnabled() | 查询调试状态 |

## 注意事项

⚠️ **仅用于安全学习和测试**
- 不要部署到生产环境
- 不要连接真实后端服务
- 不要存储真实用户数据

## 学习路径

1. 编译运行 APP, 熟悉各测试页面
2. 通过 APP 内设置开启 WebView 调试
3. 使用 Chrome DevTools 连接 WebView
4. 在 Console 中测试 JSBridge 接口
5. 使用 Frida Hook 强制开启调试
6. 理解每个漏洞的原理和修复方法
