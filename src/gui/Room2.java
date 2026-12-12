
package gui;

import model.InteractableObject;
import model.GameObjectCollection;
import model.InteractableObject.ObjectType;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Room2 {

    private List<Rectangle> obstacles;
    private List<InteractableObject> interactableObjects;
    private final GameObjectCollection<InteractableObject> objectCollection =
            new GameObjectCollection<>();

    public Room2() {

        obstacles = new ArrayList<>();
        interactableObjects = new ArrayList<>();

        createRoom();
        createInteractableObjects();

        for (InteractableObject object : interactableObjects) {
            objectCollection.put(object.getName(), object);
        }
    }

    // ==========================================
    // COLLISION
    // ==========================================

    private void createRoom() {

        obstacles.add(new Rectangle(0, 0, 960, 32));
        obstacles.add(new Rectangle(0, 0, 32, 640));
        obstacles.add(new Rectangle(928, 0, 32, 640));

        obstacles.add(new Rectangle(0, 608, 420, 32));
        obstacles.add(new Rectangle(540, 608, 420, 32));

        // GENERATOR
        obstacles.add(new Rectangle(120, 145, 170, 125));

        // RAK BESI
        obstacles.add(new Rectangle(710, 110, 115, 220));

        // MEJA KERJA
        obstacles.add(new Rectangle(390, 340, 180, 75));
    }

    // ==========================================
    // INTERACTABLE OBJECTS
    // ==========================================

    private void createInteractableObjects() {

        interactableObjects.add(
            new InteractableObject(
                "Generator Tua",
                "Generator utama ruangan ini mati. "
                + "Panel kontrolnya membutuhkan sekring pengganti.",
                120, 145, 170, 125,
                ObjectType.FURNITURE
            )
        );

        interactableObjects.add(
            new InteractableObject(
                "Radio Rusak",
                "Radio tua itu mengeluarkan suara statis. "
                + "Di antara gangguan suara, terdengar bisikan: "
                + "\"Jangan biarkan lampu padam... "
                + "mereka bergerak ketika semuanya gelap.\"",
                310, 140, 95, 55,
                ObjectType.FURNITURE
            )
        );

        interactableObjects.add(
            new InteractableObject(
                "Sekring Cadangan",
                "Sebuah sekring cadangan yang masih bisa digunakan.",
                730, 195, 28, 45,
                ObjectType.ITEM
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

    // ==========================================
    // DRAW ROOM
    // ==========================================

    public void draw(
            Graphics2D g2,
            boolean generatorRepaired,
            boolean hasFuse) {

        drawFloor(g2);
        drawFloorDetails(g2);
        drawWalls(g2);
        drawWallDecorations(g2);
        drawPipes(g2);
        drawCables(g2);
        drawFurniture(g2, generatorRepaired, hasFuse);
        drawWarningLights(g2, generatorRepaired);
        drawAtmosphere(g2);
    }

    // ==========================================
    // FLOOR
    // ==========================================

    private void drawFloor(Graphics2D g2) {

        GradientPaint floor = new GradientPaint(
                0, 32, new Color(65, 68, 67),
                0, 608, new Color(29, 33, 34)
        );

        g2.setPaint(floor);
        g2.fillRect(0, 32, 960, 576);

        // CONCRETE TILES
        for (int y = 32; y < 608; y += 48) {

            for (int x = 32; x < 928; x += 64) {

                g2.setColor(new Color(48, 53, 53));
                g2.fillRect(x, y, 62, 46);

                g2.setColor(new Color(25, 29, 30));
                g2.drawRect(x, y, 62, 46);

                g2.setColor(new Color(100, 105, 100, 25));

                g2.drawLine(
                        x + 8, y + 12,
                        x + 35, y + 12
                );
            }
        }
    }

    // ==========================================
    // FLOOR DETAILS
    // ==========================================

    private void drawFloorDetails(Graphics2D g2) {

        // OIL STAINS
        g2.setColor(new Color(12, 15, 16, 150));

        g2.fillOval(330, 225, 90, 28);
        g2.fillOval(600, 470, 120, 35);
        g2.fillOval(70, 450, 65, 22);

        // CRACKS
        g2.setColor(new Color(17, 20, 21));
        g2.setStroke(new BasicStroke(2));

        g2.drawLine(350, 300, 365, 315);
        g2.drawLine(365, 315, 355, 335);

        g2.drawLine(600, 520, 620, 535);
        g2.drawLine(620, 535, 610, 550);

        g2.drawLine(850, 390, 835, 410);

        // METAL DEBRIS
        g2.setColor(new Color(100, 105, 100));

        g2.fillRect(335, 490, 12, 5);
        g2.fillRect(360, 500, 8, 6);
        g2.fillRect(620, 270, 9, 5);
        g2.fillRect(875, 550, 12, 5);

        // FLOOR DRAIN
        g2.setColor(new Color(20, 24, 25));
        g2.fillRect(590, 550, 65, 35);

        g2.setColor(new Color(95, 100, 100));
        g2.drawRect(590, 550, 65, 35);

        for (int x = 598; x < 650; x += 10) {
            g2.drawLine(x, 555, x, 580);
        }

        g2.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // WALLS
    // ==========================================

    private void drawWalls(Graphics2D g2) {

        g2.setColor(new Color(22, 28, 30));

        g2.fillRect(0, 0, 960, 32);
        g2.fillRect(0, 0, 32, 640);
        g2.fillRect(928, 0, 32, 640);

        g2.fillRect(0, 608, 420, 32);
        g2.fillRect(540, 608, 420, 32);

        // WALL METAL PANELS
        g2.setColor(new Color(55, 62, 63));

        for (int x = 40; x < 920; x += 110) {
            g2.drawRect(x, 3, 100, 25);
        }

        // BOTTOM WALL DETAILS
        g2.setColor(new Color(75, 85, 80));
        g2.drawRect(420, 590, 120, 18);

        g2.setColor(new Color(140, 65, 45));
        g2.drawLine(430, 598, 530, 598);

        // WALL STRIPES
        g2.setColor(new Color(145, 85, 35));

        g2.fillRect(35, 34, 885, 3);
        g2.fillRect(35, 604, 885, 3);
    }

    // ==========================================
    // WALL DECORATIONS
    // ==========================================

    private void drawWallDecorations(Graphics2D g2) {

        // ELECTRICAL CONTROL PANEL
        g2.setColor(new Color(20, 25, 27));
        g2.fillRect(420, 48, 160, 75);

        g2.setColor(new Color(110, 120, 115));
        g2.drawRect(420, 48, 160, 75);

        // PANEL SCREEN
        g2.setColor(new Color(8, 22, 20));
        g2.fillRect(432, 58, 80, 38);

        g2.setColor(new Color(60, 180, 120));
        g2.drawString("POWER", 440, 73);
        g2.drawString("SYSTEM", 440, 87);

        // PANEL BUTTONS
        g2.setColor(new Color(180, 40, 35));
        g2.fillOval(530, 60, 12, 12);

        g2.setColor(new Color(210, 170, 60));
        g2.fillOval(550, 60, 12, 12);

        g2.setColor(new Color(90, 100, 100));
        g2.fillRect(530, 82, 32, 7);

        // WARNING SIGN
        g2.setColor(new Color(150, 95, 30));
        g2.fillRect(760, 45, 95, 45);

        g2.setColor(new Color(25, 24, 20));
        g2.drawRect(760, 45, 95, 45);

        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        g2.drawString("DANGER", 779, 63);
        g2.drawString("HIGH VOLTAGE", 765, 78);

        // WALL SCRATCHES
        g2.setColor(new Color(10, 14, 16));
        g2.drawLine(70, 50, 85, 67);
        g2.drawLine(85, 67, 76, 82);

        g2.drawLine(620, 48, 635, 65);
        g2.drawLine(635, 65, 627, 79);
    }

    // ==========================================
    // INDUSTRIAL PIPES
    // ==========================================

    private void drawPipes(Graphics2D g2) {

        // HORIZONTAL PIPE
        g2.setColor(new Color(52, 60, 60));
        g2.fillRect(35, 75, 340, 13);

        g2.setColor(new Color(115, 125, 115));
        g2.drawLine(35, 77, 375, 77);

        // PIPE SUPPORTS
        g2.setColor(new Color(90, 95, 90));

        for (int x = 70; x < 375; x += 80) {
            g2.fillRect(x, 70, 7, 25);
        }

        // VERTICAL PIPE
        g2.setColor(new Color(60, 70, 70));
        g2.fillRect(600, 32, 13, 180);

        g2.setColor(new Color(125, 115, 85));
        g2.fillRect(596, 175, 21, 18);

        // PIPE JOINTS
        g2.setColor(new Color(125, 130, 120));
        g2.fillRect(596, 90, 21, 5);
        g2.fillRect(596, 140, 21, 5);

        // LOWER PIPE
        g2.setColor(new Color(55, 65, 65));
        g2.fillRect(600, 300, 13, 180);
    }

    // ==========================================
    // ELECTRICAL CABLES
    // ==========================================

    private void drawCables(Graphics2D g2) {

        // CABLE SHADOW
        g2.setColor(new Color(10, 12, 13));

        g2.setStroke(new BasicStroke(
                7,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.drawLine(290, 245, 340, 280);
        g2.drawLine(340, 280, 340, 390);
        g2.drawLine(340, 390, 390, 420);

        // RED CABLE
        g2.setColor(new Color(115, 30, 27));
        g2.setStroke(new BasicStroke(3));

        g2.drawLine(290, 245, 340, 280);
        g2.drawLine(340, 280, 340, 390);
        g2.drawLine(340, 390, 390, 420);

        // YELLOW CABLE
        g2.setColor(new Color(150, 110, 35));

        g2.drawLine(570, 400, 625, 440);
        g2.drawLine(625, 440, 700, 440);

        // BLACK CABLE
        g2.setColor(new Color(15, 17, 18));
        g2.setStroke(new BasicStroke(5));

        g2.drawLine(825, 350, 870, 375);
        g2.drawLine(870, 375, 870, 445);

        g2.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // FURNITURE
    // ==========================================

    private void drawFurniture(
            Graphics2D g2,
            boolean generatorRepaired,
            boolean hasFuse) {

        drawGenerator(g2, generatorRepaired);
        drawRadio(g2);
        drawMetalShelf(g2, hasFuse, generatorRepaired);
        drawWorkbench(g2);
        drawToolbox(g2);
    }

    // ==========================================
    // GENERATOR
    // ==========================================

    private void drawGenerator(
            Graphics2D g2,
            boolean generatorRepaired) {

        // SHADOW
        g2.setColor(new Color(5, 8, 9, 180));
        g2.fillRect(125, 155, 175, 125);

        // MAIN BODY
        g2.setColor(new Color(35, 43, 42));
        g2.fillRect(120, 145, 170, 125);

        // METAL BORDER
        g2.setColor(new Color(125, 130, 115));
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(123, 148, 164, 119);

        // TOP ENGINE
        g2.setColor(new Color(75, 83, 75));
        g2.fillRect(132, 155, 145, 17);

        g2.setColor(new Color(30, 35, 34));
        g2.drawRect(132, 155, 145, 17);

        // ENGINE VENTS
        g2.setColor(new Color(20, 25, 25));

        for (int x = 140; x < 265; x += 12) {
            g2.fillRect(x, 180, 6, 42);
        }

        // RED WARNING STRIPE
        g2.setColor(new Color(145, 48, 35));
        g2.fillRect(130, 225, 145, 7);

        // CONTROL PANEL
        g2.setColor(new Color(24, 29, 30));
        g2.fillRect(145, 235, 115, 25);

        g2.setColor(new Color(100, 110, 105));
        g2.drawRect(145, 235, 115, 25);

        // INDICATOR
        g2.setColor(
                generatorRepaired
                ? new Color(75, 230, 115)
                : new Color(210, 45, 35)
        );

        g2.fillOval(225, 180, 22, 22);

        g2.setColor(new Color(170, 145, 85));
        g2.drawOval(222, 177, 28, 28);

        // CONTROL BUTTONS
        g2.setColor(new Color(185, 40, 35));
        g2.fillOval(155, 241, 9, 9);

        g2.setColor(new Color(200, 170, 65));
        g2.fillOval(172, 241, 9, 9);

        g2.setColor(new Color(80, 180, 110));
        g2.fillOval(189, 241, 9, 9);

        // METAL FEET
        g2.setColor(new Color(20, 23, 24));
        g2.fillRect(130, 265, 20, 9);
        g2.fillRect(260, 265, 20, 9);

        // REPAIRED LIGHT
        if (generatorRepaired) {

            g2.setColor(new Color(70, 220, 110, 45));
            g2.fillOval(195, 150, 95, 90);
        }

        g2.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // RADIO
    // ==========================================

    private void drawRadio(Graphics2D g2) {

        // RADIO SHADOW
        g2.setColor(new Color(5, 7, 8, 150));
        g2.fillRect(315, 145, 95, 40);

        // BODY
        g2.setColor(new Color(22, 25, 28));
        g2.fillRect(310, 140, 95, 38);

        g2.setColor(new Color(145, 120, 75));
        g2.drawRect(310, 140, 95, 38);

        // SPEAKER
        g2.setColor(new Color(65, 70, 70));
        g2.fillRect(320, 148, 35, 23);

        g2.setColor(new Color(20, 23, 25));

        for (int x = 323; x < 352; x += 5) {
            g2.drawLine(x, 150, x, 169);
        }

        // FREQUENCY SCREEN
        g2.setColor(new Color(5, 30, 28));
        g2.fillRect(360, 147, 20, 15);

        g2.setColor(new Color(70, 200, 130));
        g2.drawLine(362, 155, 367, 150);
        g2.drawLine(367, 150, 371, 158);
        g2.drawLine(371, 158, 377, 151);

        // RED LIGHT
        g2.setColor(new Color(200, 35, 35));
        g2.fillOval(385, 150, 9, 9);

        // ANTENNA
        g2.setColor(new Color(130, 135, 125));
        g2.drawLine(390, 140, 400, 125);
    }

    // ==========================================
    // METAL SHELF
    // ==========================================

    private void drawMetalShelf(
            Graphics2D g2,
            boolean hasFuse,
            boolean generatorRepaired) {

        // SHADOW
        g2.setColor(new Color(5, 7, 8, 180));
        g2.fillRect(715, 115, 115, 220);

        // SHELF BODY
        g2.setColor(new Color(34, 40, 42));
        g2.fillRect(710, 110, 115, 220);

        // FRAME
        g2.setColor(new Color(125, 130, 125));
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(715, 115, 105, 210);

        // SHELF LAYERS
        g2.drawLine(715, 180, 820, 180);
        g2.drawLine(715, 250, 820, 250);

        // BOX 1
        g2.setColor(new Color(100, 65, 42));
        g2.fillRect(730, 130, 35, 35);

        g2.setColor(new Color(45, 35, 30));
        g2.drawRect(730, 130, 35, 35);

        // BOX 2
        g2.setColor(new Color(60, 75, 78));
        g2.fillRect(775, 195, 28, 45);

        g2.setColor(new Color(130, 140, 130));
        g2.drawRect(775, 195, 28, 45);

        // TOOLBOX
        g2.setColor(new Color(115, 65, 45));
        g2.fillRect(735, 270, 65, 35);

        g2.setColor(new Color(35, 30, 28));
        g2.drawRect(735, 270, 65, 35);

        // SPARE FUSE
        if (!hasFuse && !generatorRepaired) {

            g2.setColor(new Color(210, 180, 95));
            g2.fillRect(738, 205, 12, 30);

            g2.setColor(new Color(65, 70, 70));
            g2.fillRect(735, 205, 18, 5);
            g2.fillRect(735, 230, 18, 5);

            g2.setColor(new Color(255, 220, 130));
            g2.drawLine(744, 210, 744, 230);
        }

        g2.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // WORKBENCH
    // ==========================================

    private void drawWorkbench(Graphics2D g2) {

        // SHADOW
        g2.setColor(new Color(5, 6, 7, 180));
        g2.fillRect(395, 348, 180, 75);

        // TABLE
        g2.setColor(new Color(37, 34, 30));
        g2.fillRect(390, 340, 180, 75);

        // METAL BORDER
        g2.setColor(new Color(120, 105, 80));
        g2.drawRect(390, 340, 180, 75);

        // TOP SURFACE
        g2.setColor(new Color(95, 78, 60));
        g2.fillRect(395, 345, 170, 8);

        // DRAWERS
        g2.setColor(new Color(48, 50, 48));
        g2.fillRect(405, 365, 65, 35);
        g2.fillRect(480, 365, 75, 35);

        g2.setColor(new Color(130, 125, 110));
        g2.drawRect(405, 365, 65, 35);
        g2.drawRect(480, 365, 75, 35);

        // HANDLES
        g2.setColor(new Color(175, 145, 85));
        g2.fillRect(430, 379, 15, 4);
        g2.fillRect(510, 379, 15, 4);

        // PAPER
        g2.setColor(new Color(185, 175, 145));
        g2.fillRect(420, 325, 45, 25);

        g2.setColor(new Color(70, 65, 55));
        g2.drawLine(425, 331, 458, 331);
        g2.drawLine(425, 337, 452, 337);

        // SMALL TOOL
        g2.setColor(new Color(155, 155, 145));
        g2.fillRect(500, 325, 30, 7);
    }

    // ==========================================
    // TOOLBOX
    // ==========================================

    private void drawToolbox(Graphics2D g2) {

        // SMALL TOOLBOX
        g2.setColor(new Color(95, 45, 35));
        g2.fillRect(80, 370, 85, 55);

        g2.setColor(new Color(35, 30, 29));
        g2.drawRect(80, 370, 85, 55);

        g2.setColor(new Color(155, 110, 65));
        g2.fillRect(105, 365, 35, 8);

        // TOOL DETAILS
        g2.setColor(new Color(150, 150, 140));
        g2.fillRect(95, 385, 7, 22);

        g2.setColor(new Color(180, 135, 65));
        g2.fillRect(115, 385, 25, 5);
    }

    // ==========================================
    // WARNING LIGHTS
    // ==========================================

    private void drawWarningLights(
            Graphics2D g2,
            boolean generatorRepaired) {

        // EMERGENCY LIGHT
        g2.setColor(new Color(75, 15, 18));
        g2.fillRect(850, 45, 45, 20);

        g2.setColor(
                generatorRepaired
                ? new Color(65, 220, 100)
                : new Color(220, 35, 30)
        );

        g2.fillOval(860, 50, 10, 10);
        g2.fillOval(878, 50, 10, 10);

        // RED WARNING GLOW
        if (!generatorRepaired) {

            g2.setColor(new Color(200, 20, 20, 30));
            g2.fillOval(800, 55, 140, 100);
        }
    }

    // ==========================================
    // ATMOSPHERE
    // ==========================================

    private void drawAtmosphere(Graphics2D g2) {

        // DARK CORNERS
        g2.setColor(new Color(0, 0, 0, 45));

        g2.fillRect(32, 32, 120, 100);
        g2.fillRect(808, 32, 120, 100);
        g2.fillRect(32, 500, 120, 108);
        g2.fillRect(808, 500, 120, 108);

        // INDUSTRIAL SHADOW
        GradientPaint shadow = new GradientPaint(
                0, 32, new Color(0, 0, 0, 75),
                0, 180, new Color(0, 0, 0, 0)
        );

        g2.setPaint(shadow);
        g2.fillRect(32, 32, 896, 150);

        // RESTORE DEFAULT STROKE
        g2.setStroke(new BasicStroke(1));
    }
}
