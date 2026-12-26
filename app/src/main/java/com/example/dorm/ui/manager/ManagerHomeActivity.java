package com.example.dorm.ui.manager;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.ui.common.BillListActivity;
import com.example.dorm.ui.common.ChangePwdActivity;
import com.example.dorm.ui.common.RepairListActivity;
import com.example.dorm.ui.common.TransferAuditActivity;
import com.example.dorm.ui.login.LoginActivity;
import com.example.dorm.util.SessionManager;

public class ManagerHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_home);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 1) {
            finish();
            return;
        }

        TextView tvInfo = findViewById(R.id.tvInfo);
        tvInfo.setText("欢迎，" + session.getName()
                + "\n角色：宿管员"
                + "\nuserId=" + session.getUserId()
                + "\nbuildingId=" + session.getBuildingId());

        Button btnRepairList = findViewById(R.id.btnRepairList);
        Button btnTransferAudit = findViewById(R.id.btnTransferAudit);
        Button btnMeterInput = findViewById(R.id.btnMeterInput);
        Button btnBillList = findViewById(R.id.btnBillList);
        Button btnChangePwd = findViewById(R.id.btnChangePwd);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnRepairList.setOnClickListener(v ->
                startActivity(new Intent(this, RepairListActivity.class)));
        btnTransferAudit.setOnClickListener(v ->
                startActivity(new Intent(this, TransferAuditActivity.class)));
        btnMeterInput.setOnClickListener(v ->
                startActivity(new Intent(this, MeterInputActivity.class)));
        btnBillList.setOnClickListener(v ->
                startActivity(new Intent(this, BillListActivity.class)));
        btnChangePwd.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePwdActivity.class)));
        btnLogout.setOnClickListener(v -> logout());
    }

    private void logout() {
        new SessionManager(this).clear();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        } else if (item.getItemId() == R.id.action_refresh) {
            Toast.makeText(this, "已刷新", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}