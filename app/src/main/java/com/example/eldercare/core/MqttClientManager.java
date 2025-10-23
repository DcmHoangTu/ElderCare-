package com.example.eldercare.core;

import android.content.Context;

import org.eclipse.paho.android.service.MqttAndroidClient;
import org.eclipse.paho.client.mqttv3.*;

public class MqttClientManager {
    private final MqttAndroidClient client;

    public interface AlertListener { void onMessage(String topic, String payload); }

    public MqttClientManager(Context ctx, String serverUri, String clientId) {
        client = new MqttAndroidClient(ctx, serverUri, clientId);
    }

    public void connectAndSubscribe(String deviceId, AlertListener listener) {
        MqttConnectOptions opt = new MqttConnectOptions();
        opt.setCleanSession(true);
        try {
            client.setCallback(new MqttCallbackExtended() {
                @Override public void connectComplete(boolean reconnect, String serverURI) { }
                @Override public void connectionLost(Throwable cause) { }
                @Override public void messageArrived(String topic, MqttMessage message) {
                    if (listener != null) listener.onMessage(topic, new String(message.getPayload()));
                }
                @Override public void deliveryComplete(IMqttDeliveryToken token) { }
            });
            client.connect(opt, null, new IMqttActionListener() {
                @Override public void onSuccess(IMqttToken asyncActionToken) {
                    try {
                        client.subscribe("eldercare/" + deviceId + "/alerts/#", 1);
                        client.subscribe("eldercare/" + deviceId + "/state", 1);
                    } catch (Exception ignore) { }
                }
                @Override public void onFailure(IMqttToken asyncActionToken, Throwable e) { }
            });
        } catch (Exception ignored) { }
    }

    public void disconnect() {
        try { client.disconnect(); } catch (Exception ignored) { }
    }
}
