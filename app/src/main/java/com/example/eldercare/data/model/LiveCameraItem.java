package com.example.eldercare.data.model;

public class LiveCameraItem {

    public final String name;
    public final String subtitle;
    public final boolean isLive;
    public final String status;


    public final String snapshotUrl;

    /**
     * streamUrl:
     *  - URL để LiveViewActivity phát realtime stream
     *  - ví dụ: "http://192.168.0.125:8080/stream"
     */
    public final String streamUrl;

    public LiveCameraItem(String name,
                          String subtitle,
                          boolean isLive,
                          String status,
                          String snapshotUrl,
                          String streamUrl) {

        this.name = name;
        this.subtitle = subtitle;
        this.isLive = isLive;
        this.status = status;
        this.snapshotUrl = snapshotUrl;
        this.streamUrl = streamUrl;
    }
}
