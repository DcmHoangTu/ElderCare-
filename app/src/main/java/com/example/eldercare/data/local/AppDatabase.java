package com.example.eldercare.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.eldercare.data.model.Alert;

@Database(entities = {Alert.class}, version = 1, exportSchema = false )
public abstract class AppDatabase extends RoomDatabase {
    public abstract AlertDao alertDao();
}
