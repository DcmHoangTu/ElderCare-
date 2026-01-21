package com.example.eldercare.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eldercare.R;
import com.example.eldercare.data.model.LiveCameraItem;
import com.example.eldercare.ui.activity.LiveViewActivity;
import com.example.eldercare.ui.activity.MjpegStreamView;

import java.util.List;

/**
 * Adapter hiển thị danh sách camera ở màn Home.
 * - Hiển thị info + badge LIVE/IDLE.
 * - Click card -> mở LiveViewActivity để xem realtime.
 */
public class LiveCameraAdapter extends RecyclerView.Adapter<LiveCameraAdapter.VH> {

    private final List<LiveCameraItem> data;

    public LiveCameraAdapter(List<LiveCameraItem> data) {
        this.data = data;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtCameraName, txtSubtitle, txtStatusBadge;
        ImageView btnMore;
        MjpegStreamView streamView;

        VH(@NonNull View itemView) {
            super(itemView);
            txtCameraName  = itemView.findViewById(R.id.txtCameraName);
            txtSubtitle    = itemView.findViewById(R.id.txtSubtitle);
            txtStatusBadge = itemView.findViewById(R.id.txtStatusBadge);
            btnMore        = itemView.findViewById(R.id.btnMore);
            streamView     = itemView.findViewById(R.id.liveStreamView);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_live_camera, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        LiveCameraItem item = data.get(position);
        String url = item.streamUrl;
        boolean hasUrl = url != null && !url.trim().isEmpty();

        // ======= Gán text =======
        holder.txtCameraName.setText(item.name);
        holder.txtSubtitle.setText(item.subtitle);
        holder.txtStatusBadge.setText(item.status);


        // ======= CLICK mở full-screen LiveViewActivity =======
        holder.itemView.setOnClickListener(v -> {
            Context ctx = v.getContext();
            Intent intent = new Intent(ctx, LiveViewActivity.class);
            // ⚠️ dùng đúng key "stream_url" cho LiveViewActivity
            intent.putExtra("stream_url", hasUrl ? url : "");
            ctx.startActivity(intent);
        });
    }

    @Override
    public void onViewRecycled(@NonNull VH holder) {
        super.onViewRecycled(holder);
        if (holder.streamView != null) {
            holder.streamView.stopStream();
        }
    }

    @Override
    public int getItemCount() {
        return data != null ? data.size() : 0;
    }
}
