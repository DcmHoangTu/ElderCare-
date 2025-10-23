package com.example.eldercare.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eldercare.R;
import com.example.eldercare.data.model.Device;
import com.example.eldercare.domain.DeviceRepository;
import com.example.eldercare.ui.device.LiveViewActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DeviceListFragment extends Fragment {

    private RecyclerView rv;
    private DeviceAdapter adapter;
    private final DeviceRepository repo = new DeviceRepository();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_device_list, container, false);
        rv = v.findViewById(R.id.rvDevices);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DeviceAdapter(new ArrayList<>(), device -> {
            Intent i = new Intent(getContext(), LiveViewActivity.class);
            i.putExtra("deviceId", device.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);
        load();
        return v;
    }

    private void load() {
        repo.getDevices().enqueue(new Callback<List<Device>>() {
            @Override public void onResponse(Call<List<Device>> call, Response<List<Device>> res) {
                if (res.isSuccessful() && res.body() != null) adapter.submit(res.body());
            }
            @Override public void onFailure(Call<List<Device>> call, Throwable t) { }
        });
    }

    // --- Adapter nhỏ gọn ---
    static class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.VH> {
        interface OnClick { void onClick(Device d); }
        private final List<Device> data;
        private final OnClick onClick;
        DeviceAdapter(List<Device> data, OnClick onClick) { this.data = data; this.onClick = onClick; }
        void submit(List<Device> list) { data.clear(); data.addAll(list); notifyDataSetChanged(); }

        static class VH extends RecyclerView.ViewHolder {
            android.widget.TextView name, status;
            VH(View v) { super(v); name = v.findViewById(R.id.txtName); status = v.findViewById(R.id.txtStatus); }
        }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_device, p, false);
            return new VH(v);
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            Device d = data.get(pos);
            h.name.setText(d.name);
            h.status.setText(d.online ? "Online" : "Offline");
            h.itemView.setOnClickListener(v -> onClick.onClick(d));
        }
        @Override public int getItemCount() { return data.size(); }
    }
}
