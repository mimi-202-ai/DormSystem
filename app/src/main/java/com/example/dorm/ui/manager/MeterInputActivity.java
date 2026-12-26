package com.example.dorm.ui.manager;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.model.Room;
import com.example.dorm.model.UtilityBill;
import com.example.dorm.service.UtilityService;
import com.example.dorm.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MeterInputActivity extends AppCompatActivity {

    private UtilityService service;
    private List<Room> rooms = new ArrayList<>();
    private Spinner spRoom;
    private EditText etMonth, etWater, etElec;
    private TextView tvLast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meter_input);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 1) {
            finish();
            return;
        }

        service = new UtilityService(this);
        spRoom = findViewById(R.id.spRoom);
        etMonth = findViewById(R.id.etMonth);
        etWater = findViewById(R.id.etWater);
        etElec = findViewById(R.id.etElec);
        tvLast = findViewById(R.id.tvLast);
        Button btnGenerate = findViewById(R.id.btnGenerate);

        etMonth.setText(new SimpleDateFormat("yyyy-MM", Locale.CHINA).format(new Date()));

        rooms = service.listMeterRooms(session.getBuildingId());
        List<String> labels = new ArrayList<>();
        for (Room r : rooms) labels.add(r.fullName() + "（住" + r.occupied + "）");
        spRoom.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, labels));

        spRoom.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent,
                                       android.view.View view, int position, long id) {
                showLastReading();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });

        showLastReading();

        btnGenerate.setOnClickListener(v -> generate());
    }

    private void showLastReading() {
        if (rooms.isEmpty()) {
            tvLast.setText("本楼暂无在住房间");
            return;
        }
        int pos = spRoom.getSelectedItemPosition();
        if (pos < 0 || pos >= rooms.size()) return;

        Room room = rooms.get(pos);
        String month = etMonth.getText().toString().trim();
        UtilityBill latest = service.getLatestBill(room.roomId,
                month.matches("\\d{4}-\\d{2}") ? month : null);
        if (latest == null) {
            tvLast.setText("上月止数：水 0  电 0");
        } else {
            tvLast.setText(String.format(Locale.CHINA,
                    "上月止数（%s）：水 %.2f  电 %.2f",
                    latest.month, latest.waterCurr, latest.elecCurr));
        }
    }

    private void generate() {
        if (rooms.isEmpty()) {
            Toast.makeText(this, "没有可抄表的房间", Toast.LENGTH_SHORT).show();
            return;
        }
        int pos = spRoom.getSelectedItemPosition();
        if (pos < 0) return;

        String month = etMonth.getText().toString().trim();
        double water, elec;
        try {
            water = Double.parseDouble(etWater.getText().toString().trim());
            elec = Double.parseDouble(etElec.getText().toString().trim());
        } catch (Exception e) {
            Toast.makeText(this, "请输入正确的读数", Toast.LENGTH_SHORT).show();
            return;
        }

        long r = service.generateBill(rooms.get(pos).roomId, month, water, elec);
        if (r > 0) {
            Toast.makeText(this, "账单生成成功", Toast.LENGTH_SHORT).show();
            showLastReading();
        } else if (r == -2) {
            Toast.makeText(this, "该房间无在住学生", Toast.LENGTH_SHORT).show();
        } else if (r == -3) {
            Toast.makeText(this, "该房间本月已出账", Toast.LENGTH_SHORT).show();
        } else if (r == -4) {
            Toast.makeText(this, "本月读数不能小于上月止数", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "生成失败，请检查月份格式 yyyy-MM", Toast.LENGTH_LONG).show();
        }
    }
}