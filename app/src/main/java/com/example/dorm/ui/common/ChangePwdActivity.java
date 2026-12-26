package com.example.dorm.ui.common;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.service.AccountService;
import com.example.dorm.util.SessionManager;

public class ChangePwdActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_pwd);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin()) {
            finish();
            return;
        }

        EditText etOld = findViewById(R.id.etOldPwd);
        EditText etNew = findViewById(R.id.etNewPwd);
        EditText etConfirm = findViewById(R.id.etConfirmPwd);
        Button btnSave = findViewById(R.id.btnSave);

        AccountService service = new AccountService(this);

        btnSave.setOnClickListener(v -> {
            String oldPwd = etOld.getText().toString();
            String newPwd = etNew.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (oldPwd.isEmpty() || newPwd.isEmpty()) {
                Toast.makeText(this, "请输入旧密码和新密码", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPwd.length() < 6) {
                Toast.makeText(this, "新密码不少于6位", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newPwd.equals(confirm)) {
                Toast.makeText(this, "两次新密码不一致", Toast.LENGTH_SHORT).show();
                return;
            }

            int r = service.changePwd(session.getUserId(), oldPwd, newPwd);
            if (r > 0) {
                Toast.makeText(this, "密码修改成功，请重新登录", Toast.LENGTH_SHORT).show();
                session.clear();
                finish();
            } else if (r == -2) {
                Toast.makeText(this, "旧密码错误", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "修改失败", Toast.LENGTH_SHORT).show();
            }
        });
    }
}