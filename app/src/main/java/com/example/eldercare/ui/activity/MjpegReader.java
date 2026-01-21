package com.example.eldercare.ui.activity;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Đọc MJPEG stream từ InputStream:
 * - Tìm boundary "--frame"
 * - Đọc header (tìm Content-Length)
 * - Đọc đủ số byte JPEG -> trả về byte[]
 *
 * Phù hợp với server MaixCAM mà bạn đã cấu hình.
 */
public class MjpegReader {
    private static final String BOUNDARY = "--frame";
    private final BufferedInputStream in;
    public MjpegReader(BufferedInputStream in) {
        this.in = in;
    }
    private String readLine() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\r') {
                int next = in.read();
                if (next == '\n') {
                    break;
                } else {
                    baos.write(b);
                    if (next != -1) baos.write(next);
                }
            } else if (b == '\n') {
                break;
            } else {
                baos.write(b);
            }
        }
        if (baos.size() == 0 && b == -1) {
            return null;
        }
        return baos.toString("UTF-8");
    }
    private void skipToBoundary() throws IOException {
        String line;
        while ((line = readLine()) != null) {
            if (line.startsWith(BOUNDARY)) {
                return;
            }
        }
    }

    /**
     * Đọc 1 frame JPEG từ stream.
     * @return byte[] JPEG hoặc null nếu hết stream.
     */
    public byte[] readFrame() throws IOException {
        skipToBoundary();
        int contentLength = -1;
        String line;
        while ((line = readLine()) != null) {
            if (line.isEmpty()) {
                break;
            }
            String lower = line.toLowerCase();
            if (lower.startsWith("content-length:")) {
                try {
                    contentLength = Integer.parseInt(line.substring(15).trim());
                } catch (NumberFormatException ignored) {}
            }
        }

        if (contentLength <= 0) {
            return null;
        }

        byte[] jpeg = new byte[contentLength];
        int offset = 0;
        while (offset < contentLength) {
            int read = in.read(jpeg, offset, contentLength - offset);
            if (read == -1) {
                break;
            }
            offset += read;
        }
        if (offset != contentLength) {
            return null;
        }
        in.read(); // có thể là \r
        in.read(); // có thể là \n

        return jpeg;
    }
}
