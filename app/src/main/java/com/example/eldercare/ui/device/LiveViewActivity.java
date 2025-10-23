package com.example.eldercare.ui.device;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;
import com.example.eldercare.data.model.StreamInfo;
import com.example.eldercare.domain.DeviceRepository;

import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LiveViewActivity extends AppCompatActivity {
    private PlayerView playerView;
    private ExoPlayer player;
    private final DeviceRepository repo = new DeviceRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_view);
        playerView = findViewById(R.id.playerView);

        String deviceId = getIntent().getStringExtra("deviceId");
        // Gọi API lấy rtspUrl
        repo.getStream(deviceId).enqueue(new Callback<StreamInfo>() {
            @Override public void onResponse(@NonNull Call<StreamInfo> call, @NonNull Response<StreamInfo> res) {
                if (res.isSuccessful() && res.body() != null && res.body().rtspUrl != null) {
                    startPlayer(res.body().rtspUrl);
                }
            }
            @Override public void onFailure(@NonNull Call<StreamInfo> call, @NonNull Throwable t) {
                // TODO: show error UI/log
            }
        });
    }

    private void startPlayer(String rtspUrl) {
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);

        MediaItem item = new MediaItem.Builder()
                .setUri(rtspUrl)
                .setMimeType(MimeTypes.APPLICATION_RTSP)
                .build();

        player.setMediaItem(item);
        player.prepare();
        player.play();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
