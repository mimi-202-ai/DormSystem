package com.example.dorm.ui.student;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.db.DBHelper;
import com.example.dorm.ui.common.BillListActivity;
import com.example.dorm.ui.common.ChangePwdActivity;
import com.example.dorm.ui.common.RepairListActivity;
import com.example.dorm.ui.login.LoginActivity;
import com.example.dorm.util.SessionManager;

public class StudentHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 0) {
            finish();
            return;
        }

        TextView tvInfo = findViewById(R.id.tvInfo);
        tvInfo.setText("欢迎，" + session.getName()
                + "\n角色：学生"
                + "\nuserId=" + session.getUserId());

        TextView tvDormInfo = findViewById(R.id.tvDormInfo);
        tvDormInfo.setText(loadDormInfo(session.getUserId()));

        Button btnRepairSubmit = findViewById(R.id.btnRepairSubmit);
        Button btnRepairList = findViewById(R.id.btnRepairList);
        Button btnTransferApply = findViewById(R.id.btnTransferApply);
        Button btnBillList = findViewById(R.id.btnBillList);
        Button btnChangePwd = findViewById(R.id.btnChangePwd);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnRepairSubmit.setOnClickListener(v ->
                startActivity(new Intent(this, RepairSubmitActivity.class)));
        btnRepairList.setOnClickListener(v ->
                startActivity(new Intent(this, RepairListActivity.class)));
        btnTransferApply.setOnClickListener(v ->
                startActivity(new Intent(this, TransferApplyActivity.class)));
        btnBillList.setOnClickListener(v ->
                startActivity(new Intent(this, BillListActivity.class)));
        btnChangePwd.setOnClickListener(v ->
                startActivity(new Intent(this, ChangePwdActivity.class)));
        btnLogout.setOnClickListener(v -> logout());
    }

    private String loadDormInfo(int studentId) {
        SQLiteDatabase db = DBHelper.getInstance(this).getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT b.building_name, r.room_no, ch.bed_no, ch.checkin_date " +
                            "FROM t_checkin ch " +
                            "JOIN t_room r ON r.room_id = ch.room_id " +
                            "JOIN t_building b ON b.building_id = r.building_id " +
                            "WHERE ch.student_id = ? AND ch.status = 1",
                    new String[]{String.valueOf(studentId)}
            );
            if (c.moveToFirst()) {
                return "住宿信息：" + c.getString(0) + "-" + c.getString(1)
                        + " " + c.getInt(2) + "号床\n入住日期：" + c.getString(3);
            }
        } catch (Exception ignored) {
        } finally {
            if (c != null) c.close();
        }
        return "住宿信息：暂未分配床位";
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