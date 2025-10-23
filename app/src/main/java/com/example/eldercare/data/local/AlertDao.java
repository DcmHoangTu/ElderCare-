package com.example.eldercare.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.eldercare.data.model.Alert;

import java.util.List;

@Dao
public interface AlertDao {
    @Insert void insert(Alert a);
    @Query("SELECT * FROM alerts ORDER BY ts DESC")
    List<Alert> getAll();
}
