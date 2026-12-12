
package gui;

import model.InteractableObject;
import model.GameObjectCollection;
import model.InteractableObject.ObjectType;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * ROOM 4 - THE TRUTH BEHIND THE DOOR
 * Laboratorium eksperimen rahasia Subject 019.
 */
public class Room4 {

    private final List<Rectangle> obstacles = new ArrayList<>();
    private final List<InteractableObject> objects = new ArrayList<>();
    private final GameObjectCollection<InteractableObject> objectCollection =
            new GameObjectCollection<>();

    public Room4() {

        // =====================================
        // COLLISION - TETAP SAMA DENGAN VERSI LAMA
        // =====================================

        obstacles.add(new Rectangle(0, 0, 420, 32));
        obstacles.add(new Rectangle(540, 0, 420, 32));
        obstacles.add(new Rectangle(0, 0, 32, 640));
        obstacles.add(new Rectangle(928, 0, 32, 640));

        obstacles.add(new Rectangle(0, 608, 420, 32));
        obstacles.add(new Rectangle(540, 608, 420, 32));

        obstacles.add(new Rectangle(75, 125, 145, 190));
        obstacles.add(new Rectangle(740, 125, 145, 190));

        obstacles.add(new Rectangle(350, 180, 260, 105));
        obstacles.add(new Rectangle(350, 405, 260, 100));

        obstacles.add(new Rectangle(75, 405, 145, 100));
        obstacles.add(new Rectangle(740, 405, 145, 100));

        // =====================================
        // OBJECT INTERACTION - TETAP SAMA
        // =====================================

        objects.add(new InteractableObject(
            "Tabung Eksperimen 019",
            "CONTAINMENT CHAMBER: 019\n\n"
            + "Tabung kaca ini berisi cairan yang sudah menghitam.\n\n"
            + "Pada bagian depan tertulis:\n"
            + "SUBJECT 019 - MEMORY SUPPRESSION.\n\n"
            + "Di bawah label terdapat tulisan tangan:\n"
            + "'Subjek masih hidup. Jangan biarkan dia keluar.'",
            105, 155, 85, 115,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Monitor Utama",
            "SYSTEM LOG - EXPERIMENT 019\n\n"
            + "Status: TERMINATED\n"
            + "Project initiation: 1984\n"
            + "Memory restoration: FAILED\n"
            + "Subject response: UNSTABLE\n\n"
            + "Catatan sistem:\n"
            + "'Subjek mulai mengingat kejadian sebelum eksperimen. "
            + "Prosedur penghapusan ingatan harus dilakukan kembali.'",
            385, 205, 85, 45,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Dokumen Rahasia",
            "CLASSIFIED DOCUMENT\n"
            + "PROJECT: LAST ROOM\n\n"
            + "Subjek 019 bukan pasien biasa.\n\n"
            + "Ia adalah satu-satunya subjek yang berhasil "
            + "bertahan setelah seluruh rangkaian eksperimen.\n\n"
            + "Identitas asli subjek sengaja dihapus dari seluruh arsip.\n\n"
            + "Catatan terakhir:\n"
            + "'Jika dia membaca dokumen ini, berarti ingatannya "
            + "telah kembali.'",
            765, 435, 95, 55,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Rekaman Terakhir Dokter",
            "FINAL AUDIO LOG - DR. ADRIAN\n\n"
            + "'Jika rekaman ini ditemukan, berarti semuanya sudah terlambat.'\n\n"
            + "'Kami tidak pernah berhasil mengendalikan eksperimen 019.'\n\n"
            + "'Anak itu mengingat semuanya. Dia tahu apa yang kami lakukan.'\n\n"
            + "'Dan sekarang... dia sudah berada di sini.'",
            510, 435, 85, 55,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Pintu Keluar",
            "EMERGENCY EXIT\n\n"
            + "Pintu darurat menuju bagian terakhir fasilitas.\n\n"
            + "Panel elektronik masih aktif dan membutuhkan "
            + "kode akses empat digit.\n\n"
            + "Temukan seluruh bukti sebelum mencoba membukanya.",
            420, 560, 120, 48,
            ObjectType.DOOR
        ));
        for (InteractableObject object : objects) {
            objectCollection.put(object.getName(), object);
        }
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

    // =====================================
    // MAIN DRAW
    // =====================================

    public void draw(Graphics2D g, boolean unlocked) {

        drawFloor(g);
        drawWalls(g, unlocked);
        drawObservationWindow(g);
        drawPipes(g);
        drawContainmentChambers(g);
        drawOperationTable(g);
        drawComputerDesk(g);
        drawCabinets(g);
        drawMedicalDetails(g);
        drawBloodAndDamage(g);
        drawLighting(g);
    }

    // =====================================
    // FLOOR
    // =====================================

    private void drawFloor(Graphics2D g) {

        g.setColor(new Color(20, 23, 29));
        g.fillRect(0, 0, 960, 640);

        // Lantai ubin laboratorium.
        for (int y = 32; y < 608; y += 32) {
            for (int x = 32; x < 928; x += 48) {

                g.setColor(new Color(29, 32, 39));
                g.fillRect(x, y, 46, 30);

                g.setColor(new Color(15, 18, 24));
                g.drawRect(x, y, 46, 30);
            }
        }

        // Jalur logam di lantai.
        g.setColor(new Color(65, 70, 78));
        g.fillRect(32, 330, 896, 5);

        g.setColor(new Color(10, 12, 17));
        g.fillRect(32, 336, 896, 3);

        // Noda gelap.
        g.setColor(new Color(0, 0, 0, 115));
        g.fillOval(260, 300, 440, 220);

        g.setColor(new Color(80, 15, 22, 35));
        g.fillRect(32, 32, 896, 576);

        // Garis peringatan lantai.
        g.setColor(new Color(180, 125, 35, 110));

        for (int x = 260; x < 700; x += 30) {
            g.drawLine(x, 350, x + 15, 365);
        }
    }

    // =====================================
    // WALLS
    // =====================================

    private void drawWalls(Graphics2D g, boolean unlocked) {

        g.setColor(new Color(12, 15, 21));

        g.fillRect(0, 0, 420, 32);
        g.fillRect(540, 0, 420, 32);

        g.fillRect(0, 0, 32, 640);
        g.fillRect(928, 0, 32, 640);

        g.fillRect(0, 608, 420, 32);
        g.fillRect(540, 608, 420, 32);

        // Lapisan dinding.
        g.setColor(new Color(48, 53, 62));
        g.fillRect(32, 32, 896, 15);

        g.setColor(new Color(75, 81, 91));
        g.drawRect(32, 32, 896, 576);

        // Panel dinding.
        for (int x = 50; x < 920; x += 110) {

            g.setColor(new Color(32, 37, 45));
            g.fillRect(x, 49, 85, 35);

            g.setColor(new Color(75, 80, 88));
            g.drawRect(x, 49, 85, 35);

            g.setColor(new Color(100, 30, 34));
            g.fillOval(x + 8, 60, 5, 5);
        }

        // Pintu masuk.
        g.setColor(new Color(65, 72, 81));
        g.fillRect(420, 0, 120, 32);

        g.setColor(new Color(125, 130, 138));
        g.drawRect(423, 2, 114, 27);

        g.setColor(new Color(190, 45, 45));
        g.fillRect(475, 10, 10, 8);

        // Pintu keluar.
        g.setColor(new Color(48, 53, 62));
        g.fillRect(420, 608, 120, 32);

        g.setColor(new Color(100, 105, 115));
        g.drawRect(420, 608, 120, 30);

        g.setColor(unlocked
            ? new Color(65, 220, 125)
            : new Color(220, 35, 40));

        g.fillOval(472, 616, 16, 10);

        // Panel pintu.
        g.setColor(new Color(80, 85, 95));
        g.fillRect(420, 560, 120, 48);

        g.setColor(new Color(130, 135, 145));
        g.drawRect(420, 560, 120, 48);

        g.setColor(unlocked
            ? new Color(40, 220, 120)
            : new Color(220, 35, 40));

        g.fillRect(466, 570, 28, 8);

        g.setColor(new Color(12, 15, 20));
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.drawString(unlocked ? "ACCESS GRANTED" : "LOCKED", 440, 593);
    }

    // =====================================
    // OBSERVATION WINDOW
    // =====================================

    private void drawObservationWindow(Graphics2D g) {

        // Bingkai kaca.
        g.setColor(new Color(8, 12, 18));
        g.fillRect(320, 100, 320, 55);

        g.setColor(new Color(90, 105, 115));
        g.drawRect(320, 100, 320, 55);

        // Kaca gelap.
        g.setColor(new Color(8, 22, 30));
        g.fillRect(327, 107, 306, 41);

        // Cahaya dari ruangan lain.
        g.setColor(new Color(65, 95, 105, 90));
        g.fillRect(330, 110, 300, 35);

        // Siluet di balik kaca.
        g.setColor(new Color(4, 7, 11));

        g.fillOval(462, 110, 25, 25);
        g.fillRoundRect(455, 130, 40, 18, 8, 8);

        // Pantulan kaca.
        g.setColor(new Color(150, 190, 195, 45));
        g.drawLine(340, 110, 410, 145);
        g.drawLine(350, 108, 420, 143);

        // Tulisan.
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(220, 55, 55));
        g.drawString("OBSERVATION ROOM", 420, 96);
    }

