package com.example.video_board.service;

import javax.sound.sampled.*;

public class MicrophoneService {
    private TargetDataLine microphone;
    private Thread captureThread;
    private boolean running = false;

    public void start() {
        if (running) return;

        try {
            AudioFormat format = new AudioFormat(44100, 16, 1, true, true);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

            if (!AudioSystem.isLineSupported(info)) {
                throw new Exception("Microphone not supported");
            }

            microphone = (TargetDataLine) AudioSystem.getLine(info);
            microphone.open(format);
            microphone.start();

            running = true;

            captureThread = new Thread(() -> {
                byte[] buffer = new byte[4096];
                while (running) {
                    int bytesRead = microphone.read(buffer, 0, buffer.length);
                    if (bytesRead > 0) {
                        // TODO: Process audio data
                        // Send to server or process locally
                    }
                }
            });
            captureThread.start();

            System.out.println("✅ Microphone started");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Error starting microphone: " + e.getMessage());
        }
    }

    public void stop() {
        if (!running) return;

        running = false;

        if (microphone != null) {
            microphone.stop();
            microphone.close();
        }

        if (captureThread != null) {
            try {
                captureThread.join(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("🛑 Microphone stopped");
    }

    public boolean isRunning() {
        return running;
    }
}
