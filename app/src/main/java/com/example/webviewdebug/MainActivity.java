package com.example.webviewdebug;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 主界面 Activity
 */
public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        // 更新用户信息
        updateUserInfo();
        updateDebugStatus();

        // 查看会话信息
        findViewById(R.id.btnSessionInfo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSessionInfo();
            }
        });

        // 退出登录
        findViewById(R.id.btnLogout).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sessionManager.logout();
                Toast.makeText(MainActivity.this, "已退出登录", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        // XSS 测试
        findViewById(R.id.btnXssTest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("xss_test.html"); }
        });

        // JSBridge 测试
        findViewById(R.id.btnJsBridgeTest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("jsbridge_test.html"); }
        });

        // 支付篡改测试
        findViewById(R.id.btnPaymentTest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("payment_test.html"); }
        });

        // 越权访问测试
        findViewById(R.id.btnAuthTest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("auth_test.html"); }
        });

        // 文件读取测试
        findViewById(R.id.btnFileTest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("file_test.html"); }
        });

        // URL 跳转测试
        findViewById(R.id.btnRedirectTest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("redirect_test.html"); }
        });

        // 远程 URL (弹出输入框)
        findViewById(R.id.btnRemoteUrl).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final android.widget.EditText input = new android.widget.EditText(MainActivity.this);
                input.setText("https://www.example.com");
                input.setSelectAllOnFocus(true);
                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                    .setTitle("输入远程 URL")
                    .setView(input)
                    .setPositiveButton("加载", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            String url = input.getText().toString().trim();
                            if (!url.isEmpty()) {
                                openWebView(url);
                            }
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
            }
        });

        // 漏洞测试大全
        findViewById(R.id.btnVulnGuide).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("vulnerability_guide.html"); }
        });

        // 完整教程
        findViewById(R.id.btnGuide).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { openWebView("webview_debug_guide.html"); }
        });

        // 安全设置
        findViewById(R.id.btnSettings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUserInfo();
        updateDebugStatus();
    }

    private void updateUserInfo() {
        TextView tvUser = findViewById(R.id.tvUserInfo);
        TextView tvSession = findViewById(R.id.tvSessionInfo);

        if (sessionManager.isLoggedIn()) {
            String username = sessionManager.getUsername();
            String token = sessionManager.getToken();
            tvUser.setText("👤 用户: " + username);
            tvSession.setText("Token: " + token.substring(0, Math.min(16, token.length())) + "...");
        } else {
            tvUser.setText("👤 未登录");
            tvSession.setText("无会话信息");
        }
    }

    private void updateDebugStatus() {
        TextView tvStatus = findViewById(R.id.tvDebugStatus);
        boolean debug = MyApplication.isWebViewDebuggingEnabled();
        if (debug) {
            tvStatus.setText("🔍 调试状态: ✅ 已开启\n可通过 chrome://inspect/#devices 连接WebView");
        } else {
            tvStatus.setText("🔍 调试状态: ❌ 已关闭\n前往 [安全设置] 开启, 或使用Frida强制开启");
        }
    }

    /**
     * 显示所有本地存储的会话信息
     */
    private void showSessionInfo() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        String info = sessionManager.getSessionInfo();

        // 美化输出
        StringBuilder sb = new StringBuilder();
        sb.append("=== 本地会话信息 ===\n\n");
        sb.append("这些信息存储在 SharedPreferences 和 Cookie 中\n");
        sb.append("XSS 攻击可以读取以下所有数据:\n\n");

        try {
            org.json.JSONObject json = new org.json.JSONObject(info);
            sb.append("用户名: ").append(json.getString("username")).append("\n");
            sb.append("用户ID: ").append(json.getString("user_id")).append("\n");
            sb.append("Token: ").append(json.getString("token")).append("\n");
            sb.append("SessionID: ").append(json.getString("session_id")).append("\n");
            sb.append("邮箱: ").append(json.getString("email")).append("\n");
            sb.append("手机: ").append(json.getString("phone")).append("\n");
            sb.append("角色: ").append(json.getString("role")).append("\n");
            sb.append("API Key: ").append(json.getString("api_key")).append("\n");
            sb.append("内部Token: ").append(json.getString("internal_token")).append("\n");
        } catch (Exception e) {
            sb.append(info);
        }

        sb.append("\n--- 漏洞说明 ---\n");
        sb.append("如果存在 XSS 漏洞，攻击者可以用:\n");
        sb.append("document.cookie 获取 Cookie\n");
        sb.append("JSBridge 获取 SharedPreferences 数据\n");
        sb.append("然后将数据发送到攻击者服务器");

        new AlertDialog.Builder(this)
            .setTitle("🔑 本地会话信息")
            .setMessage(sb.toString())
            .setPositiveButton("关闭", null)
            .show();
    }

    private void openWebView(String url) {
        Intent intent = new Intent(this, WebViewActivity.class);
        intent.putExtra("url", url);
        startActivity(intent);
    }
}