    // =====================================
    // PIPES
    // =====================================

    private void drawPipes(Graphics2D g) {

        // Pipa atas.
        g.setColor(new Color(50, 57, 66));
        g.fillRect(45, 100, 870, 9);

        g.setColor(new Color(105, 112, 120));
        g.drawLine(45, 100, 915, 100);

        // Pipa vertikal.
        g.setColor(new Color(65, 70, 78));
        g.fillRect(280, 32, 10, 100);
        g.fillRect(675, 32, 10, 100);

        // Sambungan pipa.
        g.setColor(new Color(115, 120, 125));
        g.fillRect(273, 65, 24, 9);
        g.fillRect(668, 65, 24, 9);

        // Pipa bawah.
        g.setColor(new Color(45, 50, 58));
        g.fillRect(45, 540, 870, 8);

        g.setColor(new Color(90, 95, 105));
        g.drawLine(45, 540, 915, 540);
    }

    // =====================================
    // CONTAINMENT CHAMBERS
    // =====================================

    private void drawContainmentChambers(Graphics2D g) {

        drawChamber(g, 75, 125, 145, 190, "019");
        drawChamber(g, 740, 125, 145, 190, "020");
    }

    private void drawChamber(
        Graphics2D g, int x, int y, int w, int h, String number
    ) {

        // Bayangan.
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(x - 7, y + 9, w + 14, h, 18, 18);

        // Rangka.
        g.setColor(new Color(48, 58, 69));
        g.fillRoundRect(x, y, w, h, 18, 18);

        g.setColor(new Color(125, 137, 145));
        g.drawRoundRect(x, y, w, h, 18, 18);

        // Kaca.
        g.setColor(new Color(13, 38, 48));
        g.fillRoundRect(x + 12, y + 12, w - 24, h - 24, 14, 14);

        // Cairan.
        g.setColor(new Color(17, 92, 78, 185));
        g.fillRoundRect(x + 17, y + 100, w - 34, h - 117, 10, 10);

        // Gelembung cairan.
        g.setColor(new Color(100, 220, 175, 110));

        for (int i = 0; i < 7; i++) {
            int bx = x + 28 + i * 12;
            int by = y + 120 + (i % 3) * 12;
            g.fillOval(bx, by, 5, 5);
        }

        // Kepala subjek.
        g.setColor(new Color(5, 9, 13, 230));
        g.fillOval(x + 48, y + 42, 48, 55);

        // Tubuh.
        g.fillRoundRect(x + 49, y + 92, 47, 67, 14, 14);

        // Tangan.
        g.setStroke(new BasicStroke(5));
        g.drawLine(x + 55, y + 110, x + 36, y + 145);
        g.drawLine(x + 90, y + 110, x + 109, y + 145);
        g.setStroke(new BasicStroke(1));

        // Pantulan kaca.
        g.setColor(new Color(160, 220, 225, 75));
        g.fillRect(x + 21, y + 20, 5, h - 45);
        g.fillRect(x + w - 27, y + 25, 3, h - 55);

        // Lampu indikator.
        g.setColor(new Color(220, 35, 40));
        g.fillOval(x + 12, y + 5, 10, 10);

        g.setColor(new Color(180, 185, 180));
        g.fillRect(x + 25, y + h - 9, w - 50, 4);

        // Label.
        g.setColor(new Color(220, 50, 50));
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.drawString("SUBJECT " + number, x + 28, y + h + 15);
    }

