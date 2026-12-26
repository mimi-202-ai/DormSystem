package com.example.dorm.ui.common;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dorm.R;
import com.example.dorm.model.RepairOrder;
import com.example.dorm.service.RepairService;
import com.example.dorm.util.SessionManager;

public class RepairDetailActivity extends AppCompatActivity {

    private int repairId;
    private RepairService service;
    private SessionManager session;

    private TextView tvItem, tvStatus, tvDesc, tvInfo, tvRemark;
    private Button btnAccept, btnFinish, btnReject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repair_detail);

        session = new SessionManager(this);
        if (!session.isLogin()) {
            finish();
            return;
        }

        repairId = getIntent().getIntExtra("repair_id", -1);
        if (repairId <= 0) {
            finish();
            return;
        }

        service = new RepairService(this);
        tvItem = findViewById(R.id.tvItem);
        tvStatus = findViewById(R.id.tvStatus);
        tvDesc = findViewById(R.id.tvDesc);
        tvInfo = findViewById(R.id.tvInfo);
        tvRemark = findViewById(R.id.tvRemark);
        btnAccept = findViewById(R.id.btnAccept);
        btnFinish = findViewById(R.id.btnFinish);
        btnReject = findViewById(R.id.btnReject);

        btnAccept.setOnClickListener(v -> {
            int r = service.accept(repairId, session.getUserId());
            Toast.makeText(this, r > 0 ? "已受理" : "操作失败", Toast.LENGTH_SHORT).show();
            loadData();
        });

        btnFinish.setOnClickListener(v -> showFinishDialog());
        btnReject.setOnClickListener(v -> showRejectDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        RepairOrder o = service.findById(repairId);
        if (o == null) {
            finish();
            return;
        }

        tvItem.setText(o.item);
        tvStatus.setText("状态：" + statusText(o.status));
        tvDesc.setText("描述：" + o.description);
        tvInfo.setText("位置：" + o.buildingName + "-" + o.roomNo
                + "\n报修人：" + o.studentName
                + "\n时间：" + o.reportTime
                + (o.finishTime != null ? "\n完成时间：" + o.finishTime : ""));
        tvRemark.setText(o.remark == null ? "" : "处理意见：" + o.remark);

        boolean isHandler = session.getRole() == 1 || session.getRole() == 2;
        btnAccept.setVisibility(isHandler && o.status == 0 ? View.VISIBLE : View.GONE);
        btnFinish.setVisibility(isHandler && o.status == 1 ? View.VISIBLE : View.GONE);
        btnReject.setVisibility(isHandler && o.status == 1 ? View.VISIBLE : View.GONE);
    }

    private void showFinishDialog() {
        EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setHint("处理备注（可选）");
        new AlertDialog.Builder(this)
                .setTitle("完成工单")
                .setView(et)
                .setPositiveButton("确定", (d, w) -> {
                    int r = service.finish(repairId, session.getUserId(), et.getText().toString());
                    Toast.makeText(this, r > 0 ? "已完成" : "操作失败", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showRejectDialog() {
        EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setHint("驳回原因（必填）");
        new AlertDialog.Builder(this)
                .setTitle("驳回工单")
                .setView(et)
                .setPositiveButton("确定", (d, w) -> {
                    String remark = et.getText().toString().trim();
                    if (remark.isEmpty()) {
                        Toast.makeText(this, "驳回原因不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int r = service.reject(repairId, session.getUserId(), remark);
                    Toast.makeText(this, r > 0 ? "已驳回" : "操作失败", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private String statusText(int status) {
        switch (status) {
            case 0: return "待受理";
            case 1: return "已受理";
            case 2: return "已完成";
            case 3: return "已驳回";
            default: return "未知";
        }
    }
}