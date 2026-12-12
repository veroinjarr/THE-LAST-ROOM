
package model;

import controller.InputController;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;

// Dibantu AI untuk menerapkan hierarki objek permainan tanpa mengubah
// perilaku gerak, animasi, maupun penggambaran karakter yang sudah ada.
public class Character extends GameObject implements Collidable {

    // Arah hadap karakter
    private enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    // Posisi karakter
    private double x;
    private double y;

    // Ukuran karakter
    private final int width = 24;
    private final int height = 30;

    // Kecepatan
    private final double speed = 1.5;

    // Arah dan status karakter
    private Direction direction = Direction.DOWN;
    private boolean moving = false;

    // Sistem animasi
    private int animationFrame = 0;
    private int animationCounter = 0;

    private final int animationSpeed = 200;

    public Character(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Getter posisi
    public int getX() {
        return (int) Math.round(x);
    }

    public int getY() {
        return (int) Math.round(y);
    }

    /** Mengatur posisi karakter saat memulihkan save game. */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        this.moving = false;
        this.animationFrame = 0;
        this.animationCounter = 0;
    }

    // Area collision karakter
    @Override
    public Rectangle getBounds() {
        return new Rectangle(
            getX(),
            getY(),
            width,
            height
        );
    }

    // Memperbarui gerakan dan animasi
    public void update(
        InputController input,
        List<Rectangle> obstacles
    ) {

        double dx = 0;
        double dy = 0;

        if (input.isUp()) {
            dy -= speed;
        }

        if (input.isDown()) {
            dy += speed;
        }

        if (input.isLeft()) {
            dx -= speed;
        }

        if (input.isRight()) {
            dx += speed;
        }

        // Menentukan arah hadap
        if (dx != 0 || dy != 0) {

            if (Math.abs(dx) > Math.abs(dy)) {

                direction = dx < 0
                    ? Direction.LEFT
                    : Direction.RIGHT;

            } else {

                direction = dy < 0
                    ? Direction.UP
                    : Direction.DOWN;

            }

        }

        // Normalisasi gerakan diagonal
        if (dx != 0 && dy != 0) {
            dx *= 0.7071;
            dy *= 0.7071;
        }

        // Gerakan horizontal dan vertikal
        boolean movedX = move(dx, 0, obstacles);
        boolean movedY = move(0, dy, obstacles);

        moving = movedX || movedY;

        // Memperbarui animasi
        updateAnimation();

    }

    // Collision detection
    private boolean move(
        double dx,
        double dy,
        List<Rectangle> obstacles
    ) {

        if (dx == 0 && dy == 0) {
            return false;
        }

        Rectangle nextBounds = new Rectangle(
            (int) Math.round(x + dx),
            (int) Math.round(y + dy),
            width,
            height
        );

        for (Rectangle obstacle : obstacles) {

            if (nextBounds.intersects(obstacle)) {
                return false;
            }

        }

        x += dx;
        y += dy;

        return true;
    }

    // Sistem animasi berjalan
    private void updateAnimation() {

        if (moving) {

            animationCounter += 16;

            if (animationCounter >= animationSpeed) {

                animationFrame = (animationFrame + 1) % 2;

                animationCounter = 0;

            }

        } else {

            // Kembali ke posisi idle
            animationFrame = 0;
            animationCounter = 0;

        }

    }

    // Menggambar karakter
    public void draw(Graphics2D g2) {

        int px = getX();
        int py = getY();

        // Bayangan
        g2.setColor(new Color(0, 0, 0, 110));

        g2.fillRect(
            px + 3,
            py + 26,
            20,
            6
        );

        // Menggambar berdasarkan arah
        switch (direction) {

            case DOWN:
                drawFront(g2, px, py);
                break;

            case UP:
                drawBack(g2, px, py);
                break;

            case LEFT:
                drawSide(g2, px, py, true);
                break;

            case RIGHT:
                drawSide(g2, px, py, false);
                break;

        }

    }

