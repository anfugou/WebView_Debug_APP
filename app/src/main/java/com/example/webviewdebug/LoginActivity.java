package com.example.webviewdebug;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 登录页面
 *
 * 任意用户名 + 密码 123456 即可登录
 * 登录后会生成本地会话信息（Cookie、Token、Session 等）
 * 用于演示 XSS 窃取本地会话的漏洞
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private TextView tvError;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        // 如果已登录，直接跳转到主页
        if (sessionManager.isLoggedIn()) {
            goToMain();
            return;
        }

        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvError = findViewById(R.id.tvError);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 验证
        if (username.isEmpty()) {
            tvError.setText("请输入用户名");
            return;
        }

        if (password.isEmpty()) {
            tvError.setText("请输入密码");
            return;
        }

        // 验证密码 (漏洞演示：硬编码密码)
        if (!"123456".equals(password)) {
            tvError.setText("密码错误！提示：正确密码是 123456");
            return;
        }

        // 登录成功 - 创建会话
        sessionManager.login(username);

        Toast.makeText(this, "✅ 登录成功！\n会话信息已存储到本地", Toast.LENGTH_LONG).show();

        goToMain();
    }

    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
