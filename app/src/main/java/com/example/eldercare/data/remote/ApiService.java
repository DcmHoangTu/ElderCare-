package com.example.eldercare.data.remote;

import com.example.eldercare.data.model.Device;
import com.example.eldercare.data.model.StreamInfo;
import com.google.gson.JsonObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("devices")
    Call<List<Device>> getDevices();

    @GET("devices/{id}/stream")
    Call<StreamInfo> getStream(@Path("id") String id);

    @GET("api/plugins/telemetry/DEVICE/{deviceId}/values/timeseries")
    Call<JsonObject> getLatestTelemetry(
            @Path("deviceId") String deviceId,
            @Query("keys") String keys     // "smoke,flame_percent,co2"
    );
}
