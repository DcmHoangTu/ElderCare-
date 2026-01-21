package com.example.eldercare.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eldercare.R;
import com.example.eldercare.data.model.RecentActivityItem;

import java.util.List;

public class ReportsActivityAdapter extends RecyclerView.Adapter<ReportsActivityAdapter.VH> {

    private final List<RecentActivityItem> data;

    public ReportsActivityAdapter(List<RecentActivityItem> data) {
        this.data = data;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtIcon, txtTitle, txtTime;

        VH(@NonNull View itemView) {
            super(itemView);
            txtIcon = itemView.findViewById(R.id.txtActivityIcon);
            txtTitle = itemView.findViewById(R.id.txtActivityTitle);
            txtTime = itemView.findViewById(R.id.txtActivityTime);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_activity, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        RecentActivityItem item = data.get(position);

        holder.txtTitle.setText(item.title);
        holder.txtTime.setText(item.timeText);

        if (item.isAlert) {
            // Trạng thái bất thường: icon ! màu cam
            holder.txtIcon.setText("!");
            holder.txtIcon.setTextColor(Color.parseColor("#E65100"));
            holder.txtIcon.setBackgroundColor(Color.parseColor("#FFF3E0"));
        } else {
            // Bình thường: dấu ✓ màu xanh
            holder.txtIcon.setText("✓");
            holder.txtIcon.setTextColor(Color.parseColor("#2E7D32"));
            holder.txtIcon.setBackgroundColor(Color.parseColor("#E6F4EA"));
        }
    }

    @Override
    public int getItemCount() {
        return data != null ? data.size() : 0;
    }
}
