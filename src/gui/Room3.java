
package gui;

import model.InteractableObject;
import model.GameObjectCollection;
import model.InteractableObject.ObjectType;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Room3 {

    private final List<Rectangle> obstacles = new ArrayList<>();
    private final List<InteractableObject> objects = new ArrayList<>();
    private final GameObjectCollection<InteractableObject> objectCollection =
            new GameObjectCollection<>();

    public Room3() {
        createRoom();
        createObjects();

        for (InteractableObject object : objects) {
            objectCollection.put(object.getName(), object);
        }
    }

    // ==========================================
    // COLLISION - TETAP SAMA
    // ==========================================

    private void createRoom() {

        obstacles.add(new Rectangle(0, 0, 420, 32));
        obstacles.add(new Rectangle(540, 0, 420, 32));
        obstacles.add(new Rectangle(0, 0, 32, 640));
        obstacles.add(new Rectangle(928, 0, 32, 640));
        obstacles.add(new Rectangle(0, 608, 960, 32));

        obstacles.add(new Rectangle(85, 115, 150, 205));
        obstacles.add(new Rectangle(725, 115, 150, 205));
        obstacles.add(new Rectangle(340, 150, 260, 85));
        obstacles.add(new Rectangle(350, 390, 250, 95));
    }

    // ==========================================
    // INTERACTABLE OBJECTS - TETAP SAMA
    // ==========================================

    private void createObjects() {

        objects.add(new InteractableObject(
            "Berkas Pasien 019",
            "ARSIP PASIEN: 019\n\n"
            + "Nama pasien: tidak tercatat.\n"
            + "Tanggal masuk: 19 Oktober.\n\n"
            + "Catatan dokter: Subjek menunjukkan ingatan "
            + "yang terpecah. Ia terus menyebut sebuah kamar "
            + "dan meminta agar eksperimen dihentikan.\n\n"
            + "Di bagian bawah tertulis: "
            + "'Jangan biarkan dia mengingat tahun itu.'",
            105, 145, 110, 55,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Foto Keluarga",
            "Sebuah foto keluarga yang sudah menguning.\n\n"
            + "Ada tiga orang di dalam foto, tetapi wajah "
            + "salah satunya dicoret dengan tinta hitam.\n\n"
            + "Di belakang foto tertulis angka: 19.",
            390, 165, 75, 48,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Rekaman Kaset",
            "Kamu menekan tombol PLAY. Suara seorang "
            + "perempuan terdengar putus-putus:\n\n"
            + "'...empat kali percobaan... jangan percaya "
            + "pada dokter... kalau kau mendengar ini, "
            + "berarti mereka menghapus ingatanmu lagi.'\n\n"
            + "Angka 4 ditulis pada label kaset.",
            510, 165, 70, 48,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Jurnal Peneliti",
            "JURNAL PENELITI - HALAMAN TERAKHIR\n\n"
            + "Eksperimen akan dipindahkan ke ruang berikutnya. "
            + "Subjek mulai mengingat identitas aslinya.\n\n"
            + "'Foto itu adalah satu-satunya bukti. "
            + "Tahun kejadian: 1984.'\n\n"
            + "Angka terakhir yang kamu butuhkan adalah 8.",
            390, 410, 100, 48,
            ObjectType.NOTE
        ));

        objects.add(new InteractableObject(
            "Pintu Arsip",
            "Pintu besi menuju lorong berikutnya terkunci "
            + "oleh panel angka empat digit.\n\n"
            + "Semua petunjuk harus disatukan.",
            420, 0, 120, 75,
            ObjectType.DOOR
        ));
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

    public void draw(Graphics2D g, boolean unlocked) {

        drawFloor(g);
        drawFloorDetails(g);
        drawWalls(g, unlocked);
        drawPipes(g);
        drawShelves(g);
        drawCabinetDetails(g);
        drawTables(g);
        drawComputer(g);
        drawWallDocuments(g);
        drawLights(g, unlocked);
        drawAtmosphere(g);
    }

    // ==========================================
    // FLOOR
    // ==========================================

    private void drawFloor(Graphics2D g) {

        GradientPaint floor = new GradientPaint(
            0, 32, new Color(48, 43, 45),
            0, 608, new Color(20, 22, 27)
        );

        g.setPaint(floor);
        g.fillRect(0, 32, 960, 576);

        // LANTAI BETON
        for (int y = 32; y < 608; y += 48) {

            for (int x = 32; x < 928; x += 64) {

                g.setColor(new Color(52, 48, 50));
                g.fillRect(x, y, 62, 46);

                g.setColor(new Color(25, 25, 29));
                g.drawRect(x, y, 62, 46);
            }
        }

        // JALUR TENGAH
        g.setColor(new Color(72, 57, 53, 35));
        g.fillRect(270, 250, 420, 340);

        g.setColor(new Color(110, 85, 68, 35));
        g.drawRect(278, 258, 404, 324);
    }

    // ==========================================
    // FLOOR DETAILS
    // ==========================================

    private void drawFloorDetails(Graphics2D g) {

        // NODA LANTAI
        g.setColor(new Color(8, 9, 13, 130));

        g.fillOval(265, 520, 180, 35);
        g.fillOval(630, 480, 100, 30);
        g.fillOval(280, 350, 75, 22);
        g.fillOval(770, 420, 95, 30);

        // RETAKAN BETON
        g.setColor(new Color(15, 16, 20));
        g.setStroke(new BasicStroke(2));

        g.drawLine(300, 300, 320, 315);
        g.drawLine(320, 315, 310, 340);
        g.drawLine(310, 340, 330, 355);

        g.drawLine(650, 520, 670, 535);
        g.drawLine(670, 535, 660, 555);

        g.drawLine(830, 365, 850, 380);
        g.drawLine(850, 380, 840, 400);

        // SERPIHAN KERTAS
        g.setColor(new Color(150, 135, 110));

        g.fillPolygon(
            new int[]{300, 315, 310, 295},
            new int[]{465, 470, 482, 476},
            4
        );

        g.fillPolygon(
            new int[]{650, 667, 662, 645},
            new int[]{300, 305, 318, 313},
            4
        );

        // SALURAN DRAINASE
        g.setColor(new Color(12, 15, 18));
        g.fillRect(600, 550, 65, 35);

        g.setColor(new Color(95, 95, 91));
        g.drawRect(600, 550, 65, 35);

        for (int x = 608; x < 660; x += 10) {
            g.drawLine(x, 555, x, 580);
        }

        g.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // WALLS
    // ==========================================

    private void drawWalls(Graphics2D g, boolean unlocked) {

        g.setColor(new Color(18, 19, 25));

        g.fillRect(0, 0, 420, 32);
        g.fillRect(540, 0, 420, 32);
        g.fillRect(0, 0, 32, 640);
        g.fillRect(928, 0, 32, 640);
        g.fillRect(0, 608, 960, 32);

        // DETAIL DINDING
        g.setColor(new Color(65, 57, 57));

        for (int x = 40; x < 920; x += 110) {
            g.drawRect(x, 3, 100, 25);
        }

        // PINTU ARSIP
        g.setColor(new Color(80, 65, 58));
        g.fillRect(420, 0, 120, 32);

        g.setColor(new Color(145, 110, 83));
        g.drawRect(423, 2, 114, 27);

        g.setColor(new Color(35, 35, 39));
        g.fillRect(430, 5, 100, 23);

        // PANEL PINTU
        g.setColor(new Color(18, 23, 25));
        g.fillRect(518, 8, 15, 18);

        g.setColor(unlocked
            ? new Color(75, 220, 115)
            : new Color(205, 40, 40)
        );

        g.fillOval(522, 12, 7, 7);

        g.setColor(new Color(130, 112, 91));
        g.drawLine(32, 32, 928, 32);
    }

    // ==========================================
    // PIPES AND VENTILATION
    // ==========================================

    private void drawPipes(Graphics2D g) {

        // PIPA ATAS
        g.setColor(new Color(54, 61, 65));
        g.fillRect(45, 52, 870, 12);

        g.setColor(new Color(120, 116, 105));
        g.drawLine(45, 53, 915, 53);

        // PENYANGGA PIPA
        g.setColor(new Color(85, 80, 75));

        for (int x = 90; x < 900; x += 150) {
            g.fillRect(x, 47, 7, 23);
        }

        // PIPA VERTIKAL KIRI
        g.setColor(new Color(65, 70, 72));
        g.fillRect(48, 65, 12, 120);

        // PIPA VERTIKAL KANAN
        g.fillRect(895, 65, 12, 140);

        // SAMBUNGAN PIPA
        g.setColor(new Color(125, 105, 85));
        g.fillRect(43, 150, 22, 8);
        g.fillRect(890, 150, 22, 8);

        // VENTILASI
        g.setColor(new Color(25, 28, 31));
        g.fillRect(380, 78, 180, 35);

        g.setColor(new Color(105, 105, 100));
        g.drawRect(380, 78, 180, 35);

        for (int x = 390; x < 555; x += 15) {
            g.drawLine(x, 83, x, 108);
        }
    }

    // ==========================================
    // ARCHIVE SHELVES
    // ==========================================

    private void drawShelves(Graphics2D g) {

        drawShelf(g, 85, 115, 150, 205);
        drawShelf(g, 725, 115, 150, 205);

        Random random = new Random(12);

        for (int side = 0; side < 2; side++) {

            int sx = side == 0 ? 98 : 738;

            for (int row = 0; row < 3; row++) {

                for (int i = 0; i < 5; i++) {

                    int x = sx + i * 25;
                    int y = 132 + row * 61;

                    Color fileColor = new Color(
                        65 + random.nextInt(40),
                        43 + random.nextInt(25),
                        35 + random.nextInt(20)
                    );

                    // MAP ARSIP
                    g.setColor(fileColor);
                    g.fillRect(x, y, 18, 43);

                    g.setColor(new Color(20, 20, 23));
                    g.drawRect(x, y, 18, 43);

                    // LABEL
                    g.setColor(new Color(180, 157, 118));
                    g.fillRect(x + 3, y + 8, 12, 8);

                    g.setColor(new Color(70, 53, 43));
                    g.drawLine(x + 4, y + 12, x + 14, y + 12);

                    // GARIS DETAIL MAP
                    g.setColor(new Color(30, 26, 25));
                    g.drawLine(x + 4, y + 25, x + 14, y + 25);
                }
            }
        }

        // NOMOR RAK
        g.setFont(new Font("Monospaced", Font.BOLD, 10));

        g.setColor(new Color(190, 160, 110));
        g.drawString("ARCHIVE A", 105, 108);
        g.drawString("ARCHIVE B", 745, 108);
    }

    private void drawShelf(Graphics2D g, int x, int y, int w, int h) {

        // BAYANGAN
        g.setColor(new Color(5, 6, 9, 180));
        g.fillRect(x + 5, y + 6, w, h);

        // BADAN RAK
        g.setColor(new Color(24, 26, 31));
        g.fillRect(x, y, w, h);

        // FRAME
        g.setColor(new Color(115, 105, 91));
        g.setStroke(new BasicStroke(3));
        g.drawRect(x, y, w, h);

        // PAPAN RAK
        for (int yy = y + 58; yy < y + h; yy += 61) {

            g.setColor(new Color(105, 91, 75));
            g.fillRect(x + 5, yy, w - 10, 5);

            g.setColor(new Color(25, 25, 28));
            g.drawLine(x + 5, yy + 5, x + w - 5, yy + 5);
        }

        // LABEL BESI
        g.setColor(new Color(155, 130, 95));
        g.fillRect(x + 8, y + 8, w - 16, 8);

        g.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // CABINET DETAILS
    // ==========================================

    private void drawCabinetDetails(Graphics2D g) {

        // LEMARI BESI DI AREA KIRI BAWAH
        g.setColor(new Color(23, 25, 29));
        g.fillRect(65, 385, 115, 105);

        g.setColor(new Color(110, 108, 99));
        g.drawRect(65, 385, 115, 105);

        g.setColor(new Color(48, 49, 50));
        g.fillRect(73, 393, 99, 88);

        // PINTU LEMARI
        g.setColor(new Color(105, 100, 88));
        g.drawRect(80, 400, 38, 74);
        g.drawRect(126, 400, 38, 74);

        // HANDLE
        g.setColor(new Color(175, 148, 99));
        g.fillRect(111, 430, 4, 13);
        g.fillRect(127, 430, 4, 13);

        // LABEL PASIEN
        g.setColor(new Color(180, 155, 115));
        g.fillRect(85, 405, 27, 10);

        g.setColor(new Color(40, 30, 25));
        g.setFont(new Font("Monospaced", Font.BOLD, 7));
        g.drawString("019", 89, 413);
    }

    // ==========================================
    // TABLES
    // ==========================================

    private void drawTables(Graphics2D g) {

        // MEJA PEMERIKSAAN
        g.setColor(new Color(12, 13, 17, 180));
        g.fillRect(345, 157, 260, 85);

        g.setColor(new Color(47, 37, 35));
        g.fillRect(340, 150, 260, 85);

        g.setColor(new Color(125, 88, 62));
        g.fillRect(345, 155, 250, 72);

        g.setColor(new Color(35, 28, 29));
        g.drawRect(345, 155, 250, 72);

        // TEPI LOGAM
        g.setColor(new Color(135, 112, 85));
        g.drawLine(345, 155, 595, 155);

        // BERKAS FOTO
        g.setColor(new Color(190, 177, 143));
        g.fillRect(390, 165, 75, 48);

        g.setColor(new Color(75, 54, 45));
        g.drawRect(390, 165, 75, 48);

        // DETAIL FOTO
        g.setColor(new Color(75, 90, 85));
        g.fillRect(395, 170, 65, 35);

        g.setColor(new Color(170, 155, 130));
        g.fillOval(414, 174, 12, 12);

        g.setColor(new Color(55, 58, 55));
        g.fillRect(400, 188, 55, 14);

        // KASET
        g.setColor(new Color(20, 22, 25));
        g.fillRect(510, 165, 70, 48);

        g.setColor(new Color(145, 130, 100));
        g.drawRect(510, 165, 70, 48);

        g.setColor(new Color(75, 78, 80));
        g.fillOval(520, 174, 15, 15);
        g.fillOval(554, 174, 15, 15);

        g.setColor(new Color(15, 16, 18));
        g.fillOval(524, 178, 7, 7);
        g.fillOval(558, 178, 7, 7);

        g.drawLine(535, 181, 554, 181);

        // MEJA JURNAL
        g.setColor(new Color(12, 13, 17, 180));
        g.fillRect(355, 398, 250, 95);

        g.setColor(new Color(39, 31, 29));
        g.fillRect(350, 390, 250, 95);

        g.setColor(new Color(112, 78, 57));
        g.fillRect(355, 395, 240, 82);

        g.setColor(new Color(38, 30, 28));
        g.drawRect(355, 395, 240, 82);

        // JURNAL
        g.setColor(new Color(187, 166, 124));
        g.fillRect(390, 410, 100, 48);

        g.setColor(new Color(61, 47, 39));
        g.drawRect(390, 410, 100, 48);

        g.setColor(new Color(80, 57, 43));
        for (int y = 420; y < 451; y += 8) {
            g.drawLine(398, y, 480, y);
        }

        // PENA
        g.setColor(new Color(25, 25, 30));
        g.setStroke(new BasicStroke(4));
        g.drawLine(520, 425, 555, 410);

        g.setColor(new Color(170, 145, 90));
        g.drawLine(520, 425, 555, 410);

        g.setStroke(new BasicStroke(1));
    }

    // ==========================================
    // RESEARCH COMPUTER
    // ==========================================

    private void drawComputer(Graphics2D g) {

        // MEJA KOMPUTER KECIL
        g.setColor(new Color(25, 27, 30));
        g.fillRect(650, 385, 120, 85);

        g.setColor(new Color(110, 100, 85));
        g.drawRect(650, 385, 120, 85);

        // MONITOR
        g.setColor(new Color(15, 18, 21));
        g.fillRect(665, 350, 95, 65);

        g.setColor(new Color(115, 120, 110));
        g.drawRect(665, 350, 95, 65);

        // LAYAR
        g.setColor(new Color(5, 25, 24));
        g.fillRect(672, 357, 81, 48);

        // TEKS LAYAR
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(new Color(80, 210, 145));

        g.drawString("SUBJECT 019", 677, 370);
        g.drawString("MEMORY LOG", 677, 381);
        g.drawString("ACCESS DENIED", 677, 393);

        // KAKI MONITOR
        g.setColor(new Color(100, 105, 100));
        g.fillRect(704, 415, 17, 10);

        // KEYBOARD
        g.setColor(new Color(30, 33, 35));
        g.fillRect(680, 433, 65, 15);

        g.setColor(new Color(115, 110, 100));

        for (int x = 685; x < 740; x += 9) {
            g.drawLine(x, 436, x, 445);
        }

        // LAMPU KOMPUTER
        g.setColor(new Color(70, 220, 125));
        g.fillOval(746, 455, 5, 5);
    }

    // ==========================================
    // DOCUMENTS ON WALL
    // ==========================================

    private void drawWallDocuments(Graphics2D g) {

        drawDocument(g, 270, 95, 42, 55);
        drawDocument(g, 325, 95, 42, 55);
        drawDocument(g, 590, 95, 42, 55);

        // FOTO EKSPERIMEN
        g.setColor(new Color(35, 34, 37));
        g.fillRect(785, 365, 85, 65);

        g.setColor(new Color(145, 115, 85));
        g.drawRect(785, 365, 85, 65);

        g.setColor(new Color(75, 68, 65));
        g.fillRect(793, 373, 69, 48);

        // SILUET FOTO
        g.setColor(new Color(25, 24, 28));
        g.fillOval(815, 377, 22, 22);
        g.fillRect(808, 397, 37, 20);

        // CORETAN MERAH
        g.setColor(new Color(160, 30, 35));
        g.setStroke(new BasicStroke(3));
        g.drawLine(793, 373, 862, 421);

        g.setStroke(new BasicStroke(1));
    }

    private void drawDocument(Graphics2D g, int x, int y, int w, int h) {

        g.setColor(new Color(145, 130, 105));
        g.fillRect(x, y, w, h);

        g.setColor(new Color(65, 55, 48));
        g.drawRect(x, y, w, h);

        g.setColor(new Color(75, 60, 50));

        for (int yy = y + 12; yy < y + h - 5; yy += 9) {
            g.drawLine(x + 5, yy, x + w - 5, yy);
        }
    }

    // ==========================================
    // LIGHTS
    // ==========================================

    private void drawLights(Graphics2D g, boolean unlocked) {

        // LAMPU DARURAT
        g.setColor(new Color(65, 12, 17));
        g.fillRect(45, 80, 38, 15);

        g.setColor(new Color(220, 35, 35));
        g.fillOval(56, 83, 12, 9);

        // CAHAYA MERAH
        g.setColor(new Color(200, 15, 25, 30));
        g.fillOval(25, 75, 150, 110);

        // LAMPU ATAS
        g.setColor(new Color(80, 72, 55));
        g.fillRect(460, 32, 40, 9);

        g.setColor(new Color(185, 155, 95, 90));
        g.fillOval(435, 38, 90, 30);

        // LAMPU KOMPUTER
        g.setColor(new Color(65, 190, 115, 45));
        g.fillOval(650, 330, 125, 110);

        // INDIKATOR PINTU
        g.setColor(unlocked
            ? new Color(60, 200, 100)
            : new Color(190, 35, 35)
        );

        g.fillOval(525, 10, 8, 8);
    }

    // ==========================================
    // ATMOSPHERE
    // ==========================================

    private void drawAtmosphere(Graphics2D g) {

        // BAYANGAN SUDUT
        g.setColor(new Color(0, 0, 0, 55));

        g.fillRect(32, 32, 110, 90);
        g.fillRect(818, 32, 110, 90);
        g.fillRect(32, 500, 110, 108);
        g.fillRect(818, 500, 110, 108);

        // BAYANGAN DINDING ATAS
        GradientPaint shadow = new GradientPaint(
            0, 32, new Color(0, 0, 0, 90),
            0, 180, new Color(0, 0, 0, 0)
        );

        g.setPaint(shadow);
        g.fillRect(32, 32, 896, 150);

        // BORDER TIPIS
        g.setColor(new Color(130, 35, 40, 45));
        g.drawRect(32, 32, 896, 576);

        g.setStroke(new BasicStroke(1));
    }
}
