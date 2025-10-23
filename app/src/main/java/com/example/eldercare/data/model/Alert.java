package com.example.eldercare.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "alerts")
public class Alert {
    @PrimaryKey(autoGenerate = true) public long id;
    public String deviceId;
    public String type;        // fire | gas | fall | inactivity
    public String message;
    public long ts;
    public String snapshotUrl;
}
