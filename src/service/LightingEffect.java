
package service;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

public class LightingEffect {

    private final float baseRadius = 205f;
    private final long startTime = System.nanoTime();

    public void apply(
        Graphics2D g2,
        int screenWidth,
        int screenHeight,
        int playerX,
        int playerY,
        int facingX,
        int facingY,
        boolean generatorActive
    ) {

        if (screenWidth <= 0 || screenHeight <= 0) {
            return;
        }

        double time =
            (System.nanoTime() - startTime) / 1_000_000_000.0;

        float breathing =
            (float) Math.sin(time * 1.8) * 5f;

        float flicker =
            (float) Math.sin(time * 13.0) * 2f;

        float radius = baseRadius + breathing + flicker;

        float swayX =
            (float) Math.sin(time * 1.3) * 2f;

        float swayY =
            (float) Math.cos(time * 1.1) * 2f;

        float centerX = playerX + swayX;
        float centerY = playerY + swayY;

        BufferedImage darkness = new BufferedImage(
            screenWidth,
            screenHeight,
            BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D light = darkness.createGraphics();

        light.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Tingkat kegelapan berubah setelah generator aktif.
        int darknessAlpha = generatorActive ? 165 : 235;

        light.setColor(
            new Color(5, 5, 15, darknessAlpha)
        );

        light.fillRect(
            0, 0,
            screenWidth,
            screenHeight
        );

        // Area yang terkena cahaya akan mengurangi kegelapan.
        light.setComposite(AlphaComposite.DstOut);

        // Cahaya utama karakter.
        float[] fractions = {
            0.0f, 0.35f, 0.70f, 1.0f
        };

        int flickerAlpha =
            (int) (Math.abs(flicker) * 3);

        Color[] glowColors = {
            new Color(0, 0, 0, 255 - flickerAlpha),
            new Color(0, 0, 0, 255),
            new Color(0, 0, 0, 150),
            new Color(0, 0, 0, 0)
        };

        RadialGradientPaint glow =
            new RadialGradientPaint(
                new Point2D.Float(centerX, centerY),
                radius,
                fractions,
                glowColors
            );

        light.setPaint(glow);

        light.fill(
            new Ellipse2D.Float(
                centerX - radius,
                centerY - radius,
                radius * 2,
                radius * 2
            )
        );

        // Lampu darurat ruangan ketika generator aktif.
        if (generatorActive) {

            eraseAmbientLight(light, 160, 115, 245);
            eraseAmbientLight(light, 480, 115, 265);
            eraseAmbientLight(light, 800, 115, 245);

            eraseAmbientLight(light, 240, 430, 210);
            eraseAmbientLight(light, 720, 430, 210);
        }

        // Cahaya senter mengikuti arah karakter.
        if (facingX != 0 || facingY != 0) {

            Path2D beam = createFlashlightBeam(
                centerX,
                centerY,
                facingX,
                facingY,
                time
            );

            float beamLength = 270f;

            float endX = centerX + facingX * beamLength;
            float endY = centerY + facingY * beamLength;

            Color[] beamColors = {
                new Color(0, 0, 0, 175),
                new Color(0, 0, 0, 115),
                new Color(0, 0, 0, 0)
            };

            LinearGradientPaint beamGradient =
                new LinearGradientPaint(
                    new Point2D.Float(centerX, centerY),
                    new Point2D.Float(endX, endY),
                    new float[]{0.0f, 0.45f, 1.0f},
                    beamColors
                );

            light.setPaint(beamGradient);
            light.fill(beam);
        }

        light.dispose();

        // Menerapkan kegelapan ke layar.
        g2.drawImage(
            darkness,
            0,
            0,
            null
        );

        // Cahaya hangat lampu darurat.
        if (generatorActive) {

            drawWarmGlow(g2, 160, 115, 245);
            drawWarmGlow(g2, 480, 115, 265);
            drawWarmGlow(g2, 800, 115, 245);

            drawWarmGlow(g2, 240, 430, 210);
            drawWarmGlow(g2, 720, 430, 210);
        }

        // Vignette.
        drawVignette(
            g2,
            screenWidth,
            screenHeight
        );
    }

    // Mengurangi kegelapan pada area lampu darurat.
    private void eraseAmbientLight(
        Graphics2D light,
        float x,
        float y,
        float radius
    ) {

        float[] fractions = {
            0.0f, 0.55f, 1.0f
        };

        Color[] colors = {
            new Color(0, 0, 0, 205),
            new Color(0, 0, 0, 105),
            new Color(0, 0, 0, 0)
        };

        RadialGradientPaint ambient =
            new RadialGradientPaint(
                new Point2D.Float(x, y),
                radius,
                fractions,
                colors
            );

        light.setPaint(ambient);

        light.fill(
            new Ellipse2D.Float(
                x - radius,
                y - radius,
                radius * 2,
                radius * 2
            )
        );
    }

    // Memberikan sedikit warna hangat pada lampu.
    private void drawWarmGlow(
        Graphics2D g2,
        float x,
        float y,
        float radius
    ) {

        Graphics2D warm = (Graphics2D) g2.create();

        warm.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        Color[] colors = {
            new Color(255, 190, 95, 35),
            new Color(255, 165, 75, 17),
            new Color(255, 150, 60, 0)
        };

        RadialGradientPaint gradient =
            new RadialGradientPaint(
                new Point2D.Float(x, y),
                radius,
                new float[]{0.0f, 0.55f, 1.0f},
                colors
            );

        warm.setPaint(gradient);

        warm.fill(
            new Ellipse2D.Float(
                x - radius,
                y - radius,
                radius * 2,
                radius * 2
            )
        );

        warm.dispose();
    }

    // Membuat bentuk cahaya senter.
    private Path2D createFlashlightBeam(
        float x,
        float y,
        int directionX,
        int directionY,
        double time
    ) {

        float length = 270f;

        float spread =
            105f + (float) Math.sin(time * 2.0) * 5f;

        float endX = x + directionX * length;
        float endY = y + directionY * length;

        float perpendicularX = -directionY;
        float perpendicularY = directionX;

        Path2D beam = new Path2D.Float();

        beam.moveTo(x, y);

        beam.quadTo(
            x + directionX * 110
                + perpendicularX * spread * 0.5f,
            y + directionY * 110
                + perpendicularY * spread * 0.5f,
            endX + perpendicularX * spread,
            endY + perpendicularY * spread
        );

        beam.lineTo(
            endX - perpendicularX * spread,
            endY - perpendicularY * spread
        );

        beam.quadTo(
            x + directionX * 110
                - perpendicularX * spread * 0.5f,
            y + directionY * 110
                - perpendicularY * spread * 0.5f,
            x,
            y
        );

        beam.closePath();

        return beam;
    }

    // Efek pinggiran layar.
    private void drawVignette(
        Graphics2D g2,
        int width,
        int height
    ) {

        Graphics2D vignette =
            (Graphics2D) g2.create();

        vignette.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        float centerX = width / 2f;
        float centerY = height / 2f;

        float radius = (float) Math.sqrt(
            centerX * centerX + centerY * centerY
        );

        float[] fractions = {
            0.0f, 0.72f, 1.0f
        };

        Color[] colors = {
            new Color(0, 0, 0, 0),
            new Color(0, 0, 0, 10),
            new Color(0, 0, 0, 95)
        };

        RadialGradientPaint gradient =
            new RadialGradientPaint(
                new Point2D.Float(centerX, centerY),
                radius,
                fractions,
                colors
            );

        vignette.setPaint(gradient);

        vignette.fillRect(
            0, 0,
            width,
            height
        );

        vignette.dispose();
    }
}
