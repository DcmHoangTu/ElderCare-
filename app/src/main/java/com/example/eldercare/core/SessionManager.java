package com.example.eldercare.core;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences sp;

    public SessionManager(Context ctx) {
        sp = ctx.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public void saveToken(String token) { sp.edit().putString("token", token).apply(); }
    public String getToken() { return sp.getString("token", null); }

    public void setLoggedIn(boolean v) { sp.edit().putBoolean("loggedIn", v).apply(); }
    public boolean isLoggedIn() { return sp.getBoolean("loggedIn", false); }
}
