
package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class IntroTransition extends JDialog {

    private float alpha = 0f;
    private int elapsed = 0;

    // GLITCH VARIABLES
    private int glitchOffset = 0;
    private boolean glitchActive = false;
    private int glitchIntensity = 0;

    // INTRO MESSAGES
    private final String[] messages = {
        "INITIALIZING EXPERIMENT...",
        "SUBJECT 019 DETECTED",
        "ENTERING FACILITY..."
    };

    private final String[] subtitles = {
        "PLEASE WAIT WHILE THE SYSTEM STARTS",
        "IDENTITY VERIFICATION COMPLETE",
        "GOOD LUCK, SUBJECT 019."
    };

    private final IntroPanel introPanel;

    // CONSTRUCTOR
    public IntroTransition(Window parent, Runnable onComplete) {

        super(parent, ModalityType.APPLICATION_MODAL);

        setUndecorated(true);
        setSize(960, 640);
        setLocationRelativeTo(parent);
        setBackground(Color.BLACK);

        introPanel = new IntroPanel();
        setContentPane(introPanel);

        Timer timer = new Timer(40, null);

        timer.addActionListener(e -> {

            elapsed += 40;

            // FADE IN
            if (elapsed < 700) {
                alpha = Math.min(1f, alpha + 0.07f);
            }

            // FADE OUT
            else if (elapsed > 3300) {
                alpha = Math.max(0f, alpha - 0.045f);
            } else {
                alpha = 1f;
            }

            // RANDOM GLITCH
            if (Math.random() < 0.22) {

                glitchActive = true;

                glitchOffset =
                        (int) (Math.random() * 24) - 12;

                glitchIntensity =
                        5 + (int) (Math.random() * 25);

            } else {

                glitchActive = false;
                glitchOffset = 0;
                glitchIntensity = 0;
            }

            introPanel.repaint();

            // FINISH INTRO
            if (elapsed >= 4300) {

                timer.stop();
                dispose();

                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });

        // START TIMER
        addWindowListener(new WindowAdapter() {

            @Override
            public void windowOpened(WindowEvent e) {
                timer.start();
            }
        });
    }

    // INTRO PANEL
    private class IntroPanel extends JPanel {

        public IntroPanel() {

            setBackground(Color.BLACK);
            setDoubleBuffered(true);
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            int centerX = w / 2;
            int centerY = h / 2;

            // BACKGROUND
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, w, h);

            // RED AMBIENT GLOW
            for (int i = 0; i < 8; i++) {

                int size = 500 - i * 45;

                g2.setColor(
                        new Color(100, 0, 15, 30)
                );

                g2.fillOval(
                        centerX - size / 2,
                        centerY - size / 2,
                        size,
                        size
                );
            }

            // SCAN LINES
            g2.setColor(new Color(255, 255, 255, 10));

            for (int y = 0; y < h; y += 4) {
                g2.drawLine(0, y, w, y);
            }

            // HEADER
            g2.setFont(
                    new Font("Monospaced", Font.BOLD, 12)
            );

            g2.setColor(new Color(155, 45, 55));

            g2.drawString(
                    "THE LAST ROOM // CLASSIFIED SYSTEM",
                    35,
                    40
            );

            // CURRENT MESSAGE
            int index;

            if (elapsed < 1400) {
                index = 0;
            } else if (elapsed < 2700) {
                index = 1;
            } else {
                index = 2;
            }

            String message = messages[index];
            String subtitle = subtitles[index];

            // MAIN TEXT
            g2.setFont(
                    new Font("Monospaced", Font.BOLD, 29)
            );

            FontMetrics fm = g2.getFontMetrics();

            int textX =
                    centerX - fm.stringWidth(message) / 2;

            // GLITCH EFFECT
            if (glitchActive) {

                // RED SHADOW
                g2.setColor(
                        new Color(255, 0, 40, 190)
                );

                g2.drawString(
                        message,
                        textX + glitchOffset,
                        centerY
                );

                // CYAN SHADOW
                g2.setColor(
                        new Color(0, 220, 255, 150)
                );

                g2.drawString(
                        message,
                        textX - glitchOffset,
                        centerY + 3
                );

                // HORIZONTAL GLITCH LINES
                for (int i = 0; i < 5; i++) {

                    int glitchY =
                            centerY - 35
                            + (int) (Math.random() * 75);

                    int glitchX =
                            (int) (Math.random() * w);

                    int glitchWidth =
                            20 + (int) (Math.random() * 180);

                    g2.setColor(
                            new Color(
                                    190, 20, 40,
                                    glitchIntensity
                            )
                    );

                    g2.fillRect(
                            glitchX,
                            glitchY,
                            glitchWidth,
                            2
                    );
                }
            }

            // MAIN WHITE TEXT
            g2.setColor(Color.WHITE);

            int finalOffset =
                    glitchActive ? glitchOffset : 0;

            g2.drawString(
                    message,
                    textX + finalOffset,
                    centerY
            );

            // SUBTITLE
            g2.setFont(
                    new Font("Monospaced", Font.PLAIN, 12)
            );

            FontMetrics sfm = g2.getFontMetrics();

            int subtitleX =
                    centerX - sfm.stringWidth(subtitle) / 2;

            g2.setColor(
                    new Color(160, 160, 160)
            );

            g2.drawString(
                    subtitle,
                    subtitleX,
                    centerY + 45
            );

            // PROGRESS BAR
            int barWidth = 360;

            int progress = Math.min(
                    barWidth,
                    (elapsed * barWidth) / 4300
            );

            g2.setColor(
                    new Color(55, 30, 35)
            );

            g2.fillRect(
                    centerX - barWidth / 2,
                    centerY + 90,
                    barWidth,
                    4
            );

            g2.setColor(
                    new Color(185, 35, 48)
            );

            g2.fillRect(
                    centerX - barWidth / 2,
                    centerY + 90,
                    progress,
                    4
            );

            // FOOTER
            g2.setFont(
                    new Font("Monospaced", Font.PLAIN, 10)
            );

            g2.setColor(
                    new Color(100, 100, 100)
            );

            g2.drawString(
                    "EXPERIMENT LOG 019",
                    35,
                    h - 30
            );

            g2.drawString(
                    "SYSTEM STATUS: ACTIVE",
                    w - 220,
                    h - 30
            );

            // SCREEN FLICKER
            if (glitchActive && glitchIntensity > 20) {

                g2.setColor(
                        new Color(255, 255, 255, 18)
                );

                g2.fillRect(0, 0, w, h);

                // RED FLASH
                g2.setColor(
                        new Color(180, 0, 25, 22)
                );

                g2.fillRect(0, 0, w, h);
            }

            // FADE OVERLAY
            g2.setComposite(
                    AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER,
                            1f - alpha
                    )
            );

            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, w, h);

            g2.dispose();
        }
    }
}
