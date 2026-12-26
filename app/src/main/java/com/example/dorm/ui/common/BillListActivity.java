package com.example.dorm.ui.common;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.UtilityBill;
import com.example.dorm.service.UtilityService;
import com.example.dorm.ui.adapter.BillAdapter;
import com.example.dorm.util.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BillListActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private TextView tvEmpty;
    private UtilityService service;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        session = new SessionManager(this);
        if (!session.isLogin()) {
            finish();
            return;
        }

        service = new UtilityService(this);
        rvList = findViewById(R.id.rvList);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvList.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        List<UtilityBill> list;
        if (session.getRole() == 0) {
            list = session.getRoomId() > 0
                    ? service.listByRoom(session.getRoomId())
                    : new ArrayList<>();
        } else if (session.getRole() == 1) {
            list = service.listByBuilding(session.getBuildingId());
        } else {
            list = service.listAll();
        }

        BillAdapter adapter = new BillAdapter(list, bill -> {
            if (session.getRole() == 0) {
                if (bill.payStatus == 0) {
                    Toast.makeText(this, "请到宿管处登记缴费", Toast.LENGTH_SHORT).show();
                }
                return;
            }
            if (bill.payStatus == 1) {
                Toast.makeText(this, "该账单已缴费", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("登记缴费")
                    .setMessage(bill.buildingName + "-" + bill.roomNo + " " + bill.month
                            + "\n合计：" + String.format(Locale.CHINA, "%.2f 元", bill.totalFee))
                    .setPositiveButton("确认已缴", (d, w) -> {
                        int r = service.payBill(bill.billId);
                        Toast.makeText(this, r > 0 ? "已登记缴费" : "操作失败", Toast.LENGTH_SHORT).show();
                        loadData();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
        rvList.setAdapter(adapter);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }
}