    // =====================================
    // OPERATION TABLE
    // =====================================

    private void drawOperationTable(Graphics2D g) {

        // Bayangan meja.
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRoundRect(345, 190, 270, 105, 12, 12);

        // Rangka.
        g.setColor(new Color(45, 51, 60));
        g.fillRoundRect(350, 180, 260, 105, 10, 10);

        g.setColor(new Color(125, 132, 140));
        g.drawRoundRect(350, 180, 260, 105, 10, 10);

        // Permukaan.
        g.setColor(new Color(70, 76, 84));
        g.fillRoundRect(360, 188, 240, 87, 8, 8);

        // Kasur operasi.
        g.setColor(new Color(30, 35, 42));
        g.fillRoundRect(410, 198, 140, 65, 8, 8);

        g.setColor(new Color(115, 120, 125));
        g.drawRoundRect(410, 198, 140, 65, 8, 8);

        // Bantal.
        g.setColor(new Color(85, 90, 95));
        g.fillRoundRect(420, 205, 35, 20, 5, 5);

        // Tali pengikat.
        g.setColor(new Color(135, 135, 130));
        g.fillRect(455, 200, 7, 60);
        g.fillRect(495, 200, 7, 60);

        // Noda.
        g.setColor(new Color(100, 15, 22, 170));
        g.fillOval(475, 220, 55, 20);

        // Lampu operasi.
        g.setColor(new Color(65, 72, 82));
        g.fillRect(465, 145, 30, 35);

        g.setColor(new Color(190, 42, 45));
        g.fillOval(445, 135, 70, 18);

        g.setColor(new Color(255, 65, 60, 100));
        g.fillOval(450, 137, 60, 12);

        // Kaki meja.
        g.setColor(new Color(30, 34, 40));
        g.fillRect(365, 280, 12, 16);
        g.fillRect(580, 280, 12, 16);
    }

