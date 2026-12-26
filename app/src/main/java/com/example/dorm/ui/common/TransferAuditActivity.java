package com.example.dorm.ui.common;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.TransferApply;
import com.example.dorm.service.TransferService;
import com.example.dorm.ui.adapter.TransferAdapter;
import com.example.dorm.util.SessionManager;

import java.util.List;

public class TransferAuditActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private TextView tvEmpty;
    private TransferService service;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_audit);

        session = new SessionManager(this);
        if (!session.isLogin() || session.getRole() == 0) {
            finish();
            return;
        }

        rvList = findViewById(R.id.rvList);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvList.setLayoutManager(new LinearLayoutManager(this));
        service = new TransferService(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        int buildingId = session.getRole() == 1 ? session.getBuildingId() : -1;
        List<TransferApply> list = service.listPending(buildingId);

        TransferAdapter adapter = new TransferAdapter(list, this::showAuditDialog);
        rvList.setAdapter(adapter);
        tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showAuditDialog(TransferApply apply) {
        new AlertDialog.Builder(this)
                .setTitle("审批：" + apply.studentName)
                .setMessage("从 " + apply.fromRoomNo + " 调至 " + apply.toRoomNo + "\n原因：" + apply.reason)
                .setPositiveButton("通过", (d, w) -> {
                    int r = service.approve(apply.transferId, session.getUserId(), "同意");
                    Toast.makeText(this,
                            r > 0 ? "已通过并完成调宿" : "审批失败（目标房间可能已满）",
                            Toast.LENGTH_LONG).show();
                    loadData();
                })
                .setNeutralButton("驳回", (d, w) -> showRejectDialog(apply))
                .setNegativeButton("取消", null)
                .show();
    }

    private void showRejectDialog(TransferApply apply) {
        EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        et.setHint("驳回原因（必填）");
        new AlertDialog.Builder(this)
                .setTitle("驳回申请")
                .setView(et)
                .setPositiveButton("确定", (d, w) -> {
                    String remark = et.getText().toString().trim();
                    if (remark.isEmpty()) {
                        Toast.makeText(this, "驳回原因不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    int r = service.reject(apply.transferId, session.getUserId(), remark);
                    Toast.makeText(this, r > 0 ? "已驳回" : "操作失败", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}