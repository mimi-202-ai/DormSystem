package com.example.dorm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dorm.R;
import com.example.dorm.model.UtilityBill;

import java.util.List;
import java.util.Locale;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.VH> {

    public interface OnItemClickListener {
        void onClick(UtilityBill bill);
    }

    private final List<UtilityBill> data;
    private final OnItemClickListener listener;

    public BillAdapter(List<UtilityBill> data, OnItemClickListener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        UtilityBill b = data.get(position);
        holder.tvTitle.setText(b.buildingName + "-" + b.roomNo + "  " + b.month
                + "  " + (b.payStatus == 1 ? "已缴费" : "未缴费"));
        holder.tvInfo.setText(String.format(Locale.CHINA,
                "水：%.2f→%.2f  电：%.2f→%.2f\n水费：%.2f  电费：%.2f  合计：%.2f",
                b.waterLast, b.waterCurr, b.elecLast, b.elecCurr,
                b.waterFee, b.elecFee, b.totalFee));
        holder.itemView.setOnClickListener(v -> listener.onClick(b));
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