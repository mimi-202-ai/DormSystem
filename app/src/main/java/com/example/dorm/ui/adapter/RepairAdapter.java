package com.example.dorm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.RepairOrder;

import java.util.List;

public class RepairAdapter extends RecyclerView.Adapter<RepairAdapter.VH> {

    public interface OnItemClickListener {
        void onClick(RepairOrder order);
    }

    private final List<RepairOrder> data;
    private final OnItemClickListener listener;

    public RepairAdapter(List<RepairOrder> data, OnItemClickListener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_repair, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        RepairOrder o = data.get(position);
        holder.tvTitle.setText(o.item + "  [" + statusText(o.status) + "]");
        holder.tvDesc.setText(o.description);
        holder.tvInfo.setText((o.buildingName == null ? "" : o.buildingName)
                + "-" + (o.roomNo == null ? "" : o.roomNo)
                + "  " + (o.studentName == null ? "" : o.studentName)
                + "  " + (o.reportTime == null ? "" : o.reportTime));
        holder.itemView.setOnClickListener(v -> listener.onClick(o));
    }

    @Override
    public int getItemCount() {
        return data.size();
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

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvInfo;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvInfo = itemView.findViewById(R.id.tvInfo);
        }
    }
}