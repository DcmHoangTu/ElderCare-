package com.example.eldercare.data.model;

public class RecentActivityItem {
    public final String title;     // "Morning routine completed"
    public final String timeText;  // "Today at 8:30 AM"
    public final boolean isAlert;  // true = bất thường, false = bình thường

    public RecentActivityItem(String title, String timeText, boolean isAlert) {
        this.title = title;
        this.timeText = timeText;
        this.isAlert = isAlert;
    }
}
