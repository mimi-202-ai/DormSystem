package com.example.dorm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.CheckinRecord;

import java.util.List;

public class CheckinAdapter extends RecyclerView.Adapter<CheckinAdapter.VH> {

    public interface OnItemClickListener {
        void onClick(CheckinRecord record);
    }

    private final List<CheckinRecord> data;
    private final OnItemClickListener listener;

    public CheckinAdapter(List<CheckinRecord> data, OnItemClickListener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checkin, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        CheckinRecord r = data.get(position);
        holder.tvTitle.setText(r.studentName + "(" + r.studentAccount + ")");
        holder.tvInfo.setText(r.buildingName + "-" + r.roomNo + " " + r.bedNo + "号床  " + r.checkinDate);
        holder.itemView.setOnClickListener(v -> listener.onClick(r));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle, tvInfo;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvInfo = itemView.findViewById(R.id.tvInfo);
        }
    }
}