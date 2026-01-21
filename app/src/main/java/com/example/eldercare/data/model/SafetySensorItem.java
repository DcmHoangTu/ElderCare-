package com.example.eldercare.data.model;

public class SafetySensorItem {

    // BỎ final để có thể cập nhật động từ ThingsBoard
    public String name;       // Fire Detector, Smoke Sensor,...
    public String subtitle;   // Kitchen & Living Room, "Last value: 45%",...
    public String status;     // Normal / Detected / Alert...
    public boolean isAlert;   // true nếu đang báo động
    public String icon;       // emoji đơn giản (🔥, 🌫,...)

    public SafetySensorItem(String name,
                            String subtitle,
                            String status,
                            boolean isAlert,
                            String icon) {
        this.name = name;
        this.subtitle = subtitle;
        this.status = status;
        this.isAlert = isAlert;
        this.icon = icon;
    }
}
