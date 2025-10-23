package com.example.eldercare.data.remote;

import com.example.eldercare.data.model.Device;
import com.example.eldercare.data.model.StreamInfo;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface ApiService {
    @GET("devices")
    Call<List<Device>> getDevices();

    @GET("devices/{id}/stream")
    Call<StreamInfo> getStream(@Path("id") String id);
}
