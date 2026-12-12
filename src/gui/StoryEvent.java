
package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class StoryEvent {

    private String message;
    private int timer;
    private boolean active;

    public StoryEvent() {
        message = "";
        timer = 0;
        active = false;
    }

    public void show(String message, int duration) {
        this.message = message;
        this.timer = duration;
        this.active = true;
    }

    public void update() {
        if (active) {
            timer--;

            if (timer <= 0) {
                active = false;
            }
        }
    }

    public void draw(Graphics2D g2, int width, int height) {

        if (!active) {
            return;
        }

        int panelWidth = 580;
        int panelHeight = 75;

        int x = (width - panelWidth) / 2;
        int y = height - 155;

        g2.setColor(new Color(0, 0, 0, 215));

        g2.fillRoundRect(
            x, y,
            panelWidth, panelHeight,
            12, 12
        );

        g2.setColor(new Color(180, 65, 55));

        g2.drawRoundRect(
            x, y,
            panelWidth, panelHeight,
            12, 12
        );

        g2.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        g2.setColor(new Color(210, 90, 75));

        g2.drawString(
            "UNKNOWN TRANSMISSION",
            x + 18,
            y + 23
        );

        g2.setFont(
            new Font("Monospaced", Font.PLAIN, 12)
        );

        g2.setColor(Color.WHITE);

        g2.drawString(
            message,
            x + 18,
            y + 49
        );
    }

    public boolean isActive() {
        return active;
    }
}
