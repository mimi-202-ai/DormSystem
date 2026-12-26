package com.example.dorm.ui.student;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.dao.TransferDao;
import com.example.dorm.service.TransferService;
import com.example.dorm.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class TransferApplyActivity extends AppCompatActivity {

    private final List<TransferDao.RoomOption> roomOptions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_apply);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 0) {
            finish();
            return;
        }

        TextView tvCurrent = findViewById(R.id.tvCurrent);
        Spinner spRoom = findViewById(R.id.spRoom);
        EditText etReason = findViewById(R.id.etReason);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        int currentRoomId = session.getRoomId();
        tvCurrent.setText("当前房间ID：" + currentRoomId);

        TransferService service = new TransferService(this);
        roomOptions.addAll(service.getAvailableRooms(session.getUserId(), currentRoomId));

        List<String> labels = new ArrayList<>();
        for (TransferDao.RoomOption opt : roomOptions) {
            labels.add(opt.label);
        }
        spRoom.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, labels));

        btnSubmit.setOnClickListener(v -> {
            if (currentRoomId <= 0) {
                Toast.makeText(this, "当前账号未分配房间，无法调宿", Toast.LENGTH_SHORT).show();
                return;
            }
            if (roomOptions.isEmpty()) {
                Toast.makeText(this, "没有可选的目标房间", Toast.LENGTH_SHORT).show();
                return;
            }
            int pos = spRoom.getSelectedItemPosition();
            if (pos < 0 || pos >= roomOptions.size()) return;

            int toRoomId = roomOptions.get(pos).roomId;
            String reason = etReason.getText().toString().trim();
            if (reason.length() < 5 || reason.length() > 200) {
                Toast.makeText(this, "调宿原因需5~200字", Toast.LENGTH_SHORT).show();
                return;
            }

            long id = service.apply(session.getUserId(), currentRoomId, toRoomId, reason);
            if (id > 0) {
                Toast.makeText(this, "申请已提交", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "提交失败：可能已有待审批申请", Toast.LENGTH_LONG).show();
            }
        });
    }
}