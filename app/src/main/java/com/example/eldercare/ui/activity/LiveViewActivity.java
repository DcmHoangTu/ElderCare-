package com.example.eldercare.ui.activity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.eldercare.R;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Màn hình xem live stream từ MaixCAM
 * Lấy URL từ Intent extra: "stream_url"
 */
public class LiveViewActivity extends AppCompatActivity {

    private ImageView imgLive;
    // ✅ custom view – hiện tại ta KHÔNG dùng cho full screen (tránh xung đột),
    // nhưng vẫn giữ để sau này bạn muốn thử.
    private MjpegStreamView streamView;

    // ✅ view mới thêm trong XML
    private ProgressBar progressLoading;
    private TextView txtStatus;
    private ImageButton btnBack;

    private volatile boolean streaming = false;
    private Thread streamThread;
    private boolean firstFrame = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_view);

        // ====== Ánh xạ view ======
        streamView       = findViewById(R.id.fullLiveStream);
        imgLive          = findViewById(R.id.imgLive);
        progressLoading  = findViewById(R.id.progressLoading);
        txtStatus        = findViewById(R.id.txtStatus);
        btnBack          = findViewById(R.id.btnBack);

        // Nút back
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Mặc định: dùng ImageView + startStream() để đảm bảo không bị màn đen
        if (streamView != null) {
            streamView.setVisibility(View.GONE);
        }
        if (imgLive != null) {
            imgLive.setVisibility(View.VISIBLE);
        }

        // Hiển thị trạng thái đang kết nối
        if (progressLoading != null) {
            progressLoading.setVisibility(View.VISIBLE);
        }
        if (txtStatus != null) {
            txtStatus.setText("Connecting to stream...");
            txtStatus.setVisibility(View.VISIBLE);
        }

        String url = getIntent().getStringExtra("stream_url");
        if (url == null || url.isEmpty()) {
            // fallback: nhớ đổi IP cho đúng của MaixCAM bạn
            url = "http://192.168.0.105:8080/stream";
        }

        // Bắt đầu stream bằng code cũ của bạn (ImageView)
        startStream(url);
    }

    // ====== CODE CŨ CỦA BẠN – CHỈ THÊM 1 VÀI DÒNG ẨN/HIỆN LOADING ======
    private void startStream(String urlString) {
        streaming = true;
        firstFrame = true;

        streamThread = new Thread(() -> {
            HttpURLConnection conn = null;
            BufferedInputStream in = null;

            try {
                URL url = new URL(urlString);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(10000);
                conn.setDoInput(true);
                conn.connect();

                in = new BufferedInputStream(conn.getInputStream());
                MjpegReader reader = new MjpegReader(in);

                while (streaming) {
                    byte[] jpeg = reader.readFrame();
                    if (jpeg == null) {
                        // kết thúc stream
                        break;
                    }

                    Bitmap bmp = BitmapFactory.decodeByteArray(jpeg, 0, jpeg.length);
                    if (bmp != null && imgLive != null) {
                        runOnUiThread(() -> {
                            // frame đầu tiên → tắt loading + status
                            if (firstFrame) {
                                firstFrame = false;
                                if (progressLoading != null) {
                                    progressLoading.setVisibility(View.GONE);
                                }
                                if (txtStatus != null) {
                                    txtStatus.setVisibility(View.GONE);
                                }
                            }
                            imgLive.setImageBitmap(bmp);
                        });
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (progressLoading != null) {
                        progressLoading.setVisibility(View.GONE);
                    }
                    if (txtStatus != null) {
                        txtStatus.setText("Lỗi stream: " + e.getMessage());
                        txtStatus.setVisibility(View.VISIBLE);
                    }
                    Toast.makeText(this, "Lỗi stream: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            } finally {
                if (in != null) try { in.close(); } catch (IOException ignored) {}
                if (conn != null) conn.disconnect();
            }
        });

        streamThread.start();
    }

    private void stopStream() {
        streaming = false;
        if (streamThread != null) {
            streamThread.interrupt();
            streamThread = null;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopStream();
        // nếu muốn dừng luôn MjpegStreamView (trong trường hợp sau này dùng tới)
        if (streamView != null) {
            streamView.stopStream();
        }
    }

    @Override
    protected void onDestroy() {
        stopStream();
        if (streamView != null) {
            streamView.stopStream();
        }
        super.onDestroy();
    }
}
