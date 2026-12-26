package com.example.dorm.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.Room;
import com.example.dorm.service.RoomService;
import com.example.dorm.ui.adapter.RoomAdapter;
import com.example.dorm.util.SessionManager;

import java.util.List;

public class RoomListActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private RoomService service;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        SessionManager session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() != 2) {
            finish();
            return;
        }

        service = new RoomService(this);
        rvList = findViewById(R.id.rvList);
        rvList.setLayoutManager(new LinearLayoutManager(this));

        Button btnAdd = findViewById(R.id.btnAddRoom);
        btnAdd.setOnClickListener(v ->
                startActivity(new Intent(this, RoomEditActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        List<Room> rooms = service.listAllRooms();
        rvList.setAdapter(new RoomAdapter(rooms, room -> {
            Intent intent = new Intent(this, RoomEditActivity.class);
            intent.putExtra("room_id", room.roomId);
            startActivity(intent);
        }));
    }
}