package com.example.dorm.ui.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.model.Building;
import com.example.dorm.model.Room;
import com.example.dorm.service.RoomService;
import com.example.dorm.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class RoomEditActivity extends AppCompatActivity {

    private int roomId = -1;
    private RoomService service;
    private List<Building> buildings = new ArrayList<>();
    private Spinner spBuilding, spStatus;
    private EditText etRoomNo, etCapacity;
    private TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_edit);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 2) {
            finish();
            return;
        }

        roomId = getIntent().getIntExtra("room_id", -1);
        service = new RoomService(this);

        tvTitle = findViewById(R.id.tvTitle);
        spBuilding = findViewById(R.id.spBuilding);
        spStatus = findViewById(R.id.spStatus);
        etRoomNo = findViewById(R.id.etRoomNo);
        etCapacity = findViewById(R.id.etCapacity);
        Button btnSave = findViewById(R.id.btnSave);

        buildings = service.listBuildings();
        List<String> buildingNames = new ArrayList<>();
        for (Building b : buildings) buildingNames.add(b.buildingName);
        spBuilding.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, buildingNames));

        spStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"正常", "停用"}));

        if (roomId > 0) {
            tvTitle.setText("编辑房间");
            Room room = service.findRoomById(roomId);
            if (room == null) {
                finish();
                return;
            }
            for (int i = 0; i < buildings.size(); i++) {
                if (buildings.get(i).buildingId == room.buildingId) {
                    spBuilding.setSelection(i);
                    break;
                }
            }
            etRoomNo.setText(room.roomNo);
            etCapacity.setText(String.valueOf(room.capacity));
            spStatus.setSelection(room.status == 1 ? 0 : 1);
        } else {
            tvTitle.setText("新增房间");
            etCapacity.setText("4");
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        if (buildings.isEmpty()) {
            Toast.makeText(this, "没有楼栋数据", Toast.LENGTH_SHORT).show();
            return;
        }
        int buildingId = buildings.get(spBuilding.getSelectedItemPosition()).buildingId;
        String roomNo = etRoomNo.getText().toString().trim();
        int capacity;
        try {
            capacity = Integer.parseInt(etCapacity.getText().toString().trim());
        } catch (Exception e) {
            Toast.makeText(this, "容量必须是数字", Toast.LENGTH_SHORT).show();
            return;
        }
        int status = spStatus.getSelectedItemPosition() == 0 ? 1 : 0;

        long r = service.saveRoom(roomId, buildingId, roomNo, capacity, status);
        if (r > 0) {
            Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
            finish();
        } else if (r == -2) {
            Toast.makeText(this, "容量不能小于已住人数", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "保存失败：房号重复或数据不合规", Toast.LENGTH_LONG).show();
        }
    }
}