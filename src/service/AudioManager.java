package service;

import javax.sound.sampled.*;
import java.net.URL;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class AudioManager {

    private Clip ambientClip;
    private Clip footstepsClip;
    private final List<Clip> activeEffects = new CopyOnWriteArrayList<>();

    // Membuat Clip dari file audio di dalam folder resources.
    private Clip createClip(String resourcePath) throws Exception {
        URL soundURL = getClass().getResource(resourcePath);

        if (soundURL == null) {
            System.out.println("Audio tidak ditemukan: " + resourcePath);
            return null;
        }

        try (AudioInputStream stream =
                AudioSystem.getAudioInputStream(soundURL)) {

            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        }
    }

    // Memutar audio latar secara berulang.
    public void playLoop(String resourcePath) {
        stopAmbient();

        try {
            ambientClip = createClip(resourcePath);

            if (ambientClip != null) {
                ambientClip.loop(Clip.LOOP_CONTINUOUSLY);
                ambientClip.start();
            }
        } catch (Exception e) {
            System.out.println("Gagal memutar ambient: " + e.getMessage());
        }
    }

    public void stopAmbient() {
        if (ambientClip != null) {
            ambientClip.stop();
            ambientClip.close();
            ambientClip = null;
        }
    }

    // Memutar langkah kaki berulang selama karakter bergerak.
    public void startFootsteps() {
        if (footstepsClip != null && footstepsClip.isRunning()) {
            return;
        }

        try {
            if (footstepsClip == null || !footstepsClip.isOpen()) {
                footstepsClip = createClip("/audio/footsteps.wav");
            }

            if (footstepsClip != null) {
                footstepsClip.setFramePosition(0);
                footstepsClip.loop(Clip.LOOP_CONTINUOUSLY);
                footstepsClip.start();
            }
        } catch (Exception e) {
            System.out.println("Gagal memutar footsteps: " + e.getMessage());
        }
    }

    public void stopFootsteps() {
        if (footstepsClip != null && footstepsClip.isRunning()) {
            footstepsClip.stop();
        }
    }

    // Memutar efek suara satu kali tanpa menghentikan ambient.
    public void playOnce(String resourcePath) {
        try {
            Clip effectClip = createClip(resourcePath);

            if (effectClip == null) {
                return;
            }

            activeEffects.add(effectClip);

            effectClip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    effectClip.close();
                    activeEffects.remove(effectClip);
                }
            });

            effectClip.start();
        } catch (Exception e) {
            System.out.println("Gagal memutar efek suara: " + e.getMessage());
        }
    }

    // Menghentikan seluruh audio saat game ditutup atau dijeda.
    public void stopAll() {
        stopAmbient();
        stopFootsteps();

        if (footstepsClip != null) {
            footstepsClip.close();
            footstepsClip = null;
        }

        for (Clip effect : activeEffects) {
            effect.stop();
            effect.close();
        }
        activeEffects.clear();
    }
}
