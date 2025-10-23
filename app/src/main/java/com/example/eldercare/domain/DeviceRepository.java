package com.example.eldercare.domain;

import com.example.eldercare.data.model.StreamInfo;
import com.example.eldercare.data.model.Device;
import com.example.eldercare.data.remote.RetrofitClient;

import java.util.List;

import retrofit2.Call;

public class DeviceRepository {
    public Call<List<Device>> getDevices() {
        return RetrofitClient.api().getDevices();
    }
    public Call<StreamInfo> getStream(String id) {
        return RetrofitClient.api().getStream(id);
    }
}
