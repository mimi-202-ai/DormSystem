package com.example.dorm.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.model.User;
import com.example.dorm.service.AccountService;
import com.example.dorm.ui.admin.AdminHomeActivity;
import com.example.dorm.ui.manager.ManagerHomeActivity;
import com.example.dorm.ui.student.StudentHomeActivity;
import com.example.dorm.util.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private EditText etAccount, etPassword;
    private SessionManager sessionManager;
    private AccountService accountService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etAccount = findViewById(R.id.etAccount);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        sessionManager = new SessionManager(this);
        accountService = new AccountService(this);

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String account = etAccount.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(account) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请输入账号和密码", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = accountService.login(account, password);
        if (user == null) {
            Toast.makeText(this, "账号或密码错误，或账号已停用", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.save(user.userId, user.role, user.name, user.buildingId, user.roomId);

        Intent intent;
        if (user.role == 0) {
            intent = new Intent(this, StudentHomeActivity.class);
        } else if (user.role == 1) {
            intent = new Intent(this, ManagerHomeActivity.class);
        } else {
            intent = new Intent(this, AdminHomeActivity.class);
        }
        intent.putExtra("user_id", user.userId);
        intent.putExtra("role", user.role);
        intent.putExtra("name", user.name);

        startActivity(intent);
        finish();
    }
}