    // Karakter menghadap depan
    private void drawFront(
        Graphics2D g2,
        int px,
        int py
    ) {

        // Rambut
        g2.setColor(new Color(35, 25, 25));

        g2.fillRect(px + 5, py, 14, 8);

        // Kepala
        g2.setColor(new Color(220, 175, 140));

        g2.fillRect(px + 5, py + 5, 14, 11);

        // Rambut bagian atas
        g2.setColor(new Color(35, 25, 25));

        g2.fillRect(px + 5, py + 3, 14, 4);

        // Mata
        g2.setColor(Color.BLACK);

        g2.fillRect(px + 7, py + 10, 2, 2);
        g2.fillRect(px + 15, py + 10, 2, 2);

        // Badan
        g2.setColor(new Color(65, 75, 95));

        g2.fillRect(px + 4, py + 16, 16, 10);

        // Tangan
        g2.setColor(new Color(220, 175, 140));

        if (moving && animationFrame == 1) {

            g2.fillRect(px + 1, py + 15, 3, 9);
            g2.fillRect(px + 20, py + 18, 3, 7);

        } else {

            g2.fillRect(px + 1, py + 17, 3, 8);
            g2.fillRect(px + 20, py + 17, 3, 8);

        }

        // Kaki
        drawLegs(g2, px, py);

    }

    // Karakter membelakangi pemain
    private void drawBack(
        Graphics2D g2,
        int px,
        int py
    ) {

        // Rambut belakang
        g2.setColor(new Color(35, 25, 25));

        g2.fillRect(px + 4, py + 1, 16, 15);
        g2.fillRect(px + 2, py + 6, 20, 8);

        // Leher
        g2.setColor(new Color(190, 140, 110));

        g2.fillRect(px + 9, py + 14, 6, 4);

        // Badan
        g2.setColor(new Color(65, 75, 95));

        g2.fillRect(px + 4, py + 16, 16, 10);

        // Tangan
        g2.setColor(new Color(190, 140, 110));

        g2.fillRect(px + 1, py + 17, 3, 8);
        g2.fillRect(px + 20, py + 17, 3, 8);

        drawLegs(g2, px, py);

    }

    // Karakter menghadap samping
    private void drawSide(
        Graphics2D g2,
        int px,
        int py,
        boolean facingLeft
    ) {

        int offset = facingLeft ? 0 : 1;

        // Rambut
        g2.setColor(new Color(35, 25, 25));

        g2.fillRect(
            px + 5 + offset,
            py + 1,
            14,
            14
        );

        // Wajah
        g2.setColor(new Color(220, 175, 140));

        g2.fillRect(
            facingLeft ? px + 3 : px + 9,
            py + 6,
            12,
            10
        );

        // Mata
        g2.setColor(Color.BLACK);

        g2.fillRect(
            facingLeft ? px + 4 : px + 17,
            py + 10,
            2,
            2
        );

        // Badan
        g2.setColor(new Color(65, 75, 95));

        g2.fillRect(px + 4, py + 16, 16, 10);

        // Tangan
        g2.setColor(new Color(220, 175, 140));

        g2.fillRect(px + 2, py + 17, 3, 8);
        g2.fillRect(px + 19, py + 17, 3, 8);

        drawLegs(g2, px, py);

    }

    // Animasi kaki
    private void drawLegs(
        Graphics2D g2,
        int px,
        int py
    ) {

        g2.setColor(new Color(30, 30, 40));

        if (moving && animationFrame == 1) {

            // Posisi kaki saat melangkah
            g2.fillRect(px + 3, py + 26, 8, 4);
            g2.fillRect(px + 14, py + 24, 7, 5);

        } else {

            // Posisi kaki normal
            g2.fillRect(px + 4, py + 26, 7, 4);
            g2.fillRect(px + 14, py + 26, 7, 4);

        }

    }

        
    // Mendapatkan arah horizontal karakter
    public int getFacingX() {

        switch (direction) {

            case LEFT:
                return -1;

            case RIGHT:
                return 1;

            default:
                return 0;

        }

    }

    // Mendapatkan arah vertikal karakter
    public int getFacingY() {

        switch (direction) {

            case UP:
                return -1;

            case DOWN:
                return 1;

            default:
                return 0;

        }

    }
    public boolean isMoving() {
    return moving;
}
}
