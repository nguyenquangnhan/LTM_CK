package com.example.video_board.service;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamResolution;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.ImageView;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WebcamService {
    private Webcam webcam;
    private ScheduledExecutorService executor;
    private ImageView imageView;
    private boolean running = false;

    // 1. Interface để báo ra ngoài khi có ảnh mới
    public interface FrameListener {
        void onFrame(String base64Data);
    }
    private FrameListener frameListener;

    public WebcamService(ImageView imageView) {
        this.imageView = imageView;
    }

    // 2. Hàm set listener để Controller đăng ký nhận ảnh
    public void setFrameListener(FrameListener listener) {
        this.frameListener = listener;
    }

    public void start() {
        if (running) return;

        try {
            webcam = Webcam.getDefault();
            if (webcam == null) {
                throw new Exception("No webcam detected");
            }

            // === QUAN TRỌNG: Giảm độ phân giải để truyền mượt hơn ===
            // QQVGA (176x144) là an toàn nhất cho WebSocket base64
            // Nếu mạng khỏe có thể thử WebcamResolution.QVGA (320x240)
            webcam.setViewSize(WebcamResolution.QQVGA.getSize());
            webcam.open();

            executor = Executors.newSingleThreadScheduledExecutor();
            executor.scheduleAtFixedRate(() -> {
                if (webcam.isOpen()) {
                    BufferedImage image = webcam.getImage();
                    if (image != null) {

                        // A. Hiển thị cho chính mình (Local Preview)
                        javafx.application.Platform.runLater(() -> {
                            imageView.setImage(SwingFXUtils.toFXImage(image, null));
                        });

                        // B. Nén và Gửi đi cho người khác (Remote)
                        if (frameListener != null) {
                            try {
                                ByteArrayOutputStream os = new ByteArrayOutputStream();
                                // Nén ảnh thành định dạng JPG (nhẹ hơn PNG)
                                ImageIO.write(image, "JPG", os);

                                // Mã hóa thành chuỗi Base64
                                String base64 = Base64.getEncoder().encodeToString(os.toByteArray());

                                // Gửi ra ngoài thông qua listener
                                frameListener.onFrame(base64);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }, 0, 100, TimeUnit.MILLISECONDS); // ~10 FPS (Giảm FPS để đỡ tắc nghẽn mạng)

            running = true;
            System.out.println("✅ Webcam started");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Error starting webcam: " + e.getMessage());
        }
    }

    public void stop() {
        if (!running) return;

        running = false;

        if (executor != null) {
            executor.shutdown();
        }

        if (webcam != null && webcam.isOpen()) {
            webcam.close();
        }

        System.out.println("🛑 Webcam stopped");
    }

    public boolean isRunning() {
        return running;
    }
}