package com.example.eldercare.ui.activity;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.AttributeSet;
import android.util.Log;

import androidx.appcompat.widget.AppCompatImageView;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MjpegStreamView extends AppCompatImageView {
    private static final String TAG = "MjpegStreamView";
    private volatile boolean running = false;
    private Thread workerThread;
    private String streamUrl;

    public MjpegStreamView(Context context) {
        super(context);
    }
    public MjpegStreamView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
    public MjpegStreamView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void startStream(String url) {
        streamUrl = url;
        if (running) return;
        running = true;
        workerThread = new Thread(() -> runStreamLoop(streamUrl), "MjpegStreamThread");
        workerThread.start();
    }

    public void stopStream() {
        running = false;
        if (workerThread != null) {
            workerThread.interrupt();
            workerThread = null;
        }
    }

    private void runStreamLoop(String urlStr) {
        HttpURLConnection conn = null;
        InputStream is = null;

        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);  // 5s
            conn.setReadTimeout(10000);    // 10s
            conn.setUseCaches(false);
            conn.setDoInput(true);
            conn.connect();

            String contentType = conn.getHeaderField("Content-Type");
            Log.d(TAG, "Content-Type: " + contentType);

            is = new BufferedInputStream(conn.getInputStream());
            while (running) {
                int contentLength = getContentLength(is);
                if (contentLength <= 0) {
                    Log.e(TAG, "Invalid content-length: " + contentLength);
                    break;
                }

                byte[] jpegData = new byte[contentLength];
                int read = 0;
                while (read < contentLength) {
                    int r = is.read(jpegData, read, contentLength - read);
                    if (r == -1) throw new IOException("Stream ended");
                    read += r;
                }

                Bitmap bmp = BitmapFactory.decodeByteArray(jpegData, 0, jpegData.length);
                if (bmp != null) {
                    post(() -> setImageBitmap(bmp));
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Stream error", e);
        } finally {
            try {
                if (is != null) is.close();
            } catch (IOException ignore) {}
            if (conn != null) conn.disconnect();
            running = false;
        }
    }

    private int getContentLength(InputStream is) throws IOException {
        String line;
        int contentLength = -1;

        while (true) {
            line = readLine(is);
            if (line == null) return -1;

            line = line.trim();
            if (line.isEmpty()) {
                break;
            }
            if (line.toLowerCase().startsWith("content-length:")) {
                try {
                    contentLength = Integer.parseInt(line.split(":")[1].trim());
                } catch (Exception ignore) {}
            }
        }

        return contentLength;
    }

    private String readLine(InputStream is) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = is.read()) != -1) {
            if (c == '\r') {
                int next = is.read(); // '\n'
                if (next == '\n') break;
            }
            sb.append((char) c);
        }
        if (sb.length() == 0 && c == -1) {
            return null;
        }
        return sb.toString();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopStream();
    }
}