    // =====================================
    // COMPUTER DESK
    // =====================================

    private void drawComputerDesk(Graphics2D g) {

        // Bayangan.
        g.setColor(new Color(0, 0, 0, 140));
        g.fillRect(345, 415, 270, 95);

        // Meja.
        g.setColor(new Color(38, 43, 52));
        g.fillRect(350, 405, 260, 100);

        g.setColor(new Color(105, 110, 120));
        g.drawRect(350, 405, 260, 100);

        // Permukaan.
        g.setColor(new Color(62, 67, 77));
        g.fillRect(355, 410, 250, 85);

        // Monitor.
        drawMonitor(g, 380, 425);
        drawMonitor(g, 490, 425);

        // Keyboard.
        g.setColor(new Color(12, 15, 20));
        g.fillRoundRect(430, 470, 65, 13, 3, 3);

        g.setColor(new Color(105, 110, 115));
        g.drawRoundRect(430, 470, 65, 13, 3, 3);

        // Kabel monitor.
        g.setColor(new Color(12, 13, 17));
        g.drawLine(415, 468, 415, 490);
        g.drawLine(525, 468, 525, 490);
    }

    private void drawMonitor(Graphics2D g, int x, int y) {

        g.setColor(new Color(7, 10, 15));
        g.fillRoundRect(x, y, 75, 43, 4, 4);

        g.setColor(new Color(125, 130, 138));
        g.drawRoundRect(x, y, 75, 43, 4, 4);

        // Layar merah.
        g.setColor(new Color(95, 12, 19));
        g.fillRect(x + 5, y + 5, 65, 30);

        g.setColor(new Color(255, 55, 55));
        g.setFont(new Font("Monospaced", Font.BOLD, 7));
        g.drawString("SYSTEM ERROR", x + 9, y + 17);

        g.setColor(new Color(255, 125, 105));
        g.drawString("019", x + 29, y + 28);

        // Lampu monitor.
        g.setColor(new Color(50, 230, 110));
        g.fillOval(x + 33, y + 38, 5, 5);
    }

    // =====================================
    // CABINETS
    // =====================================

    private void drawCabinets(Graphics2D g) {

        drawCabinet(g, 75, 405);
        drawCabinet(g, 740, 405);
    }

