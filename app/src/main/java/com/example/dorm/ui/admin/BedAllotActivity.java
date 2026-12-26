package com.example.dorm.ui.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.dao.RoomDao;
import com.example.dorm.model.CheckinRecord;
import com.example.dorm.model.Room;
import com.example.dorm.service.RoomService;
import com.example.dorm.ui.adapter.CheckinAdapter;
import com.example.dorm.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class BedAllotActivity extends AppCompatActivity {

    private RoomService service;
    private final List<RoomDao.StudentOption> maleStudents = new ArrayList<>();
    private final List<RoomDao.StudentOption> femaleStudents = new ArrayList<>();
    private final List<Room> maleRooms = new ArrayList<>();
    private final List<Room> femaleRooms = new ArrayList<>();

    private Spinner spMaleStudent, spMaleRoom, spFemaleStudent, spFemaleRoom;
    private RecyclerView rvCheckin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bed_allot);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 2) {
            finish();
            return;
        }

        service = new RoomService(this);
        spMaleStudent = findViewById(R.id.spMaleStudent);
        spMaleRoom = findViewById(R.id.spMaleRoom);
        spFemaleStudent = findViewById(R.id.spFemaleStudent);
        spFemaleRoom = findViewById(R.id.spFemaleRoom);
        rvCheckin = findViewById(R.id.rvCheckin);
        rvCheckin.setLayoutManager(new LinearLayoutManager(this));

        Button btnMale = findViewById(R.id.btnAllotMale);
        Button btnFemale = findViewById(R.id.btnAllotFemale);

        btnMale.setOnClickListener(v -> allot(true));
        btnFemale.setOnClickListener(v -> allot(false));

        loadOptions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCheckins();
    }

    private void loadOptions() {
        maleStudents.clear();
        femaleStudents.clear();
        maleStudents.addAll(service.listUnassignedStudents(0));
        femaleStudents.addAll(service.listUnassignedStudents(1));

        maleRooms.clear();
        femaleRooms.clear();
        maleRooms.addAll(service.listAvailableRooms(0));
        femaleRooms.addAll(service.listAvailableRooms(1));

        spMaleStudent.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, maleStudents));
        spFemaleStudent.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, femaleStudents));

        spMaleRoom.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, roomLabels(maleRooms)));
        spFemaleRoom.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, roomLabels(femaleRooms)));
    }

    private List<String> roomLabels(List<Room> rooms) {
        List<String> labels = new ArrayList<>();
        for (Room r : rooms) {
            labels.add(r.fullName() + "（空" + (r.capacity - r.occupied) + "）");
        }
        return labels;
    }

    private void allot(boolean male) {
        List<RoomDao.StudentOption> students = male ? maleStudents : femaleStudents;
        List<Room> rooms = male ? maleRooms : femaleRooms;
        Spinner spStu = male ? spMaleStudent : spFemaleStudent;
        Spinner spRoom = male ? spMaleRoom : spFemaleRoom;

        if (students.isEmpty() || rooms.isEmpty()) {
            Toast.makeText(this, "没有可选学生或可选房间", Toast.LENGTH_SHORT).show();
            return;
        }
        int stuPos = spStu.getSelectedItemPosition();
        int roomPos = spRoom.getSelectedItemPosition();
        if (stuPos < 0 || roomPos < 0) return;

        int studentId = students.get(stuPos).userId;
        int roomId = rooms.get(roomPos).roomId;
        int r = service.allotBed(studentId, roomId);

        if (r > 0) {
            Toast.makeText(this, "分配成功", Toast.LENGTH_SHORT).show();
            loadOptions();
            loadCheckins();
        } else {
            Toast.makeText(this, "分配失败，返回码：" + r, Toast.LENGTH_LONG).show();
        }
    }

    private void loadCheckins() {
        List<CheckinRecord> list = service.listActiveCheckins();
        rvCheckin.setAdapter(new CheckinAdapter(list, record ->
                new AlertDialog.Builder(this)
                        .setTitle("退宿确认")
                        .setMessage(record.studentName + " "
                                + record.buildingName + "-" + record.roomNo + " " + record.bedNo + "号床")
                        .setPositiveButton("退宿", (d, w) -> {
                            int r = service.releaseBed(record.studentId);
                            Toast.makeText(this, r > 0 ? "已退宿" : "退宿失败", Toast.LENGTH_SHORT).show();
                            loadOptions();
                            loadCheckins();
                        })
                        .setNegativeButton("取消", null)
                        .show()));
    }
}