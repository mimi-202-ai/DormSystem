package com.example.dorm.ui.common;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.RepairOrder;
import com.example.dorm.service.RepairService;
import com.example.dorm.ui.adapter.RepairAdapter;
import com.example.dorm.util.SessionManager;

import java.util.List;

public class RepairListActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private TextView tvEmpty;
    private RepairAdapter adapter;
    private RepairService service;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_list);

        session = new SessionManager(this);
        if (!session.isLogin()) {
            finish();
            return;
        }

        rvList = findViewById(R.id.rvList);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvList.setLayoutManager(new LinearLayoutManager(this));
        service = new RepairService(this);

        adapter = new RepairAdapter(new java.util.ArrayList<>(), order -> {
            Intent intent = new Intent(this, RepairDetailActivity.class);
            intent.putExtra("repair_id", order.repairId);
            startActivity(intent);
        });
        rvList.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        List<RepairOrder> list;
        if (session.getRole() == 0) {
            list = service.listByStudent(session.getUserId());
        } else if (session.getRole() == 1) {
            list = session.getBuildingId() > 0
                    ? service.listByBuilding(session.getBuildingId())
                    : service.listAll();
        } else {
            list = service.listAll();
        }
        adapter = new RepairAdapter(list, order -> {
            Intent intent = new Intent(this, RepairDetailActivity.class);
            intent.putExtra("repair_id", order.repairId);
            startActivity(intent);
        });
        rvList.setAdapter(adapter);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}