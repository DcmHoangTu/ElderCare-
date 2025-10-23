package com.example.eldercare.push;

import androidx.annotation.NonNull;

import com.example.eldercare.core.NotificationHelper;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class FcmService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        String title = "ElderCare Alert";
        String body = (message.getNotification() != null) ? message.getNotification().getBody() : message.getData().toString();
        NotificationHelper.show(this, title, body);
    }

    @Override
    public void onNewToken(@NonNull String token) {
        // TODO: gửi token lên server nếu cần
    }
}
