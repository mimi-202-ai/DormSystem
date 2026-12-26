package com.example.dorm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.TransferApply;

import java.util.List;

public class TransferAdapter extends RecyclerView.Adapter<TransferAdapter.VH> {

    public interface OnItemClickListener {
        void onClick(TransferApply apply);
    }

    private final List<TransferApply> data;
    private final OnItemClickListener listener;

    public TransferAdapter(List<TransferApply> data, OnItemClickListener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transfer, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        TransferApply a = data.get(position);
        holder.tvTitle.setText(a.studentName + "：" + a.fromRoomNo + " → " + a.toRoomNo);
        holder.tvReason.setText("原因：" + a.reason);
        holder.tvInfo.setText("申请时间：" + a.applyTime);
        holder.itemView.setOnClickListener(v -> listener.onClick(a));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvReason, tvInfo;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvReason = itemView.findViewById(R.id.tvReason);
            tvInfo = itemView.findViewById(R.id.tvInfo);
        }
    }
}