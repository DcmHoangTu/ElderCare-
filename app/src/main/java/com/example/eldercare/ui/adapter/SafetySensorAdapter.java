package com.example.eldercare.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eldercare.R;
import com.example.eldercare.data.model.SafetySensorItem;

import java.util.List;

public class SafetySensorAdapter extends RecyclerView.Adapter<SafetySensorAdapter.VH> {

    private final List<SafetySensorItem> data;

    public SafetySensorAdapter(List<SafetySensorItem> data) {
        this.data = data;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtIcon, txtSensorName, txtSensorSubtitle, txtSensorStatus;

        VH(@NonNull View itemView) {
            super(itemView);
            txtIcon = itemView.findViewById(R.id.txtIcon);
            txtSensorName = itemView.findViewById(R.id.txtSensorName);
            txtSensorSubtitle = itemView.findViewById(R.id.txtSensorRoom);
            txtSensorStatus = itemView.findViewById(R.id.txtSensorStatus);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_safety_sensor, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        SafetySensorItem item = data.get(position);

        holder.txtIcon.setText(item.icon);
        holder.txtSensorName.setText(item.name);
        holder.txtSensorSubtitle.setText(item.subtitle);
        holder.txtSensorStatus.setText(item.status);

        if (item.isAlert) {
            // màu badge khi phát hiện bất thường
            holder.txtSensorStatus.setTextColor(Color.parseColor("#E65100"));
            holder.txtSensorStatus.setBackgroundColor(Color.parseColor("#FFF3E0"));
        } else {
            holder.txtSensorStatus.setTextColor(Color.parseColor("#2E7D32"));
            holder.txtSensorStatus.setBackgroundColor(Color.parseColor("#E6F4EA"));
        }
    }

    @Override
    public int getItemCount() {
        return data != null ? data.size() : 0;
    }
}
