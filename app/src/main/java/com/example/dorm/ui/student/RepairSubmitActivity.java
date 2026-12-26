package com.example.dorm.ui.student;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.service.RepairService;
import com.example.dorm.util.SessionManager;

public class RepairSubmitActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_submit);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 0) {
            finish();
            return;
        }

        Spinner spItem = findViewById(R.id.spItem);
        EditText etDesc = findViewById(R.id.etDesc);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        String[] items = {"水电", "门窗", "桌椅", "网络", "其他"};
        spItem.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, items));

        RepairService service = new RepairService(this);

        btnSubmit.setOnClickListener(v -> {
            String item = spItem.getSelectedItem().toString();
            String desc = etDesc.getText().toString().trim();

            if (desc.length() < 10 || desc.length() > 200) {
                Toast.makeText(this, "故障描述需10~200字", Toast.LENGTH_SHORT).show();
                return;
            }
            if (session.getRoomId() <= 0) {
                Toast.makeText(this, "当前账号未分配房间，无法报修", Toast.LENGTH_SHORT).show();
                return;
            }

            long id = service.submit(session.getUserId(), session.getRoomId(), item, desc);
            if (id > 0) {
                Toast.makeText(this, "提交成功", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "提交失败：同房间同项目已有在途工单或数据不合规", Toast.LENGTH_LONG).show();
            }
        });
    }
}