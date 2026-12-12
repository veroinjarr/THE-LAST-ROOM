
package gui;

import model.InteractableObject;
import model.GameObjectCollection;
import model.InteractableObject.ObjectType;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Room1 {

    private List<Rectangle> obstacles;
    private List<InteractableObject> interactableObjects;
    private final GameObjectCollection<InteractableObject> objectCollection =
            new GameObjectCollection<>();

    private Rectangle doorObstacle;

    public Room1() {

        obstacles = new ArrayList<>();
        interactableObjects = new ArrayList<>();

        createRoom();
        createInteractableObjects();

        for (InteractableObject object : interactableObjects) {
            objectCollection.put(object.getName(), object);
        }
    }

    // ==========================================
    // ROOM COLLISION
    // ==========================================

    private void createRoom() {

        obstacles.add(new Rectangle(0, 0, 420, 32));
        obstacles.add(new Rectangle(540, 0, 420, 32));

        obstacles.add(new Rectangle(0, 0, 32, 640));
        obstacles.add(new Rectangle(928, 0, 32, 640));
        obstacles.add(new Rectangle(0, 608, 960, 32));

        doorObstacle = new Rectangle(420, 0, 120, 32);
        obstacles.add(doorObstacle);

        // TEMPAT TIDUR
        obstacles.add(new Rectangle(100, 130, 220, 130));

        // LEMARI
        obstacles.add(new Rectangle(700, 100, 110, 150));

        // MEJA
        obstacles.add(new Rectangle(650, 390, 170, 75));
    }

    // ==========================================
    // INTERACTABLE OBJECTS
    // ==========================================

    private void createInteractableObjects() {

        interactableObjects.add(
            new InteractableObject(
                "Catatan Misterius",
                "03 - 07 - 12\n\n"
                + "\"Tiga angka ini adalah kunci menuju "
                + "kebebasanmu. Namun, jangan percaya "
                + "pada apa yang terlihat.\"",
                650, 390, 170, 75,
                ObjectType.NOTE
            )
        );

        interactableObjects.add(
            new InteractableObject(
                "Pintu Terkunci",
                "Pintu kamar ini terkunci. "
                + "Sebuah keypad terpasang di sampingnya.",
                420, 0, 120, 72,
                ObjectType.DOOR
            )
        );
    }

    public List<Rectangle> getObstacles() {
        return obstacles;
    }

    public List<InteractableObject> getInteractableObjects() {
        return objectCollection.getAll();
    }

    /** Daftar objek interaktif yang diurutkan berdasarkan nama. */
    public List<InteractableObject> getInteractableObjectsSorted() {
        return objectCollection.sorted(java.util.Comparator.comparing(InteractableObject::getName));
    }

    /** Mengambil objek berdasarkan jenisnya menggunakan penyaringan lambda. */
    public List<InteractableObject> getObjectsByType(ObjectType type) {
        return objectCollection.filter(object -> object.getType() == type);
    }

    public Rectangle getDoorObstacle() {
        return doorObstacle;
    }

    // ==========================================
    // DRAW ROOM
    // ==========================================

    public void draw(Graphics2D g2, boolean doorUnlocked) {

        drawFloor(g2);
        drawFloorDetails(g2);
        drawWalls(g2, doorUnlocked);
        drawWallDecorations(g2);
        drawCarpet(g2);
        drawFurniture(g2);
        drawRoomAtmosphere(g2);
    }

    // ==========================================
    // FLOOR
    // ==========================================

    private void drawFloor(Graphics2D g2) {

        GradientPaint floorGradient = new GradientPaint(
                0, 32, new Color(76, 54, 45),
                0, 608, new Color(38, 30, 29)
        );

        g2.setPaint(floorGradient);
        g2.fillRect(0, 32, 960, 576);

        // WOODEN FLOOR
        for (int y = 32; y < 608; y += 32) {

            for (int x = 32; x < 928; x += 64) {

                int variation = ((x + y) % 3) * 4;

                g2.setColor(new Color(
                        75 - variation,
                        53 - variation,
                        44 - variation
                ));

                g2.fillRect(x, y, 62, 30);

                g2.setColor(new Color(35, 27, 25));
                g2.drawRect(x, y, 62, 30);

                // WOOD GRAIN
                g2.setColor(new Color(110, 82, 65, 45));

                g2.drawLine(
                        x + 8, y + 9,
                        x + 30, y + 9
                );

                g2.drawLine(
                        x + 35, y + 21,
                        x + 55, y + 21
                );
            }
        }
    }

    // ==========================================
    // FLOOR DETAILS
    // ==========================================

    private void drawFloorDetails(Graphics2D g2) {

        // FLOOR CRACKS
        g2.setColor(new Color(25, 19, 19, 180));
        g2.setStroke(new BasicStroke(2));

        g2.drawLine(370, 110, 360, 125);
        g2.drawLine(360, 125, 375, 140);

        g2.drawLine(850, 320, 830, 340);
        g2.drawLine(830, 340, 845, 355);

        g2.drawLine(400, 520, 415, 530);
        g2.drawLine(415, 530, 405, 545);

        // OLD STAINS
        g2.setColor(new Color(30, 19, 21, 110));

        g2.fillOval(350, 420, 75, 24);
        g2.fillOval(470, 520, 95, 20);
        g2.fillOval(845, 460, 45, 18);

        // SMALL DEBRIS
        g2.setColor(new Color(35, 25, 22));

        g2.fillRect(370, 170, 8, 5);
        g2.fillRect(390, 178, 5, 7);
        g2.fillRect(580, 500, 7, 5);
        g2.fillRect(880, 570, 9, 4);

        g2.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // WALLS
    // ==========================================

    private void drawWalls(
            Graphics2D g2,
            boolean doorUnlocked) {

        g2.setColor(new Color(29, 25, 29));

        g2.fillRect(0, 0, 420, 32);
        g2.fillRect(540, 0, 420, 32);

        g2.fillRect(0, 0, 32, 640);
        g2.fillRect(928, 0, 32, 640);

        g2.fillRect(0, 608, 960, 32);

        // WALL TRIM
        g2.setColor(new Color(75, 54, 47));

        g2.fillRect(32, 32, 888, 5);
        g2.fillRect(32, 603, 888, 5);

        // DOOR
        if (!doorUnlocked) {

            g2.setColor(new Color(75, 38, 33));
            g2.fillRect(420, 0, 120, 32);

            g2.setColor(new Color(145, 95, 65));
            g2.drawRect(425, 3, 110, 26);

            // WOOD PANELS
            g2.setColor(new Color(40, 24, 25));
            g2.drawLine(445, 5, 445, 27);
            g2.drawLine(515, 5, 515, 27);

            // KEYPAD
            g2.setColor(new Color(15, 17, 20));
            g2.fillRect(525, 10, 9, 14);

            g2.setColor(new Color(190, 35, 45));
            g2.fillRect(528, 13, 3, 2);

            g2.setColor(new Color(90, 90, 90));
            g2.fillRect(528, 17, 3, 2);

        } else {

            g2.setColor(new Color(35, 23, 25));
            g2.fillRect(420, 0, 120, 32);

            g2.setColor(new Color(145, 55, 55));
            g2.drawRect(425, 3, 110, 26);
        }
    }

    // ==========================================
    // WALL DECORATIONS
    // ==========================================

    private void drawWallDecorations(Graphics2D g2) {

       
        // =================================
        // RIGHT WALL WINDOW
        // =================================

        // BAYANGAN JENDELA
        g2.setColor(new Color(5, 5, 10, 180));
        g2.fillRect(842, 285, 78, 170);

        // FRAME LUAR
        g2.setColor(new Color(75, 48, 42));
        g2.fillRect(842, 285, 78, 170);

        // KACA GELAP
        GradientPaint windowGlow = new GradientPaint(
                0, 290, new Color(65, 20, 35),
                0, 450, new Color(5, 8, 18)
        );

        g2.setPaint(windowGlow);
        g2.fillRect(850, 293, 62, 154);

        // CAHAYA MERAH DARI LUAR
        g2.setColor(new Color(180, 15, 35, 65));
        g2.fillOval(855, 330, 48, 65);

        // PEMBATAS KACA
        g2.setColor(new Color(100, 70, 55));
        g2.setStroke(new BasicStroke(4));

        g2.drawLine(881, 293, 881, 447);
        g2.drawLine(850, 370, 912, 370);

        // TETESAN HUJAN
        g2.setColor(new Color(150, 180, 200, 100));
        g2.setStroke(new BasicStroke(1));

        for (int i = 0; i < 9; i++) {
            int y = 305 + i * 15;

            g2.drawLine(
                    858, y,
                    853, y + 9
            );

            g2.drawLine(
                    895, y + 3,
                    890, y + 12
            );
        }


        // OLD WALL FRAME
        g2.setColor(new Color(75, 52, 43));
        g2.fillRect(80, 55, 105, 55);

        g2.setColor(new Color(135, 105, 75));
        g2.drawRect(84, 59, 97, 47);

        // DISTORTED PICTURE
        g2.setColor(new Color(25, 24, 28));
        g2.fillRect(90, 65, 85, 35);

        g2.setColor(new Color(100, 75, 80));
        g2.fillOval(120, 69, 15, 15);
        g2.fillRect(110, 84, 35, 15);

        // WALL SCRATCHES
        g2.setColor(new Color(12, 12, 16, 180));
        g2.setStroke(new BasicStroke(2));

        g2.drawLine(225, 48, 240, 60);
        g2.drawLine(240, 60, 230, 75);

        g2.drawLine(810, 55, 825, 70);
        g2.drawLine(825, 70, 820, 82);

        // OLD WALL MARKS
        g2.setColor(new Color(100, 65, 55, 100));
        g2.fillOval(60, 300, 35, 14);
        g2.fillOval(860, 280, 30, 20);

        g2.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // CARPET
    // ==========================================

    private void drawCarpet(Graphics2D g2) {

        // CARPET SHADOW
        g2.setColor(new Color(15, 12, 15, 170));
        g2.fillRoundRect(335, 275, 300, 220, 12, 12);

        // CARPET BODY
        g2.setColor(new Color(65, 32, 40));
        g2.fillRoundRect(330, 270, 300, 220, 12, 12);

        // CARPET BORDER
        g2.setColor(new Color(130, 75, 65));
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(340, 280, 280, 200, 8, 8);

        // CARPET PATTERN
        g2.setColor(new Color(100, 55, 55));

        g2.drawLine(350, 300, 610, 300);
        g2.drawLine(350, 460, 610, 460);

        g2.drawLine(350, 300, 350, 460);
        g2.drawLine(610, 300, 610, 460);

        g2.setColor(new Color(45, 25, 32));
        g2.drawOval(410, 325, 140, 100);
        g2.drawOval(430, 340, 100, 70);

        // CARPET DAMAGE
        g2.setColor(new Color(25, 15, 20));
        g2.drawLine(365, 410, 390, 425);
        g2.drawLine(390, 425, 405, 415);

        g2.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // FURNITURE
    // ==========================================

    private void drawFurniture(Graphics2D g2) {

        drawBed(g2);
        drawWardrobe(g2);
        drawDesk(g2);
        drawSmallFurniture(g2);
    }

    // BED
    private void drawBed(Graphics2D g2) {

        // SHADOW
        g2.setColor(new Color(10, 8, 10, 180));
        g2.fillRect(108, 140, 220, 130);

        // BED FRAME
        g2.setColor(new Color(35, 22, 22));
        g2.fillRect(100, 130, 220, 130);

        g2.setColor(new Color(115, 75, 55));
        g2.fillRect(105, 135, 210, 120);

        g2.setColor(new Color(45, 30, 27));
        g2.fillRect(112, 142, 196, 105);

        // MATTRESS
        g2.setColor(new Color(115, 105, 98));
        g2.fillRect(115, 145, 190, 100);

        // PILLOWS
        g2.setColor(new Color(185, 175, 160));
        g2.fillRoundRect(120, 150, 70, 35, 8, 8);

        g2.setColor(new Color(120, 110, 105));
        g2.drawLine(125, 165, 183, 165);

        // BLANKET
        g2.setColor(new Color(65, 28, 40));
        g2.fillPolygon(
                new int[]{185, 300, 300, 205},
                new int[]{180, 175, 245, 245},
                4
        );

        // BLANKET FOLDS
        g2.setColor(new Color(120, 50, 60));

        g2.drawLine(205, 190, 225, 225);
        g2.drawLine(245, 185, 260, 225);
        g2.drawLine(280, 185, 290, 220);

        // DARK STAIN
        g2.setColor(new Color(30, 12, 20, 150));
        g2.fillOval(205, 215, 55, 18);

        // BED LEGS
        g2.setColor(new Color(25, 18, 17));

        g2.fillRect(105, 250, 12, 12);
        g2.fillRect(305, 250, 12, 12);
    }

    // WARDROBE
    private void drawWardrobe(Graphics2D g2) {

        // SHADOW
        g2.setColor(new Color(10, 8, 8, 180));
        g2.fillRect(708, 108, 110, 150);

        // BODY
        g2.setColor(new Color(40, 25, 22));
        g2.fillRect(700, 100, 110, 150);

        // WOOD PANELS
        g2.setColor(new Color(90, 58, 43));
        g2.fillRect(706, 106, 47, 138);
        g2.fillRect(757, 106, 47, 138);

        // PANEL DETAILS
        g2.setColor(new Color(40, 25, 24));
        g2.drawRect(711, 112, 37, 125);
        g2.drawRect(762, 112, 37, 125);

        // HANDLES
        g2.setColor(new Color(180, 140, 75));
        g2.fillOval(746, 170, 5, 9);
        g2.fillOval(758, 170, 5, 9);

        // SCRATCHES
        g2.setColor(new Color(20, 14, 15));
        g2.drawLine(720, 125, 735, 150);
        g2.drawLine(775, 130, 785, 155);

        // TOP SHADOW
        g2.setColor(new Color(15, 10, 12));
        g2.fillRect(695, 95, 120, 8);
    }

    // DESK
    private void drawDesk(Graphics2D g2) {

        // DESK SHADOW
        g2.setColor(new Color(10, 8, 8, 170));
        g2.fillRect(655, 397, 175, 78);

        // TABLE
        g2.setColor(new Color(45, 28, 23));
        g2.fillRect(650, 390, 170, 75);

        g2.setColor(new Color(125, 78, 48));
        g2.fillRect(650, 390, 170, 8);

        // DRAWER
        g2.setColor(new Color(65, 38, 30));
        g2.fillRect(680, 410, 110, 30);

        g2.setColor(new Color(25, 18, 17));
        g2.drawRect(680, 410, 110, 30);

        // DRAWER HANDLE
        g2.setColor(new Color(170, 125, 65));
        g2.fillRect(728, 422, 15, 3);

        // PAPERS
        g2.setColor(new Color(190, 175, 145));
        g2.fillRect(665, 372, 42, 25);

        g2.setColor(new Color(110, 90, 75));
        g2.drawLine(670, 378, 700, 378);
        g2.drawLine(670, 384, 695, 384);
        g2.drawLine(670, 390, 700, 390);

        // LAMP
        g2.setColor(new Color(40, 35, 30));
        g2.fillRect(745, 360, 5, 30);

        g2.setColor(new Color(165, 120, 55));
        g2.fillOval(733, 350, 28, 20);

        // LAMP GLOW
        g2.setColor(new Color(230, 165, 75, 35));
        g2.fillOval(710, 340, 75, 65);
    }

    // SMALL FURNITURE
    private void drawSmallFurniture(Graphics2D g2) {

        // SMALL BEDSIDE TABLE
        g2.setColor(new Color(45, 28, 24));
        g2.fillRect(340, 170, 75, 55);

        g2.setColor(new Color(110, 70, 50));
        g2.drawRect(340, 170, 75, 55);

        // OLD CLOCK
        g2.setColor(new Color(20, 20, 22));
        g2.fillOval(360, 178, 30, 30);

        g2.setColor(new Color(160, 130, 95));
        g2.drawOval(360, 178, 30, 30);

        g2.drawLine(375, 193, 375, 183);
        g2.drawLine(375, 193, 383, 197);

        // SCATTERED PAPER
        g2.setColor(new Color(155, 140, 115));
        g2.fillRect(500, 520, 32, 22);

        g2.setColor(new Color(65, 50, 40));
        g2.drawLine(505, 526, 525, 526);
        g2.drawLine(505, 532, 520, 532);
    }

    // ==========================================
    // ROOM ATMOSPHERE
    // ==========================================

    private void drawRoomAtmosphere(Graphics2D g2) {

        // DARK CORNERS
        g2.setColor(new Color(0, 0, 0, 45));

        g2.fillRect(32, 32, 100, 90);
        g2.fillRect(828, 32, 100, 90);
        g2.fillRect(32, 510, 100, 98);
        g2.fillRect(828, 510, 100, 98);

        // RED LIGHT NEAR WINDOW
        g2.setColor(new Color(150, 15, 30, 20));
        g2.fillOval(360, 120, 260, 140);

        // VIGNETTE
        GradientPaint shadow = new GradientPaint(
                0, 0, new Color(0, 0, 0, 75),
                0, 130, new Color(0, 0, 0, 0)
        );

        g2.setPaint(shadow);
        g2.fillRect(32, 32, 896, 130);
    }
}