    private void drawCabinet(Graphics2D g, int x, int y) {

        g.setColor(new Color(15, 19, 25));
        g.fillRect(x, y, 145, 100);

        g.setColor(new Color(65, 72, 82));
        g.fillRect(x + 5, y + 5, 135, 90);

        g.setColor(new Color(125, 130, 138));
        g.drawRect(x + 5, y + 5, 135, 90);

        // Laci.
        for (int i = 0; i < 3; i++) {

            int ly = y + 12 + i * 26;

            g.setColor(new Color(42, 48, 57));
            g.fillRect(x + 12, ly, 120, 22);

            g.setColor(new Color(110, 115, 125));
            g.drawRect(x + 12, ly, 120, 22);

            g.setColor(new Color(180, 180, 175));
            g.fillRect(x + 65, ly + 8, 12, 4);
        }

        // Label lemari.
        g.setColor(new Color(190, 40, 45));
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.drawString("MEDICAL", x + 48, y - 5);
    }

    // =====================================
    // MEDICAL DETAILS
    // =====================================

    private void drawMedicalDetails(Graphics2D g) {

        // Kotak peringatan kiri.
        g.setColor(new Color(65, 15, 20));
        g.fillRect(245, 175, 70, 55);

        g.setColor(new Color(160, 50, 50));
        g.drawRect(245, 175, 70, 55);

        g.setColor(new Color(235, 65, 60));
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.drawString("WARNING", 252, 193);

        g.setColor(new Color(190, 180, 165));
        g.setFont(new Font("Monospaced", Font.PLAIN, 7));
        g.drawString("BIOHAZARD", 250, 210);
        g.drawString("LEVEL 04", 255, 220);

        // Kotak listrik kanan.
        g.setColor(new Color(40, 46, 54));
        g.fillRect(650, 175, 65, 65);

        g.setColor(new Color(110, 120, 130));
        g.drawRect(650, 175, 65, 65);

        g.setColor(new Color(215, 165, 45));
        g.fillPolygon(
            new int[]{680, 668, 686, 674},
            new int[]{185, 210, 210, 225},
            4
        );

        // Lampu peringatan.
        g.setColor(new Color(150, 25, 30));
        g.fillRect(430, 55, 100, 18);

        g.setColor(new Color(255, 55, 50));
        g.fillRect(438, 59, 84, 5);

        g.setColor(new Color(180, 180, 175));
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.drawString("EXPERIMENT ACTIVE", 438, 86);

        // Ventilasi.
        g.setColor(new Color(35, 40, 47));
        g.fillRect(790, 55, 90, 40);

        g.setColor(new Color(105, 110, 118));
        g.drawRect(790, 55, 90, 40);

        for (int i = 0; i < 5; i++) {
            g.drawLine(800, 62 + i * 7, 870, 62 + i * 7);
        }
    }

    // =====================================
    // BLOOD AND DAMAGE
    // =====================================

    private void drawBloodAndDamage(Graphics2D g) {

        Random random = new Random(19);

        g.setColor(new Color(100, 15, 22, 155));

        for (int i = 0; i < 24; i++) {

            int x = 250 + random.nextInt(450);
            int y = 310 + random.nextInt(250);

            g.fillOval(
                x,
                y,
                3 + random.nextInt(6),
                3 + random.nextInt(5)
            );
        }

        // Retakan lantai.
        g.setColor(new Color(8, 10, 14));

        g.drawLine(270, 390, 290, 410);
        g.drawLine(290, 410, 280, 435);
        g.drawLine(280, 435, 305, 455);

        g.drawLine(660, 365, 680, 385);
        g.drawLine(680, 385, 665, 410);
        g.drawLine(665, 410, 700, 430);

        // Bekas goresan di dinding.
        g.setColor(new Color(100, 25, 30, 130));

        for (int i = 0; i < 5; i++) {
            g.drawLine(
                220 + i * 9,
                120,
                225 + i * 9,
                145
            );
        }
    }

    // =====================================
    // LIGHTING AND SHADOWS
    // =====================================

    private void drawLighting(Graphics2D g) {

        // Bayangan sudut ruangan.
        g.setColor(new Color(0, 0, 0, 90));

        g.fillOval(25, 25, 190, 115);
        g.fillOval(745, 25, 190, 115);

        g.fillOval(25, 500, 190, 110);
        g.fillOval(745, 500, 190, 110);

        // Cahaya merah di sekitar lampu darurat.
        g.setColor(new Color(180, 20, 25, 35));
        g.fillOval(370, 35, 220, 100);

        // Garis cahaya di lantai.
        g.setColor(new Color(120, 15, 25, 20));
        g.fillOval(300, 280, 360, 180);
    }
}
