
package gui;

import controller.InputController;
import model.Character;
import model.InteractableObject;
import model.InteractableObject.ObjectType;
import model.Inventory;
import model.SaveSlot;
import dao.SaveSlotDAO;
import exception.DatabaseException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Properties;
import service.GameObjectCollisionService;
import service.LightingEffect;
import service.AudioManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener {

    private Character player;
    private InputController input;
    private Timer gameLoop;

    private Room1 room1;
    private Room2 room2;
    private Room3 room3;
    private Room4 room4;

    private List<Rectangle> obstacles;
    private List<InteractableObject> interactableObjects;

    private InteractableObject nearbyObject;
    private final GameObjectCollisionService collisionService =
            new GameObjectCollisionService();

    private LightingEffect lighting;

    private Inventory inventory;
    
    private boolean doorUnlocked = false;
    private static final String DOOR_CODE = "030712";

    private boolean interactWasPressed = false;

    private boolean roomTwo = false;
private boolean roomThree = false;
private boolean roomFour = false;

private boolean archiveDoorUnlocked = false;
private boolean finalDoorUnlocked = false;

private boolean room4JumpscareTriggered = false;

private static final String FINAL_DOOR_CODE = "1984";
    private boolean generatorRepaired = false;
    
    private int shakeTimer = 0;
    private int flickerTimer = 0;
    
    private StoryEvent storyEvent;
    
    private AudioManager audioManager;
    private Runnable returnToMenuAction;
    private boolean gameFinished = false;
    private boolean journalJumpscareTriggered = false;

    public GamePanel() {
        this(null);
    }

    public GamePanel(Runnable returnToMenuAction) {
        this.returnToMenuAction = returnToMenuAction;

        setPreferredSize(new Dimension(960, 640));
        setBackground(new Color(25, 20, 20));
        setFocusable(true);

        // Membuat karakter
        player = new Character(460, 490);

        // Membuat kontrol keyboard
        input = new InputController(this);

        // Membuat efek pencahayaan
        lighting = new LightingEffect();
        
        storyEvent = new StoryEvent();

        // Membuat inventory
        inventory = new Inventory();

        // Membuat kedua ruangan
        room1 = new Room1();
        room2 = new Room2();
        room3 = new Room3();
        room4 = new Room4();
        
        audioManager = new AudioManager();

        // Memulai permainan di Room 1
        loadRoom1();

        // Mendaftarkan tombol I dan ESC
        setupInventoryKey();
        setupPauseKey();

        // Game loop
        gameLoop = new Timer(16, this);
    }

    // Memuat Room 1
    private void loadRoom1() {
        obstacles = room1.getObstacles();
        interactableObjects = room1.getInteractableObjects();
    }

    // Memuat Room 2
    private void loadRoom2() {
        obstacles = room2.getObstacles();
        interactableObjects = room2.getInteractableObjects();
    }

    private void enterThirdRoom() {
        input.clearPressedKeys();
        roomTwo = false;
        roomThree = true;
        nearbyObject = null;
        interactWasPressed = false;
        player = new Character(460, 545);
        loadRoom3();
        storyEvent.show("The memories were never yours to forget...", 260);
        audioManager.playOnce("/audio/horror.wav");
        repaint();
    }

    private void loadRoom3() {
        obstacles = room3.getObstacles();
        interactableObjects = room3.getInteractableObjects();
    }
private void enterFourthRoom() {

    input.clearPressedKeys();

    roomTwo = false;
    roomThree = false;
    roomFour = true;

    nearbyObject = null;
    interactWasPressed = false;

    player = new Character(460, 45);

    loadRoom4();

    storyEvent.show(
        "THE EXPERIMENT WAS NEVER OVER...",
        300
    );

    audioManager.playOnce("/audio/horror.wav");

    repaint();
}
    // Berpindah dari kamar pertama ke ruang perawatan
    private void enterSecondRoom() {

        input.clearPressedKeys();
        roomTwo = true;
        nearbyObject = null;
        interactWasPressed = false;

        player = new Character(460, 520);
        loadRoom2();

        repaint();
    }
    
    private void loadRoom4() {
    obstacles = room4.getObstacles();
    interactableObjects = room4.getInteractableObjects();
}

    // Kembali ke kamar pertama
    private void returnToFirstRoom() {

        input.clearPressedKeys();
        roomTwo = false;
        roomThree = false;
        roomFour = false;
        nearbyObject = null;
        interactWasPressed = false;

        player = new Character(460, 45);
        loadRoom1();

        repaint();
    }

    // Mendaftarkan tombol I untuk membuka inventory
    private void setupInventoryKey() {

        getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        ).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_I, 0, false),
            "OPEN_INVENTORY"
        );

        getActionMap().put(
            "OPEN_INVENTORY",
            new AbstractAction() {

                @Override
                public void actionPerformed(ActionEvent e) {
                    openInventory();
                }
            }
        );
    }

    // Mendaftarkan tombol ESC untuk pause
    private void setupPauseKey() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            "PAUSE_GAME"
        );

        getActionMap().put("PAUSE_GAME", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showPauseMenu();
            }
        });
    }

    // Menampilkan menu pause
    private void showPauseMenu() {
        if (gameFinished || !gameLoop.isRunning()) {
            return;
        }

        gameLoop.stop();
        input.clearPressedKeys();
        audioManager.stopFootsteps();
        audioManager.stopAmbient();

        int choice = HorrorDialog.showPause(this);

        if (choice == 0 || choice == -1) {
            resumeAfterPause();
        } else if (choice == 1) {
            saveProgressFromPause();
            resumeAfterPause();
        } else if (choice == 2) {
            loadProgressFromPause();
        } else if (choice == 3) {
            audioManager.stopAll();
            if (returnToMenuAction != null) returnToMenuAction.run();
        } else if (choice == 4) {
            audioManager.stopAll();
            System.exit(0);
        }
    }

    private void resumeAfterPause() {
        audioManager.playLoop("/audio/ambience.wav");
        gameLoop.start();
        requestFocusInWindow();
    }

    /** Menyimpan kondisi permainan saat ini ke slot MySQL. */
    private void saveProgressFromPause() {
        String slotName = HorrorDialog.askSlotName(this);
        if (slotName == null || slotName.trim().isEmpty()) return;
        try {
            new SaveSlotDAO().save(slotName.trim(), currentRoomName(), createSaveData());
            HorrorDialog.message(this, "SAVE BERHASIL", "Progress berhasil disimpan ke slot: " + slotName.trim(), false);
        } catch (DatabaseException ex) {
            HorrorDialog.message(this, "DATABASE ERROR", ex.getMessage(), true);
        }
    }

    /** Memilih salah satu slot dan memulihkan seluruh state permainan. */
    private void loadProgressFromPause() {
        try {
            java.util.List<SaveSlot> slots = new SaveSlotDAO().findAll();
            if (slots.isEmpty()) {
                HorrorDialog.message(this, "LOAD PROGRESS", "Belum ada progress yang tersimpan.", false);
                resumeAfterPause();
                return;
            }
            SaveSlot selected = HorrorDialog.chooseSave(this, slots);
            if (selected == null) { resumeAfterPause(); return; }
            restoreSaveData(selected.getStateData());
            gameLoop.start();
            audioManager.playLoop("/audio/ambience.wav");
            requestFocusInWindow();
            repaint();
        } catch (DatabaseException ex) {
            HorrorDialog.message(this, "DATABASE ERROR", ex.getMessage(), true);
            resumeAfterPause();
        } catch (IOException ex) {
            HorrorDialog.message(this, "SAVE DATA ERROR", "Data save tidak dapat dibaca: " + ex.getMessage(), true);
            resumeAfterPause();
        }
    }

    private String currentRoomName() {
        if (roomFour) return "Room 4";
        if (roomThree) return "Room 3";
        if (roomTwo) return "Room 2";
        return "Room 1";
    }

    private String createSaveData() throws DatabaseException {
        Properties p = new Properties();
        p.setProperty("room", currentRoomName());
        p.setProperty("player.x", String.valueOf(player.getX()));
        p.setProperty("player.y", String.valueOf(player.getY()));
        p.setProperty("doorUnlocked", String.valueOf(doorUnlocked));
        p.setProperty("archiveDoorUnlocked", String.valueOf(archiveDoorUnlocked));
        p.setProperty("finalDoorUnlocked", String.valueOf(finalDoorUnlocked));
        p.setProperty("generatorRepaired", String.valueOf(generatorRepaired));
        p.setProperty("room4JumpscareTriggered", String.valueOf(room4JumpscareTriggered));
        p.setProperty("journalJumpscareTriggered", String.valueOf(journalJumpscareTriggered));
        p.setProperty("gameFinished", String.valueOf(gameFinished));
        int i = 0;
        for (String item : inventory.getItems()) p.setProperty("inventory." + i++, item);
        p.setProperty("inventory.count", String.valueOf(i));
        putObjectStates(p, "r1", room1.getInteractableObjects());
        putObjectStates(p, "r2", room2.getInteractableObjects());
        putObjectStates(p, "r3", room3.getInteractableObjects());
        putObjectStates(p, "r4", room4.getInteractableObjects());
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            p.store(out, "THE LAST ROOM SAVE DATA");
            return java.util.Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException ex) { throw new DatabaseException("Gagal membentuk data save.", ex); }
    }

    private void putObjectStates(Properties p, String prefix, List<InteractableObject> objects) {
        for (InteractableObject object : objects) {
            String key = prefix + ".object." + java.util.Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(object.getName().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            p.setProperty(key, String.valueOf(object.isInspected()));
        }
    }

    private void restoreSaveData(String encoded) throws IOException {
        Properties p = new Properties();
        p.load(new ByteArrayInputStream(java.util.Base64.getDecoder().decode(encoded)));
        inventory.clear();
        int count = Integer.parseInt(p.getProperty("inventory.count", "0"));
        for (int i = 0; i < count; i++) inventory.addItem(p.getProperty("inventory." + i, ""));
        doorUnlocked = Boolean.parseBoolean(p.getProperty("doorUnlocked", "false"));
        archiveDoorUnlocked = Boolean.parseBoolean(p.getProperty("archiveDoorUnlocked", "false"));
        finalDoorUnlocked = Boolean.parseBoolean(p.getProperty("finalDoorUnlocked", "false"));
        generatorRepaired = Boolean.parseBoolean(p.getProperty("generatorRepaired", "false"));
        room4JumpscareTriggered = Boolean.parseBoolean(p.getProperty("room4JumpscareTriggered", "false"));
        journalJumpscareTriggered = Boolean.parseBoolean(p.getProperty("journalJumpscareTriggered", "false"));
        gameFinished = Boolean.parseBoolean(p.getProperty("gameFinished", "false"));
        roomTwo = "Room 2".equals(p.getProperty("room"));
        roomThree = "Room 3".equals(p.getProperty("room"));
        roomFour = "Room 4".equals(p.getProperty("room"));
        if (roomFour) loadRoom4(); else if (roomThree) loadRoom3(); else if (roomTwo) loadRoom2(); else loadRoom1();
        player = new Character(Integer.parseInt(p.getProperty("player.x", "460")),
                Integer.parseInt(p.getProperty("player.y", "490")));
        restoreObjectStates(p, "r1", room1.getInteractableObjects());
        restoreObjectStates(p, "r2", room2.getInteractableObjects());
        restoreObjectStates(p, "r3", room3.getInteractableObjects());
        restoreObjectStates(p, "r4", room4.getInteractableObjects());
        nearbyObject = null;
        interactWasPressed = false;
        input.clearPressedKeys();
        shakeTimer = 0;
        flickerTimer = 0;
        repaint();
    }

    private void restoreObjectStates(Properties p, String prefix, List<InteractableObject> objects) {
        for (InteractableObject object : objects) {
            String key = prefix + ".object." + java.util.Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(object.getName().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            object.setInspected(Boolean.parseBoolean(p.getProperty(key, "false")));
        }
    }

    // Mengembalikan seluruh progres ke kondisi awal
    private void resetGame() {
        gameLoop.stop();
        audioManager.stopAll();

        doorUnlocked = false;
        roomTwo = false;
        roomThree = false;
        archiveDoorUnlocked = false;
        generatorRepaired = false;
        gameFinished = false;
        interactWasPressed = false;
        shakeTimer = 0;
        flickerTimer = 0;

        inventory.clear();
        storyEvent = new StoryEvent();
        input.clearPressedKeys();

        player = new Character(460, 490);
        nearbyObject = null;
        loadRoom1();
        repaint();
        roomFour = false;
finalDoorUnlocked = false;
room4JumpscareTriggered = false;
journalJumpscareTriggered = false;
    }

    // Menampilkan ending ketika pemain berhasil keluar
   


private void finishGame() {

    if (gameFinished) {
        return;
    }

    gameFinished = true;
    gameLoop.stop();
    input.clearPressedKeys();
    audioManager.stopAll();

    audioManager.playOnce("/audio/horror.wav");

    // ADEGAN 1 - KEMBALI KE RUANGAN TERAKHIR
    showHorrorMessage(
        "THE LAST ROOM",
        "WELCOME BACK, SUBJECT 019",
        "Pintu tertutup perlahan di belakangmu.\n\n"
        + "Ruangan itu terasa sangat familiar.\n"
        + "Sebuah kursi operasi berada tepat di tengah.\n\n"
        + "Di hadapanmu terdapat sebuah monitor tua.\n"
        + "Monitor itu menyala dan menampilkan satu pesan:\n\n"
        + "\"SUBJECT 019 HAS RETURNED.\"\n\n"
        + "Tiba-tiba seluruh ingatanmu kembali."
    );

    // ADEGAN 2 - IDENTITAS TERUNGKAP
    showHorrorMessage(
        "IDENTITY REVEALED",
        "YOU ARE SUBJECT 019",
        "Kamu akhirnya memahami semuanya.\n\n"
        + "Kamu bukan orang yang kebetulan terjebak "
        + "di fasilitas ini.\n\n"
        + "Kamu adalah pasien yang selama ini dicari "
        + "oleh para peneliti.\n\n"
        + "Eksperimen penghapusan ingatan dilakukan "
        + "untuk membuatmu melupakan seluruh kejadian.\n\n"
        + "Namun ingatanmu berhasil kembali.\n\n"
        + "\"Mereka menghapus masa laluku... "
        + "tetapi tidak bisa menghapus kebenaran.\""
    );

    // ADEGAN 3 - PILIHAN TERAKHIR
    int choice = showFinalDecisionDialog();

    if (choice == 0) {

        // TRUE ENDING
        audioManager.playOnce("/audio/horror.wav");

        showTrueEnding();

    } else {

        // BAD ENDING
        audioManager.playOnce("/audio/horror.wav");

        showBadEnding();
    }

    // ADEGAN 4 - FINAL SCREEN
    showFinalEndDialog(choice);
}



// =============================================
// FINAL DECISION - UPLOAD OR IGNORE
// =============================================

private int showFinalDecisionDialog() {

    final int[] result = {1};

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(this),
        "FINAL AUTHORIZATION",
        Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(700, 460);
    dialog.setLocationRelativeTo(this);

    Color bg = new Color(7, 9, 14);
    Color panel = new Color(17, 20, 27);
    Color red = new Color(190, 48, 52);
    Color green = new Color(55, 175, 115);

    JPanel main = new JPanel(new BorderLayout());
    main.setBackground(bg);
    main.setBorder(
        BorderFactory.createLineBorder(red, 2)
    );

    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(new Color(48, 13, 19));
    header.setBorder(
        BorderFactory.createEmptyBorder(18, 25, 18, 25)
    );

    JLabel system = new JLabel(
        "▣ CENTRAL SYSTEM  /  AUTHORIZATION"
    );

    system.setForeground(new Color(245, 185, 180));
    system.setFont(
        new Font("Monospaced", Font.BOLD, 13)
    );

    JLabel warning = new JLabel("● FINAL DECISION");
    warning.setForeground(red);
    warning.setFont(
        new Font("Monospaced", Font.BOLD, 10)
    );

    header.add(system, BorderLayout.WEST);
    header.add(warning, BorderLayout.EAST);

    JPanel content = new JPanel();
    content.setLayout(
        new BoxLayout(content, BoxLayout.Y_AXIS)
    );
    content.setBackground(bg);
    content.setBorder(
        BorderFactory.createEmptyBorder(35, 40, 25, 40)
    );

    JLabel title = new JLabel("EXPERIMENT DATA DETECTED");
    title.setForeground(Color.WHITE);
    title.setFont(
        new Font("Serif", Font.BOLD, 27)
    );
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel subtitle = new JLabel(
        "SUBJECT 019  /  FINAL AUTHORIZATION REQUIRED"
    );
    subtitle.setForeground(red);
    subtitle.setFont(
        new Font("Monospaced", Font.BOLD, 10)
    );
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

    JTextArea description = new JTextArea(
        "Seluruh data eksperimen SUBJECT 019 telah ditemukan.\n\n"
        + "File berisi identitas pasien, catatan penelitian, "
        + "dan bukti seluruh aktivitas fasilitas.\n\n"
        + "Sistem membutuhkan keputusan terakhir darimu.\n"
        + "Tindakan ini tidak dapat dibatalkan."
    );

    description.setEditable(false);
    description.setFocusable(false);
    description.setLineWrap(true);
    description.setWrapStyleWord(true);
    description.setBackground(panel);
    description.setForeground(new Color(220, 220, 215));
    description.setFont(
        new Font("Monospaced", Font.PLAIN, 12)
    );
    description.setBorder(
        BorderFactory.createEmptyBorder(20, 20, 20, 20)
    );

    JPanel info = new JPanel(new BorderLayout());
    info.setBackground(panel);
    info.setBorder(
        BorderFactory.createLineBorder(
            new Color(75, 80, 90)
        )
    );
    info.add(description, BorderLayout.CENTER);

    JLabel question = new JLabel(
        "WHAT WILL YOU DO WITH THE TRUTH?"
    );

    question.setForeground(
        new Color(190, 170, 135)
    );
    question.setFont(
        new Font("Monospaced", Font.BOLD, 12)
    );
    question.setAlignmentX(Component.CENTER_ALIGNMENT);

    content.add(title);
    content.add(Box.createVerticalStrut(10));
    content.add(subtitle);
    content.add(Box.createVerticalStrut(25));
    content.add(info);
    content.add(Box.createVerticalStrut(25));
    content.add(question);

    JPanel choices = new JPanel(
        new GridLayout(1, 2, 18, 0)
    );

    choices.setBackground(bg);
    choices.setBorder(
        BorderFactory.createEmptyBorder(10, 35, 30, 35)
    );

    JButton upload = new JButton(
        "<html><center>UPLOAD DATA<br>"
        + "<font size='2'>REVEAL THE TRUTH</font></center></html>"
    );

    JButton ignore = new JButton(
        "<html><center>IGNORE DATA<br>"
        + "<font size='2'>ERASE THE EVIDENCE</font></center></html>"
    );

    upload.setBackground(new Color(32, 83, 65));
    upload.setForeground(Color.WHITE);

    ignore.setBackground(new Color(75, 30, 35));
    ignore.setForeground(Color.WHITE);

    for (JButton b : new JButton[]{upload, ignore}) {

        b.setFont(
            new Font("Monospaced", Font.BOLD, 13)
        );

        b.setFocusPainted(false);

        b.setBorder(
            BorderFactory.createLineBorder(
                new Color(110, 115, 120), 1
            )
        );

        b.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );
    }

    upload.addActionListener(e -> {
        result[0] = 0;
        dialog.dispose();
    });

    ignore.addActionListener(e -> {
        result[0] = 1;
        dialog.dispose();
    });

    choices.add(upload);
    choices.add(ignore);

    main.add(header, BorderLayout.NORTH);
    main.add(content, BorderLayout.CENTER);
    main.add(choices, BorderLayout.SOUTH);

    dialog.setContentPane(main);
    dialog.setVisible(true);

    return result[0];
}



// =============================================
// FINAL END SCREEN
// =============================================

private void showFinalEndDialog(int endingChoice) {

    boolean trueEnding = endingChoice == 0;

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(this),
        "THE LAST ROOM - END",
        Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(650, 430);
    dialog.setLocationRelativeTo(this);

    Color bg = new Color(5, 7, 11);

    Color accent = trueEnding
        ? new Color(65, 205, 125)
        : new Color(205, 55, 55);

    JPanel main = new JPanel(new BorderLayout());
    main.setBackground(bg);
    main.setBorder(
        BorderFactory.createLineBorder(accent, 2)
    );

    JPanel content = new JPanel();
    content.setLayout(
        new BoxLayout(content, BoxLayout.Y_AXIS)
    );
    content.setBackground(bg);
    content.setBorder(
        BorderFactory.createEmptyBorder(55, 35, 35, 35)
    );

    JLabel top = new JLabel(
        trueEnding
            ? "ENDING 01  /  TRUE ENDING"
            : "ENDING 02  /  BAD ENDING"
    );

    top.setForeground(accent);
    top.setFont(
        new Font("Monospaced", Font.BOLD, 12)
    );
    top.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel title = new JLabel(
        trueEnding
            ? "THE TRUTH REVEALED"
            : "THE LAST SECRET"
    );

    title.setForeground(Color.WHITE);
    title.setFont(
        new Font("Serif", Font.BOLD, 36)
    );
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel subtitle = new JLabel(
        "THE LAST ROOM"
    );

    subtitle.setForeground(accent);
    subtitle.setFont(
        new Font("Monospaced", Font.BOLD, 15)
    );
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel message = new JLabel(
        "<html><center>"
        + (
            trueEnding
                ? "The truth is finally free.<br>"
                  + "But the experiment continues..."
                : "The evidence has disappeared.<br>"
                  + "But they are still watching."
          )
        + "<br><br>"
        + "<i>Your memories will never be the same.</i>"
        + "</center></html>"
    );

    message.setForeground(
        new Color(160, 165, 170)
    );

    message.setFont(
        new Font("Serif", Font.PLAIN, 16)
    );

    message.setAlignmentX(Component.CENTER_ALIGNMENT);

    content.add(top);
    content.add(Box.createVerticalStrut(20));
    content.add(title);
    content.add(Box.createVerticalStrut(12));
    content.add(subtitle);
    content.add(Box.createVerticalStrut(35));
    content.add(message);

    JPanel buttons = new JPanel(
        new FlowLayout(FlowLayout.CENTER, 18, 20)
    );

    buttons.setBackground(bg);

    JButton menu = new JButton("RETURN TO MENU");
    JButton exit = new JButton("EXIT GAME");

    menu.setBackground(new Color(45, 48, 56));
    menu.setForeground(Color.WHITE);

    exit.setBackground(new Color(80, 30, 35));
    exit.setForeground(Color.WHITE);

    for (JButton b : new JButton[]{menu, exit}) {

        b.setFont(
            new Font("Monospaced", Font.BOLD, 11)
        );

        b.setFocusPainted(false);

        b.setBorder(
            BorderFactory.createLineBorder(accent, 1)
        );

        b.setPreferredSize(
            new Dimension(190, 42)
        );

        b.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );
    }

    menu.addActionListener(e -> {

        dialog.dispose();

        if (returnToMenuAction != null) {
            returnToMenuAction.run();
        }
    });

    exit.addActionListener(e -> {
        audioManager.stopAll();
        System.exit(0);
    });

    buttons.add(menu);
    buttons.add(exit);

    main.add(content, BorderLayout.CENTER);
    main.add(buttons, BorderLayout.SOUTH);

    dialog.setContentPane(main);
    dialog.setVisible(true);
}



private String showSecurityCodeDialog() {

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(this),
        "FINAL SECURITY TERMINAL",
        Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(500, 310);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(new BorderLayout());

    Color background = new Color(12, 14, 18);
    Color panelColor = new Color(23, 25, 31);
    Color red = new Color(170, 35, 45);
    Color textColor = new Color(225, 225, 225);

    JPanel main = new JPanel(new BorderLayout(15, 15));
    main.setBackground(background);
    main.setBorder(BorderFactory.createLineBorder(red, 2));
    main.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(red, 2),
        BorderFactory.createEmptyBorder(20, 25, 20, 25)
    ));

    // HEADER
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(background);

    JLabel title = new JLabel("  FINAL SECURITY TERMINAL");
    title.setForeground(red);
    title.setFont(new Font("Monospaced", Font.BOLD, 17));

    JLabel status = new JLabel("SYSTEM LOCKED");
    status.setForeground(new Color(220, 65, 65));
    status.setFont(new Font("Monospaced", Font.BOLD, 11));

    header.add(title, BorderLayout.WEST);
    header.add(status, BorderLayout.EAST);

    // CONTENT
    JPanel content = new JPanel();
    content.setBackground(panelColor);
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setBorder(BorderFactory.createEmptyBorder(20, 18, 20, 18));

    JLabel warning = new JLabel("⚠ AUTHORIZATION REQUIRED");
    warning.setForeground(red);
    warning.setFont(new Font("Monospaced", Font.BOLD, 13));

    JLabel instruction = new JLabel("Masukkan kode akses empat digit:");
    instruction.setForeground(textColor);
    instruction.setFont(new Font("Segoe UI", Font.BOLD, 14));

    JTextField codeField = new JTextField();
    codeField.setFont(new Font("Monospaced", Font.BOLD, 25));
    codeField.setForeground(new Color(220, 55, 55));
    codeField.setBackground(new Color(8, 10, 13));
    codeField.setCaretColor(Color.WHITE);
    codeField.setHorizontalAlignment(JTextField.CENTER);
    codeField.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(100, 35, 40)),
        BorderFactory.createEmptyBorder(8, 10, 8, 10)
    ));

    JLabel hint = new JLabel("WARNING: UNAUTHORIZED ACCESS WILL BE DENIED");
    hint.setForeground(new Color(130, 130, 130));
    hint.setFont(new Font("Monospaced", Font.PLAIN, 10));

    content.add(warning);
    content.add(Box.createVerticalStrut(18));
    content.add(instruction);
    content.add(Box.createVerticalStrut(10));
    content.add(codeField);
    content.add(Box.createVerticalStrut(12));
    content.add(hint);

    // BUTTONS
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
    buttons.setBackground(background);

    JButton cancelButton = new JButton("BATAL");
    JButton confirmButton = new JButton("VERIFIKASI");

    JButton[] buttonList = {cancelButton, confirmButton};

    for (JButton button : buttonList) {
        button.setFont(new Font("Monospaced", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(45, 35, 40));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(red));
        button.setPreferredSize(new Dimension(125, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    String[] result = {null};

    confirmButton.addActionListener(e -> {
        result[0] = codeField.getText().trim();
        dialog.dispose();
    });

    cancelButton.addActionListener(e -> dialog.dispose());

    codeField.addActionListener(e -> confirmButton.doClick());

    buttons.add(cancelButton);
    buttons.add(confirmButton);

    main.add(header, BorderLayout.NORTH);
    main.add(content, BorderLayout.CENTER);
    main.add(buttons, BorderLayout.SOUTH);

    dialog.add(main);
    dialog.getRootPane().setDefaultButton(confirmButton);

    dialog.setVisible(true);

    return result[0];
}


    // Memulai game
    public void startGame() {

        resetGame();
        requestFocusInWindow();

        if (!gameLoop.isRunning()) {
            gameLoop.start();
        }
        audioManager.playLoop("/audio/ambience.wav");
    }

    // Menghentikan game
    public void stopGame() {
        gameLoop.stop();
        audioManager.stopAll();
    }

    // Game loop
    @Override
    public void actionPerformed(ActionEvent e) {

        updateGame();
        repaint();
    }

    // Memperbarui permainan
    private void updateGame() {
        if (gameFinished) {
            return;
        }

        storyEvent.update();
        
        // Mengurangi durasi screen shake
if (shakeTimer > 0) {
    shakeTimer--;
}

// Mengurangi durasi efek lampu berkedip
if (flickerTimer > 0) {
    flickerTimer--;
}

        player.update(input, obstacles);
        if (player.isMoving()) {
    audioManager.startFootsteps();
} else {
    audioManager.stopFootsteps();
}

        // Keluar melalui pintu atas menuju ruangan kedua
        if (!roomTwo && !roomThree && !roomFour && doorUnlocked
                && player.getY() < -5
                && player.getX() > 395
                && player.getX() < 540) {
            enterSecondRoom();
            return;
        }

        // Kembali melalui pintu bawah menuju kamar pertama
        if (roomTwo
                && player.getY() > getHeight() + 5
                && player.getX() > 395 && player.getX() < 540) {
            if (generatorRepaired) enterThirdRoom();
            else returnToFirstRoom();
            return;
        }

        // Perpindahan Room 3 menuju Room 4.
if (roomThree
        && player.getY() < -5
        && player.getX() > 395
        && player.getX() < 540) {

    if (archiveDoorUnlocked) {

        enterFourthRoom();

    } else {

        player = new Character(460, 45);
        input.clearPressedKeys();

        showHorrorMessage(
            "ACCESS DENIED",
            "ARCHIVE STILL LOCKED",
            "Pintu arsip belum terbuka.\n\n"
            + "Temukan seluruh petunjuk dan pecahkan kode."
        );
    }

    return;
    
}
// Perpindahan Room 4 menuju ending.
if (roomFour
        && finalDoorUnlocked
        && player.getY() > getHeight() + 5
        && player.getX() > 395
        && player.getX() < 540) {

    finishGame();
    return;
}

        // Mendeteksi objek terdekat
        Rectangle playerBounds = player.getBounds();

        // Pencarian objek dilakukan melalui layanan yang memproses objek
        // sebagai GameObject dan memanggil getBounds() secara polimorfik.
        nearbyObject = collisionService.findFirstNear(
                interactableObjects, playerBounds, 35);
        

        // Mendeteksi tombol E
        boolean interactPressed = input.isInteract();

        if (interactPressed && !interactWasPressed) {
            interact();
        }

        interactWasPressed = interactPressed;
    }

    // Menjalankan interaksi
        // Menjalankan interaksi
    private void interact() {

        if (nearbyObject == null) {
            return;
        }

        boolean wasRunning = gameLoop.isRunning();
        gameLoop.stop();

        nearbyObject.inspect();

        String title = nearbyObject.getName();
        String message = nearbyObject.getDescription();

        if (roomFour) {

    handleRoom4Interaction(title, message);

    if (wasRunning) gameLoop.start();

    requestFocusInWindow();
    return;
}

if (roomThree) {

    handleRoom3Interaction(title, message);

    if (wasRunning) gameLoop.start();

    requestFocusInWindow();
    return;
    
}

        switch (nearbyObject.getType()) {
           case NOTE:

    boolean firstNote = !inventory.hasItem("Catatan Misterius");

    inventory.addItem(nearbyObject.getName());

    showNoteDialog();

    if (firstNote) {
        storyEvent.show(
            "Someone is watching you...",
            240
        );
        audioManager.playOnce("/audio/horror.wav");
    }

    break;

            case DOOR:
                if (doorUnlocked) {
                    showHorrorMessage(
                        "EXIT ACCESS",
                        "PINTU SUDAH TERBUKA",
                        "Jalan keluar sudah terbuka.\n\n"
                        + "Sekarang, beranikan dirimu untuk melangkah "
                        + "ke tempat yang menunggumu di luar."
                    );
                } else if (!inventory.hasItem("Catatan Misterius")) {
                    showHorrorMessage(
                        "ACCESS DENIED",
                        "PETUNJUK BELUM DITEMUKAN",
                        "Keypad membutuhkan enam digit kode.\n\n"
                        + "Cari petunjuk di dalam kamar ini terlebih dahulu."
                    );
                } else {
                    showDoorPuzzle();
                }
                break;

            case ITEM:
                if (title.equals("Sekring Cadangan")) {
                    if (!inventory.hasItem("Sekring Cadangan")) {
                        inventory.addItem("Sekring Cadangan");
                        showHorrorMessage(
                            "ITEM ACQUIRED",
                            "SEKRING DITEMUKAN",
                            "Kamu menemukan sekring cadangan.\n\n"
                            + "Benda ini mungkin bisa menghidupkan generator."
                        );
                        storyEvent.show(
                            "You should not have touched that...",
                            240
                        );
                        audioManager.playOnce("/audio/horror.wav");
                    } else {
                        showHorrorMessage(
                            "ITEM STATUS",
                            "SEKRING SUDAH DIAMBIL",
                            "Kamu sudah mengambil sekring ini."
                        );
                    }
                } else {
                    showHorrorMessage(
                        "UNKNOWN OBJECT",
                        "BENDA MISTERIUS",
                        message
                    );
                }
                break;

            case FURNITURE:
                if (title.equals("Generator Tua")) {
                    activateGenerator();
                } else {
                    showHorrorMessage(
                        "ROOM OBJECT",
                        title.toUpperCase(),
                        message
                    );
                }
                break;

            default:
                showHorrorMessage(
                    "ROOM OBJECT",
                    title.toUpperCase(),
                    message
                );
                break;
        }

        if (wasRunning) {
            gameLoop.start();
        }

        requestFocusInWindow();
        
    }

   
private void handleRoom3Interaction(String title, String message) {

    switch (title) {

        case "Berkas Pasien 019":
            showDocumentDialog(
                "PATIENT RECORD #019",
                "MEDICAL ARCHIVE / CLASSIFIED",
                message
            );
            break;

       case "Foto Keluarga":
    showFamilyPhotoDialog(message);
    break;

        case "Rekaman Kaset":
    showCassetteDialog(message);
    break;

      
case "Jurnal Peneliti":

    if (!journalJumpscareTriggered) {

        journalJumpscareTriggered = true;

        audioManager.playOnce("/audio/horror.wav");

        showHorrorMessage(
            "UNKNOWN PRESENCE",
            "SOMEONE IS WATCHING YOU",
            "Saat kamu membuka jurnal terakhir, "
            + "terdengar suara langkah kaki dari belakangmu.\n\n"
            + "Kamu menoleh...\n\n"
            + "Namun tidak ada siapa-siapa."
        );
    }

    showDocumentDialog(
        "RESEARCH JOURNAL",
        "FINAL ENTRY / TOP SECRET",
        message
    );

    break;


        case "Pintu Arsip":
            if (!archiveDoorUnlocked) {
                showArchivePuzzle();
            } else {
                showHorrorMessage(
                    "ARCHIVE ACCESS",
                    "PINTU SUDAH TERBUKA",
                    "Lorong menuju ruang eksperimen sudah terbuka."
                );
            }
            break;

        default:
            showDocumentDialog(
                title,
                "ARCHIVE DOCUMENT",
                message
            );
            break;
    }
}


   
private void handleRoom4Interaction(String title, String message) {

    switch (title) {

        case "Tabung Eksperimen 019":

            showDocumentDialog(
                "CONTAINMENT CHAMBER 019",
                "EXPERIMENT RECORD / CLASSIFIED",
                message
            );

            break;

        case "Monitor Utama":

            showDocumentDialog(
                "MAIN SYSTEM LOG",
                "PROJECT LAST ROOM / SYSTEM RECORD",
                message
            );

            break;

        case "Dokumen Rahasia":

            if (!room4JumpscareTriggered) {

                room4JumpscareTriggered = true;

                audioManager.playOnce("/audio/horror.wav");

                showHorrorMessage(
                    "IDENTITY CONFIRMED",
                    "SUBJECT 019",
                    "Kamu membaca dokumen itu sekali lagi.\n\n"
                    + "Nama pasien memang tidak tercatat.\n\n"
                    + "Namun, nomor pasien itu sama dengan "
                    + "nomor yang tertulis pada foto keluargamu.\n\n"
                    + "Tiba-tiba monitor di belakangmu menyala sendiri."
                );
            }

            showDocumentDialog(
                "PROJECT LAST ROOM",
                "TOP SECRET / SUBJECT 019",
                message
            );

            break;

        case "Rekaman Terakhir Dokter":

            showDocumentDialog(
                "FINAL AUDIO LOG",
                "DR. ADRIAN / LAST RECORDING",
                message
            );

            break;

        case "Pintu Keluar":

            if (!finalDoorUnlocked) {
                showFinalDoorPuzzle();
            } else {
                showHorrorMessage(
                    "EMERGENCY EXIT",
                    "PINTU SUDAH TERBUKA",
                    "Pintu menuju bagian terakhir fasilitas "
                    + "sudah terbuka.\n\n"
                    + "Sekarang tidak ada lagi tempat untuk bersembunyi."
                );
            }

            break;

        default:

            showDocumentDialog(
                title,
                "LABORATORY RECORD",
                message
            );

            break;
    }
}

private void showArchivePuzzle() {
    int found = 0;

    for (InteractableObject obj : room3.getInteractableObjects()) {
        if (obj.getType() == ObjectType.NOTE && obj.isInspected()) {
            found++;
        }
    }

    if (found < 4) {
        showHorrorMessage(
            "ARCHIVE LOCK",
            "PETUNJUK BELUM LENGKAP",
            "Panel meminta empat digit. Kamu baru menemukan "
            + found + " dari 4 petunjuk. Periksa berkas pasien, "
            + "foto keluarga, rekaman kaset, dan jurnal peneliti."
        );
        return;
    }

    String code = showArchiveAccessDialog();

    if (code == null) return;

    if (code.trim().equals("1948")) {
        archiveDoorUnlocked = true;

        obstacles.removeIf(r ->
            r.x == 420 && r.y == 0 && r.width == 120
        );

        storyEvent.show(
            "THE TRUTH IS BURIED DEEPER...", 300
        );

        audioManager.playOnce("/audio/horror.wav");

        showHorrorMessage(
            "ACCESS GRANTED",
            "ARSIP TERBUKA",
            "Kode 1948 diterima. Di balik pintu, kamu melihat "
            + "lorong menuju ruang eksperimen.\n\n"
            + "Ada seseorang yang mengetahui bahwa kamu "
            + "telah menemukan arsip ini."
        );

    } else {
        showHorrorMessage(
            "ACCESS DENIED",
            "KODE SALAH",
            "Kode tidak cocok. Periksa kembali seluruh "
            + "dokumen dan rekaman."
        );
    }
}

// Memperbaiki dan menghidupkan generator
private void activateGenerator() {

    if (generatorRepaired) {
        showHorrorMessage(
            "POWER SYSTEM",
            "GENERATOR AKTIF",
            "Generator masih menyala.\n\n"
            + "Lampu darurat kembali mendapat daya, "
            + "tetapi suara dari lorong semakin jelas..."
        );
        return;
    }


        if (!inventory.hasItem("Sekring Cadangan")) {
            showHorrorMessage(
                "POWER FAILURE",
                "GENERATOR RUSAK",
                "Panel generator kehilangan sekring.\n\n"
                + "Cari sekring cadangan di rak besi terlebih dahulu."
            );
            return;
        }

        inventory.removeItem("Sekring Cadangan");
        generatorRepaired = true;
        audioManager.playOnce("/audio/generator.wav");
        showHorrorMessage(
    "POWER RESTORED",
    "GENERATOR AKTIF",
    "Kamu memasang sekring ke panel generator.\n\n"
    + "Mesin mulai bergetar dan lampu darurat menyala.\n\n"
    + "Namun, sesuatu di balik pintu besi ikut terbangun..."
);

storyEvent.show(
    "Something has awakened in the darkness...",
    300
);
    // Memulai efek horror
shakeTimer = 90;
flickerTimer = 150;
repaint();
    }

    // Membuka inventory
    private void openInventory() {

        boolean wasRunning = gameLoop.isRunning();

        gameLoop.stop();

        showInventoryDialog();

        if (wasRunning) {
            gameLoop.start();
        }

        requestFocusInWindow();
    }

    // Menampilkan inventory
    private void showInventoryDialog() {

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this),
            "INVENTORY",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);
        dialog.setSize(620, 430);
        dialog.setLocationRelativeTo(this);

        // Warna tema
        Color background = new Color(24, 25, 29);
        Color panelColor = new Color(37, 37, 35);
        Color gold = new Color(190, 157, 105);
        Color textColor = new Color(224, 211, 185);
        Color muted = new Color(145, 137, 122);

        // Panel utama
        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(background);

        mainPanel.setBorder(
            BorderFactory.createLineBorder(gold, 2)
        );

        // HEADER
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(new Color(17, 18, 22));

        header.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 15, 15)
        );

        JLabel headerTitle = new JLabel(
            "THE LAST ROOM  /  INVENTORY"
        );

        headerTitle.setFont(
            new Font("Monospaced", Font.BOLD, 14)
        );

        headerTitle.setForeground(gold);

        JButton closeButton = new JButton("X");

        closeButton.setForeground(textColor);
        closeButton.setBackground(new Color(55, 43, 39));
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setPreferredSize(new Dimension(38, 30));

        closeButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        closeButton.addActionListener(e -> dialog.dispose());

        header.add(headerTitle, BorderLayout.WEST);
        header.add(closeButton, BorderLayout.EAST);

        // KONTEN
        JPanel content = new JPanel(new BorderLayout(15, 10));

        content.setBackground(background);

        content.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Panel daftar benda
        JPanel itemPanel = new JPanel(new BorderLayout(5, 10));

        itemPanel.setBackground(background);

        JLabel itemTitle = new JLabel("ITEMS FOUND");

        itemTitle.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        itemTitle.setForeground(gold);

        DefaultListModel<String> listModel =
                new DefaultListModel<>();

        for (String item : inventory.getItems()) {
            listModel.addElement(item);
        }

        JList<String> itemList = new JList<>(listModel);

        itemList.setFont(
            new Font("Monospaced", Font.PLAIN, 13)
        );

        itemList.setForeground(textColor);
        itemList.setBackground(panelColor);
        itemList.setSelectionBackground(
            new Color(105, 78, 49)
        );

        itemList.setSelectionForeground(Color.WHITE);

        itemList.setFixedCellHeight(42);

        itemList.setBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        );

        JScrollPane scrollPane = new JScrollPane(itemList);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(105, 83, 56)
            )
        );

        itemPanel.add(itemTitle, BorderLayout.NORTH);
        itemPanel.add(scrollPane, BorderLayout.CENTER);

        // Panel detail benda
        JPanel detailPanel = new JPanel(new BorderLayout(10, 15));

        detailPanel.setBackground(panelColor);

        detailPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(105, 83, 56)
                ),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
            )
        );

        JLabel detailTitle = new JLabel("ITEM DETAILS");

        detailTitle.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        detailTitle.setForeground(gold);

        JTextArea detailText = new JTextArea();

        detailText.setFont(
            new Font("Serif", Font.PLAIN, 15)
        );

        detailText.setForeground(textColor);
        detailText.setBackground(panelColor);
        detailText.setLineWrap(true);
        detailText.setWrapStyleWord(true);
        detailText.setEditable(false);
        detailText.setFocusable(false);
        detailText.setOpaque(false);

        // Membuat detail item dapat di-scroll jika teksnya panjang
        JScrollPane detailScroll = new JScrollPane(detailText);
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        detailScroll.getViewport().setBackground(panelColor);
        detailScroll.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );
        detailScroll.getVerticalScrollBar().setUnitIncrement(16);

        detailText.setText(
            inventory.isEmpty()
                ? "Inventory masih kosong.\n\n"
                  + "Jelajahi kamar untuk menemukan "
                  + "benda-benda misterius."
                : "Pilih sebuah benda untuk melihat detailnya."
        );

        itemList.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                String selected = itemList.getSelectedValue();

                if (selected != null) {

                    if (selected.equals("Catatan Misterius")) {

                        detailText.setText(
                            "CATATAN MISTERIUS\n\n"
                            + "Sebuah catatan yang ditemukan "
                            + "di atas meja.\n\n"
                            + "Kode yang tertulis:\n"
                            + "03 - 07 - 12\n\n"
                            + "\"Tiga angka ini adalah kunci "
                            + "menuju kebebasanmu. Namun, "
                            + "jangan percaya pada apa "
                            + "yang terlihat.\""
                        );

                    } else if (selected.equals("Sekring Cadangan")) {

                        detailText.setText(
                            "SEKRING CADANGAN\n\n"
                            + "Komponen pengganti untuk panel generator.\n\n"
                            + "Gunakan pada Generator Tua di ROOM 02."
                        );

                    } else {

                        detailText.setText(
                            selected + "\n\n"
                            + "Benda ini telah ditemukan "
                            + "dan disimpan dalam inventory."
                        );
                    }
                }
            }
        });

        detailPanel.add(detailTitle, BorderLayout.NORTH);
        detailPanel.add(detailScroll, BorderLayout.CENTER);

        content.add(itemPanel, BorderLayout.CENTER);
        content.add(detailPanel, BorderLayout.EAST);

        itemPanel.setPreferredSize(new Dimension(260, 280));
        detailPanel.setPreferredSize(new Dimension(270, 280));

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());

        footer.setBackground(background);

        footer.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 18, 20)
        );

        JLabel countLabel = new JLabel(
            "ITEMS: " + inventory.getItemCount()
        );

        countLabel.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        countLabel.setForeground(muted);

        JButton closeInventory = new JButton("TUTUP INVENTORY");

        closeInventory.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        closeInventory.setForeground(Color.WHITE);
        closeInventory.setBackground(new Color(105, 78, 49));
        closeInventory.setFocusPainted(false);

        closeInventory.setBorder(
            BorderFactory.createEmptyBorder(12, 25, 12, 25)
        );

        closeInventory.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        closeInventory.addActionListener(
            e -> dialog.dispose()
        );

        footer.add(countLabel, BorderLayout.WEST);
        footer.add(closeInventory, BorderLayout.EAST);

        // Menggabungkan komponen
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);

        dialog.getRootPane().setDefaultButton(closeInventory);

        dialog.setVisible(true);
    }

    // Menggambar seluruh permainan
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Mengatur pixel art
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_OFF
        );

        // SCREEN SHAKE
int shakeX = 0;
int shakeY = 0;

if (shakeTimer > 0) {
    shakeX = (shakeTimer % 4 < 2) ? -4 : 4;
    shakeY = (shakeTimer % 6 < 3) ? -3 : 3;
}

g2.translate(shakeX, shakeY);
        
        // Menggambar ruangan aktif
       if (roomFour) {

    room4.draw(g2, finalDoorUnlocked);

} else if (roomThree) {

    room3.draw(g2, archiveDoorUnlocked);

} else if (roomTwo) {

    room2.draw(
        g2,
        generatorRepaired,
        inventory.hasItem("Sekring Cadangan")
    );

} else {

    room1.draw(g2, doorUnlocked);
}
        // Karakter
        player.draw(g2);

        // Efek pencahayaan
        
lighting.apply(
    g2,
    getWidth(),
    getHeight(),
    player.getX() + 12,
    player.getY() + 15,
    player.getFacingX(),
    player.getFacingY(),
   generatorRepaired && (roomTwo || roomThree || roomFour)
);

        // Mengembalikan posisi gambar
g2.translate(-shakeX, -shakeY);

// LIGHT FLICKER
if (flickerTimer > 0 && (flickerTimer / 3) % 2 == 0) {

    g2.setColor(new Color(0, 0, 0, 110));

    g2.fillRect(
        0, 0,
        getWidth(),
        getHeight()
    );
}
        // HUD
drawHUD(g2);

// Objective System
drawObjective(g2);

storyEvent.draw(g2, getWidth(), getHeight());

// Petunjuk interaksi
drawInteractionPrompt(g2);

        g2.dispose();
    }

    // Informasi permainan
   private void drawHUD(Graphics2D g2) {

    g2.setColor(new Color(0, 0, 0, 180));
    g2.fillRect(32, 32, 290, 55);

    g2.setFont(
        new Font("Monospaced", Font.BOLD, 16)
    );

    g2.setColor(Color.WHITE);

    String roomTitle;

    if (roomFour) {
        roomTitle = "ROOM 04 - THE EXPERIMENT";
    } else if (roomThree) {
        roomTitle = "ROOM 03 - BURIED MEMORIES";
    } else if (roomTwo) {
        roomTitle = "ROOM 02 - MAINTENANCE";
    } else {
        roomTitle = "ROOM 01 - BEDROOM";
    }

    g2.drawString(roomTitle, 45, 55);

    g2.setFont(
        new Font("Monospaced", Font.PLAIN, 11)
    );

    String status;

    if (roomFour) {
        status = finalDoorUnlocked
            ? "EMERGENCY EXIT UNLOCKED"
            : "INVESTIGATION IN PROGRESS";
    } else if (roomThree) {
        status = archiveDoorUnlocked
            ? "ARCHIVE UNLOCKED"
            : "SEARCH THE ARCHIVE";
    } else if (roomTwo) {
        status = generatorRepaired
            ? "POWER RESTORED"
            : "FIND A SPARE FUSE";
    } else {
        status = "WASD / ARROWS TO MOVE";
    }

    g2.drawString(status, 45, 75);

    // Petunjuk visual agar pemain tahu tombol ESC membuka menu pause.
    int hintX = getWidth() - 190;
    int hintY = getHeight() - 48;
    g2.setColor(new Color(0, 0, 0, 175));
    g2.fillRoundRect(hintX, hintY, 158, 30, 6, 6);
    g2.setColor(new Color(125, 42, 48));
    g2.drawRoundRect(hintX, hintY, 158, 30, 6, 6);
    g2.setColor(new Color(225, 225, 225));
    g2.setFont(new Font("Monospaced", Font.BOLD, 10));
    g2.drawString("ESC", hintX + 9, hintY + 19);
    g2.setColor(new Color(145, 145, 150));
    g2.drawRect(hintX + 7, hintY + 5, 27, 19);
    g2.setColor(new Color(225, 225, 225));
    g2.drawString("PAUSE MENU", hintX + 43, hintY + 19);
}

        
private void drawObjective(Graphics2D g2) {

    String objective;

    if (roomFour) {

    int clues = 0;

    for (InteractableObject obj : room4.getInteractableObjects()) {

        if (obj.getType() == ObjectType.NOTE
                && obj.isInspected()) {
            clues++;
        }
    }

    objective = finalDoorUnlocked
        ? "Pintu terbuka. Masuki ruangan terakhir."
        : "Temukan seluruh bukti eksperimen (" + clues + "/4)";

} else if (roomThree) {

    int clues = 0;

    for (InteractableObject obj : room3.getInteractableObjects()) {

        if (obj.getType() == ObjectType.NOTE
                && obj.isInspected()) {
            clues++;
        }
    }

    objective = archiveDoorUnlocked
        ? "Pintu arsip terbuka. Masuki lorong berikutnya."
        : "Temukan 4 petunjuk arsip (" + clues + "/4)";

} else if (!roomTwo) {

    if (!inventory.hasItem("Catatan Misterius")) {
        objective = "Cari catatan misterius di atas meja.";
    } else if (!doorUnlocked) {
        objective = "Masukkan kode pada keypad pintu.";
    } else {
        objective = "Pintu terbuka. Masuki ruangan berikutnya.";
    }

} else {

    if (!generatorRepaired
            && !inventory.hasItem("Sekring Cadangan")) {
        objective = "Cari sekring cadangan di rak besi.";
    } else if (!generatorRepaired) {
        objective = "Pasang sekring pada generator tua.";
    } else {
        objective = "Daya pulih. Keluar melalui pintu bawah menuju arsip.";
    }
}

    // PANEL OBJECTIVE
    int panelWidth = 320;
    int panelHeight = 85;

    int x = getWidth() - panelWidth - 32;
    int y = 32;

    g2.setColor(new Color(0, 0, 0, 205));

    g2.fillRoundRect(
        x, y,
        panelWidth, panelHeight,
        10, 10
    );

    g2.setColor(new Color(190, 157, 105));

    g2.setStroke(new BasicStroke(2));

    g2.drawRoundRect(
        x, y,
        panelWidth, panelHeight,
        10, 10
    );

    // JUDUL
    g2.setFont(
        new Font("Monospaced", Font.BOLD, 13)
    );

    g2.setColor(new Color(190, 157, 105));

    g2.drawString("CURRENT OBJECTIVE", x + 15, y + 25);

    // GARIS PEMISAH
    g2.setColor(new Color(105, 83, 56));

    g2.drawLine(
        x + 15, y + 35,
        x + panelWidth - 15, y + 35
    );

    // ISI OBJECTIVE
    g2.setFont(
        new Font("Monospaced", Font.PLAIN, 11)
    );

    g2.setColor(new Color(230, 220, 200));

    FontMetrics metrics = g2.getFontMetrics();

    int maxWidth = panelWidth - 30;
    int textY = y + 57;

    String[] words = objective.split(" ");
    String line = "";

    for (String word : words) {

        String testLine = line.isEmpty()
                ? word
                : line + " " + word;

        if (metrics.stringWidth(testLine) > maxWidth) {

            g2.drawString(line, x + 15, textY);

            line = word;
            textY += 17;

        } else {

            line = testLine;
        }
    }

    if (!line.isEmpty()) {
        g2.drawString(line, x + 15, textY);
    }
}

    
    // Petunjuk interaksi
    private void drawInteractionPrompt(Graphics2D g2) {

        if (nearbyObject == null) {
            return;
        }

        String prompt = nearbyObject.getPrompt();

        g2.setFont(
            new Font("Monospaced", Font.BOLD, 16)
        );

        int textWidth =
                g2.getFontMetrics().stringWidth(prompt);

        int x = (getWidth() - textWidth) / 2;
        int y = getHeight() - 65;

        // Background transparan
        g2.setColor(new Color(0, 0, 0, 190));

        g2.fillRoundRect(
            x - 15,
            y - 25,
            textWidth + 30,
            40,
            12,
            12
        );

        // Tulisan interaksi
        g2.setColor(new Color(255, 230, 160));

        g2.drawString(prompt, x, y);
    }

    // Dialog catatan misterius
    private void showNoteDialog() {

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this),
            "CATATAN MISTERIUS",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);
        dialog.setSize(560, 390);
        dialog.setLocationRelativeTo(this);

        Color background = new Color(24, 25, 29);
        Color panelColor = new Color(37, 37, 35);
        Color gold = new Color(190, 157, 105);
        Color textColor = new Color(224, 211, 185);
        Color muted = new Color(145, 137, 122);

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.setBackground(background);

        mainPanel.setBorder(
            BorderFactory.createLineBorder(gold, 2)
        );

        // HEADER
        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(new Color(17, 18, 22));

        header.setBorder(
            BorderFactory.createEmptyBorder(12, 18, 12, 12)
        );

        JLabel headerTitle = new JLabel(
            "THE LAST ROOM  /  EVIDENCE LOG 01"
        );

        headerTitle.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        headerTitle.setForeground(gold);

        JButton closeButton = new JButton("X");

        closeButton.setForeground(textColor);
        closeButton.setBackground(new Color(55, 43, 39));
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setPreferredSize(new Dimension(38, 30));

        closeButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        closeButton.addActionListener(e -> dialog.dispose());

        header.add(headerTitle, BorderLayout.WEST);
        header.add(closeButton, BorderLayout.EAST);

        // KONTEN
        JPanel content = new JPanel();

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBackground(background);

        content.setBorder(
            BorderFactory.createEmptyBorder(22, 30, 15, 30)
        );

        JLabel documentLabel = new JLabel(
            "DOKUMEN YANG DITEMUKAN"
        );

        documentLabel.setFont(
            new Font("Monospaced", Font.PLAIN, 11)
        );

        documentLabel.setForeground(muted);
        documentLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("CATATAN TERAKHIR");

        title.setFont(
            new Font("Serif", Font.BOLD, 25)
        );

        title.setForeground(textColor);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel codeLabel = new JLabel("03  -  07  -  12");

        codeLabel.setFont(
            new Font("Monospaced", Font.BOLD, 30)
        );

        codeLabel.setForeground(gold);
        codeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel codePanel = new JPanel();

        codePanel.setBackground(panelColor);

        codePanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(105, 83, 56)
                ),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
            )
        );

        codePanel.setMaximumSize(new Dimension(450, 85));
        codePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        codePanel.add(codeLabel);

        String description = nearbyObject.getDescription();

        String[] parts = description.split("\n\n", 2);

        String noteText = parts.length > 1
                ? parts[1]
                : description;

        
JTextArea noteArea = new JTextArea(noteText);

noteArea.setFont(
    new Font("Serif", Font.ITALIC, 16)
);

noteArea.setForeground(textColor);
noteArea.setBackground(background);
noteArea.setLineWrap(true);
noteArea.setWrapStyleWord(true);
noteArea.setEditable(false);
noteArea.setCaretPosition(0);
noteArea.setBorder(
    BorderFactory.createEmptyBorder(10, 10, 10, 10)
);

// Membuat area scroll
JScrollPane noteScroll = new JScrollPane(noteArea);

noteScroll.setPreferredSize(new Dimension(450, 120));
noteScroll.setBorder(
    BorderFactory.createLineBorder(
        new Color(105, 83, 56)
    )
);

noteScroll.getViewport().setBackground(background);

noteScroll.getVerticalScrollBar().setUnitIncrement(16);
noteScroll.getVerticalScrollBar().setForeground(gold);


        JLabel warning = new JLabel(
            "Tulisan ini terlihat dibuat dengan terburu-buru..."
        );

        warning.setFont(
            new Font("Serif", Font.ITALIC, 12)
        );

        warning.setForeground(muted);
        warning.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(documentLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(title);
        content.add(Box.createVerticalStrut(20));
        content.add(codePanel);
        content.add(Box.createVerticalStrut(20));
        content.add(noteScroll);
        content.add(Box.createVerticalStrut(12));
        content.add(warning);

        // FOOTER
        JPanel footer = new JPanel();

        footer.setBackground(background);

        footer.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 18, 20)
        );

        JButton button = new JButton("TUTUP CATATAN");

        button.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(new Color(105, 78, 49));
        button.setFocusPainted(false);

        button.setBorder(
            BorderFactory.createEmptyBorder(12, 30, 12, 30)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> dialog.dispose());

        footer.add(button);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(content, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);

        dialog.getRootPane().setDefaultButton(button);

        dialog.setVisible(true);
    }
    
    
    // Keypad khusus dengan tema visual THE LAST ROOM
    private void showDoorPuzzle() {

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this),
            "SECURITY LOCK",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);
        dialog.setSize(450, 370);
        dialog.setLocationRelativeTo(this);

        Color background = new Color(24, 25, 29);
        Color panelColor = new Color(37, 37, 35);
        Color gold = new Color(190, 157, 105);
        Color textColor = new Color(224, 211, 185);
        Color muted = new Color(145, 137, 122);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(background);
        main.setBorder(BorderFactory.createLineBorder(gold, 2));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(17, 18, 22));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel headerLabel = new JLabel("THE LAST ROOM  /  SECURITY SYSTEM");
        headerLabel.setForeground(gold);
        headerLabel.setFont(new Font("Monospaced", Font.BOLD, 12));

        JButton close = new JButton("X");
        close.setForeground(textColor);
        close.setBackground(new Color(55, 43, 39));
        close.setFocusPainted(false);
        close.setBorderPainted(false);
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> dialog.dispose());

        header.add(headerLabel, BorderLayout.WEST);
        header.add(close, BorderLayout.EAST);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(background);
        content.setBorder(BorderFactory.createEmptyBorder(22, 30, 18, 30));

        JLabel title = new JLabel("SECURITY LOCK");
        title.setFont(new Font("Monospaced", Font.BOLD, 23));
        title.setForeground(textColor);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("ENTER THE 6-DIGIT ACCESS CODE");
        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 11));
        subtitle.setForeground(muted);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField codeField = new JTextField();
        codeField.setFont(new Font("Monospaced", Font.BOLD, 27));
        codeField.setHorizontalAlignment(JTextField.CENTER);
        codeField.setForeground(gold);
        codeField.setBackground(panelColor);
        codeField.setCaretColor(gold);
        codeField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(105, 83, 56), 2),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        codeField.setMaximumSize(new Dimension(300, 55));

        ((javax.swing.text.AbstractDocument) codeField.getDocument())
            .setDocumentFilter(new javax.swing.text.DocumentFilter() {
                private boolean valid(String value) {
                    return value.matches("[0-9]{0,6}");
                }

                @Override
                public void insertString(FilterBypass fb, int offset,
                        String string, javax.swing.text.AttributeSet attr)
                        throws javax.swing.text.BadLocationException {
                    if (string == null) return;
                    String current = fb.getDocument().getText(
                        0, fb.getDocument().getLength()
                    );
                    String updated = current.substring(0, offset)
                        + string + current.substring(offset);
                    if (valid(updated)) {
                        super.insertString(fb, offset, string, attr);
                    }
                }

                @Override
                public void replace(FilterBypass fb, int offset, int length,
                        String string, javax.swing.text.AttributeSet attr)
                        throws javax.swing.text.BadLocationException {
                    String current = fb.getDocument().getText(
                        0, fb.getDocument().getLength()
                    );
                    String inserted = string == null ? "" : string;
                    String updated = current.substring(0, offset)
                        + inserted + current.substring(offset + length);
                    if (valid(updated)) {
                        super.replace(fb, offset, length, string, attr);
                    }
                }
            });

        JLabel status = new JLabel("PINTU TERKUNCI - MENUNGGU KODE");
        status.setFont(new Font("Monospaced", Font.PLAIN, 10));
        status.setForeground(muted);
        status.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton unlockButton = new JButton("UNLOCK DOOR");
        unlockButton.setFont(new Font("Monospaced", Font.BOLD, 12));
        unlockButton.setForeground(Color.WHITE);
        unlockButton.setBackground(new Color(105, 78, 49));
        unlockButton.setFocusPainted(false);
        unlockButton.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        unlockButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        unlockButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        unlockButton.addActionListener(e -> {
            String enteredCode = codeField.getText();

            if (enteredCode.equals(DOOR_CODE)) {
                doorUnlocked = true;
                obstacles.remove(room1.getDoorObstacle());
                dialog.dispose();
                repaint();

                showHorrorMessage(
                    "ACCESS GRANTED",
                    "PINTU TERBUKA",
                    "Kode berhasil diverifikasi.\n\n"
                    + "Pintu kamar berhasil dibuka.\n\n"
                    + "Namun, apa yang menunggumu di luar?"
                );
            } else {
                status.setText(
                    enteredCode.isEmpty()
                        ? "MASUKKAN KODE TERLEBIH DAHULU"
                        : "ACCESS DENIED - KODE SALAH"
                );
                status.setForeground(new Color(220, 90, 80));
                codeField.setText("");
                codeField.requestFocusInWindow();
            }
        });

        codeField.addActionListener(e -> unlockButton.doClick());

        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(22));
        content.add(codeField);
        content.add(Box.createVerticalStrut(13));
        content.add(status);
        content.add(Box.createVerticalStrut(20));
        content.add(unlockButton);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);

        dialog.setContentPane(main);
        dialog.getRootPane().setDefaultButton(unlockButton);
        dialog.setVisible(true);
    }
 

    
    

private void showHorrorMessage(String title, String heading, String message) {

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(this),
        title,
        Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(500, 320);
    dialog.setLocationRelativeTo(this);

    Color background = new Color(18, 17, 23);
    Color panelColor = new Color(29, 27, 35);
    Color gold = new Color(190, 155, 85);
    Color textColor = new Color(225, 220, 210);

    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBackground(background);
    mainPanel.setBorder(
        BorderFactory.createLineBorder(gold, 2)
    );

    // HEADER
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(panelColor);
    header.setBorder(
        BorderFactory.createEmptyBorder(12, 18, 12, 12)
    );

    JLabel titleLabel = new JLabel(title);
    titleLabel.setForeground(gold);
    titleLabel.setFont(
        new Font("Serif", Font.BOLD, 17)
    );

    JButton closeButton = new JButton("X");
    closeButton.setForeground(textColor);
    closeButton.setBackground(panelColor);
    closeButton.setBorderPainted(false);
    closeButton.setFocusPainted(false);
    closeButton.setCursor(
        Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
    );

    closeButton.addActionListener(e -> dialog.dispose());

    header.add(titleLabel, BorderLayout.WEST);
    header.add(closeButton, BorderLayout.EAST);

    // CONTENT
    JPanel content = new JPanel();
    content.setBackground(background);
    content.setLayout(
        new BoxLayout(content, BoxLayout.Y_AXIS)
    );

    content.setBorder(
        BorderFactory.createEmptyBorder(20, 25, 15, 25)
    );

    JLabel headingLabel = new JLabel(heading);
    headingLabel.setForeground(gold);
    headingLabel.setFont(
        new Font("Serif", Font.BOLD, 23)
    );
    headingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    // AREA TEKS
    JTextArea messageArea = new JTextArea(message);

    messageArea.setEditable(false);
    messageArea.setFocusable(false);
    messageArea.setLineWrap(true);
    messageArea.setWrapStyleWord(true);
    messageArea.setForeground(textColor);
    messageArea.setBackground(background);
    messageArea.setFont(
        new Font("SansSerif", Font.PLAIN, 14)
    );
    messageArea.setCaretPosition(0);
    messageArea.setBorder(
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    );

    JScrollPane messageScroll = new JScrollPane(messageArea);

    messageScroll.setPreferredSize(
        new Dimension(430, 125)
    );

    messageScroll.setMaximumSize(
        new Dimension(430, 125)
    );

    messageScroll.setBorder(
        BorderFactory.createLineBorder(
            new Color(105, 83, 56)
        )
    );

    messageScroll.getViewport().setBackground(background);
    messageScroll.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );
    messageScroll.getVerticalScrollBar().setUnitIncrement(16);

    // MASUKKAN KOMPONEN KE CONTENT
    content.add(headingLabel);
    content.add(Box.createVerticalStrut(18));
    content.add(messageScroll);

    // FOOTER
    JPanel footer = new JPanel();
    footer.setBackground(background);
    footer.setBorder(
        BorderFactory.createEmptyBorder(5, 10, 15, 10)
    );

    JButton okButton = new JButton("LANJUTKAN");
    okButton.setForeground(gold);
    okButton.setBackground(panelColor);
    okButton.setFont(
        new Font("SansSerif", Font.BOLD, 12)
    );
    okButton.setFocusPainted(false);
    okButton.setBorder(
        BorderFactory.createLineBorder(gold, 1)
    );
    okButton.setPreferredSize(
        new Dimension(130, 35)
    );
    okButton.setCursor(
        Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
    );

    okButton.addActionListener(e -> dialog.dispose());

    footer.add(okButton);

    // GABUNGKAN SEMUA PANEL
    mainPanel.add(header, BorderLayout.NORTH);
    mainPanel.add(content, BorderLayout.CENTER);
    mainPanel.add(footer, BorderLayout.SOUTH);

    dialog.setContentPane(mainPanel);
    dialog.getRootPane().setDefaultButton(okButton);
    dialog.setVisible(true);
}

private String showArchiveAccessDialog() {
    final String[] result = {null};

    java.awt.Window owner =
        javax.swing.SwingUtilities.getWindowAncestor(this);

    javax.swing.JDialog dialog = new javax.swing.JDialog(
        owner,
        "ARCHIVE ACCESS",
        java.awt.Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(430, 300);
    dialog.setLocationRelativeTo(this);

    // PANEL UTAMA
    javax.swing.JPanel main = new javax.swing.JPanel();
    main.setLayout(new java.awt.BorderLayout());
    main.setBackground(new java.awt.Color(13, 13, 16));
    main.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(125, 25, 30), 2
        )
    );

    // HEADER
    javax.swing.JPanel header = new javax.swing.JPanel(
        new java.awt.FlowLayout(
            java.awt.FlowLayout.LEFT, 15, 12
        )
    );
    header.setBackground(new java.awt.Color(85, 18, 23));

    javax.swing.JLabel title = new javax.swing.JLabel(
        "▣  CLASSIFIED ARCHIVE TERMINAL"
    );
    title.setForeground(new java.awt.Color(255, 220, 210));
    title.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 15
    ));

    header.add(title);

    // KONTEN
    javax.swing.JPanel content = new javax.swing.JPanel();
    content.setLayout(new javax.swing.BoxLayout(
        content, javax.swing.BoxLayout.Y_AXIS
    ));
    content.setBackground(new java.awt.Color(18, 18, 22));
    content.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            22, 25, 15, 25
        )
    );

    javax.swing.JLabel warning = new javax.swing.JLabel(
        "⚠  UNAUTHORIZED ACCESS PROHIBITED"
    );
    warning.setForeground(new java.awt.Color(210, 65, 65));
    warning.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));
    warning.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

    javax.swing.JLabel instruction = new javax.swing.JLabel(
        "Enter the access code to unlock the archive."
    );
    instruction.setForeground(new java.awt.Color(190, 190, 190));
    instruction.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.PLAIN, 11
    ));
    instruction.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

    javax.swing.JLabel codeLabel = new javax.swing.JLabel(
        "ACCESS CODE"
    );
    codeLabel.setForeground(new java.awt.Color(190, 70, 70));
    codeLabel.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));
    codeLabel.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

    javax.swing.JPasswordField codeField =
        new javax.swing.JPasswordField(12);

    codeField.setMaximumSize(new java.awt.Dimension(300, 42));
    codeField.setHorizontalAlignment(
        javax.swing.JTextField.CENTER
    );
    codeField.setBackground(new java.awt.Color(5, 5, 8));
    codeField.setForeground(new java.awt.Color(255, 80, 80));
    codeField.setCaretColor(java.awt.Color.WHITE);
    codeField.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 23
    ));
    codeField.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(130, 35, 40), 2
        )
    );

    content.add(warning);
    content.add(javax.swing.Box.createVerticalStrut(13));
    content.add(instruction);
    content.add(javax.swing.Box.createVerticalStrut(22));
    content.add(codeLabel);
    content.add(javax.swing.Box.createVerticalStrut(8));
    content.add(codeField);

    // TOMBOL
    javax.swing.JPanel buttons = new javax.swing.JPanel(
        new java.awt.FlowLayout(
            java.awt.FlowLayout.CENTER, 15, 12
        )
    );
    buttons.setBackground(new java.awt.Color(13, 13, 16));

    javax.swing.JButton enterButton =
        new javax.swing.JButton("UNLOCK");

    javax.swing.JButton cancelButton =
        new javax.swing.JButton("CANCEL");

    enterButton.setBackground(new java.awt.Color(125, 25, 30));
    enterButton.setForeground(java.awt.Color.WHITE);
    cancelButton.setBackground(new java.awt.Color(45, 45, 50));
    cancelButton.setForeground(java.awt.Color.WHITE);

    for (javax.swing.JButton button :
            new javax.swing.JButton[]{enterButton, cancelButton}) {
        button.setFont(new java.awt.Font(
            "Monospaced", java.awt.Font.BOLD, 12
        ));
        button.setFocusPainted(false);
        button.setBorder(
            javax.swing.BorderFactory.createEmptyBorder(
                10, 22, 10, 22
            )
        );
        button.setCursor(
            new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR)
        );
    }

    enterButton.addActionListener(e -> {
        result[0] = new String(codeField.getPassword());
        dialog.dispose();
    });

    cancelButton.addActionListener(e -> {
        result[0] = null;
        dialog.dispose();
    });

    codeField.addActionListener(e -> enterButton.doClick());

    buttons.add(enterButton);
    buttons.add(cancelButton);

    main.add(header, java.awt.BorderLayout.NORTH);
    main.add(content, java.awt.BorderLayout.CENTER);
    main.add(buttons, java.awt.BorderLayout.SOUTH);

    dialog.setContentPane(main);
    dialog.getRootPane().setDefaultButton(enterButton);
    dialog.setVisible(true);

    return result[0];
}


private void showDocumentDialog(String documentTitle,
                                String documentType,
                                String documentContent) {

    java.awt.Window owner =
        javax.swing.SwingUtilities.getWindowAncestor(this);

    javax.swing.JDialog dialog = new javax.swing.JDialog(
        owner,
        "CLASSIFIED DOCUMENT",
        java.awt.Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(560, 460);
    dialog.setLocationRelativeTo(this);

    javax.swing.JPanel main = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );

    main.setBackground(new java.awt.Color(20, 18, 17));
    main.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(125, 35, 35), 2
        )
    );

    // HEADER
    javax.swing.JPanel header = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );

    header.setBackground(new java.awt.Color(85, 20, 24));
    header.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            15, 20, 15, 20
        )
    );

    javax.swing.JLabel title = new javax.swing.JLabel(
        "▣  CLASSIFIED FILE"
    );

    title.setForeground(new java.awt.Color(255, 220, 210));
    title.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 17
    ));

    javax.swing.JLabel status = new javax.swing.JLabel(
        "TOP SECRET"
    );

    status.setForeground(new java.awt.Color(255, 100, 100));
    status.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));

    header.add(title, java.awt.BorderLayout.WEST);
    header.add(status, java.awt.BorderLayout.EAST);

    // AREA DOKUMEN
    javax.swing.JPanel paper = new javax.swing.JPanel(
        new java.awt.BorderLayout(0, 15)
    );

    paper.setBackground(new java.awt.Color(35, 32, 28));
    paper.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(110, 90, 65)
            ),
            javax.swing.BorderFactory.createEmptyBorder(
                20, 22, 20, 22
            )
        )
    );

    javax.swing.JLabel docTitle = new javax.swing.JLabel(
        documentTitle
    );

    docTitle.setForeground(new java.awt.Color(225, 205, 170));
    docTitle.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 18
    ));

    javax.swing.JLabel docType = new javax.swing.JLabel(
        documentType
    );

    docType.setForeground(new java.awt.Color(190, 75, 65));
    docType.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 11
    ));

    javax.swing.JTextArea textArea =
        new javax.swing.JTextArea(documentContent);

    textArea.setEditable(false);
    textArea.setLineWrap(true);
    textArea.setWrapStyleWord(true);
    textArea.setBackground(new java.awt.Color(35, 32, 28));
    textArea.setForeground(new java.awt.Color(220, 210, 190));
    textArea.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.PLAIN, 13
    ));
    textArea.setMargin(new java.awt.Insets(10, 5, 10, 5));

    javax.swing.JScrollPane scroll =
        new javax.swing.JScrollPane(textArea);

    scroll.setBorder(null);
    scroll.getViewport().setBackground(
        new java.awt.Color(35, 32, 28)
    );

    javax.swing.JPanel heading = new javax.swing.JPanel(
        new java.awt.BorderLayout(0, 7)
    );

    heading.setBackground(new java.awt.Color(35, 32, 28));
    heading.add(docTitle, java.awt.BorderLayout.NORTH);
    heading.add(docType, java.awt.BorderLayout.SOUTH);

    paper.add(heading, java.awt.BorderLayout.NORTH);
    paper.add(scroll, java.awt.BorderLayout.CENTER);

    // FOOTER
    javax.swing.JPanel footer = new javax.swing.JPanel(
        new java.awt.FlowLayout(
            java.awt.FlowLayout.RIGHT, 15, 12
        )
    );

    footer.setBackground(new java.awt.Color(20, 18, 17));

    javax.swing.JButton closeButton =
        new javax.swing.JButton("CLOSE DOCUMENT");

    closeButton.setBackground(new java.awt.Color(85, 20, 24));
    closeButton.setForeground(java.awt.Color.WHITE);
    closeButton.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));
    closeButton.setFocusPainted(false);
    closeButton.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            10, 20, 10, 20
        )
    );

    closeButton.addActionListener(e -> dialog.dispose());

    footer.add(closeButton);

    main.add(header, java.awt.BorderLayout.NORTH);
    main.add(paper, java.awt.BorderLayout.CENTER);
    main.add(footer, java.awt.BorderLayout.SOUTH);

    dialog.setContentPane(main);
    dialog.setVisible(true);
}
    
private void showFamilyPhotoDialog(String message) {

    java.awt.Window owner =
        javax.swing.SwingUtilities.getWindowAncestor(this);

    javax.swing.JDialog dialog = new javax.swing.JDialog(
        owner,
        "FAMILY PHOTOGRAPH",
        java.awt.Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(650, 430);
    dialog.setLocationRelativeTo(this);

    javax.swing.JPanel main = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );

    main.setBackground(new java.awt.Color(18, 17, 17));
    main.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(125, 35, 35), 2
        )
    );

    // HEADER
    javax.swing.JPanel header = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );

    header.setBackground(new java.awt.Color(85, 20, 24));
    header.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            15, 20, 15, 20
        )
    );

    javax.swing.JLabel heading = new javax.swing.JLabel(
        "▣  CLASSIFIED FILE"
    );

    heading.setForeground(new java.awt.Color(255, 220, 210));
    heading.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 17
    ));

    javax.swing.JLabel secret = new javax.swing.JLabel(
        "TOP SECRET"
    );

    secret.setForeground(new java.awt.Color(255, 100, 100));
    secret.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));

    header.add(heading, java.awt.BorderLayout.WEST);
    header.add(secret, java.awt.BorderLayout.EAST);

    // KONTEN
    javax.swing.JPanel content = new javax.swing.JPanel(
        new java.awt.GridLayout(1, 2, 20, 0)
    );

    content.setBackground(new java.awt.Color(29, 26, 24));
    content.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            20, 20, 20, 20
        )
    );

    // FOTO
    javax.swing.JPanel photoPanel = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );

    photoPanel.setBackground(new java.awt.Color(38, 33, 29));
    photoPanel.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(120, 95, 65), 2
        )
    );

    java.net.URL imageURL =
        getClass().getResource("/assets/family_photo_room3.png");

    if (imageURL != null) {
        javax.swing.ImageIcon original =
            new javax.swing.ImageIcon(imageURL);

        java.awt.Image scaled = original.getImage()
            .getScaledInstance(
                275, 265, java.awt.Image.SCALE_SMOOTH
            );

        javax.swing.JLabel photo = new javax.swing.JLabel(
            new javax.swing.ImageIcon(scaled)
        );

        photo.setHorizontalAlignment(
            javax.swing.SwingConstants.CENTER
        );

        photoPanel.add(photo, java.awt.BorderLayout.CENTER);

    } else {
        javax.swing.JLabel missing = new javax.swing.JLabel(
            "PHOTO NOT FOUND"
        );

        missing.setForeground(java.awt.Color.WHITE);
        missing.setHorizontalAlignment(
            javax.swing.SwingConstants.CENTER
        );

        photoPanel.add(missing);
    }

    // INFORMASI FOTO
    javax.swing.JPanel info = new javax.swing.JPanel(
        new java.awt.BorderLayout(0, 15)
    );

    info.setBackground(new java.awt.Color(29, 26, 24));

    javax.swing.JLabel title = new javax.swing.JLabel(
        "FAMILY PHOTOGRAPH"
    );

    title.setForeground(new java.awt.Color(230, 205, 170));
    title.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 17
    ));

    javax.swing.JLabel category = new javax.swing.JLabel(
        "PERSONAL EVIDENCE / CLASSIFIED"
    );

    category.setForeground(new java.awt.Color(190, 65, 65));
    category.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 10
    ));

    javax.swing.JPanel titlePanel = new javax.swing.JPanel(
        new java.awt.BorderLayout(0, 8)
    );

    titlePanel.setBackground(new java.awt.Color(29, 26, 24));
    titlePanel.add(title, java.awt.BorderLayout.NORTH);
    titlePanel.add(category, java.awt.BorderLayout.SOUTH);

    javax.swing.JTextArea description =
        new javax.swing.JTextArea(message);

    description.setEditable(false);
    description.setLineWrap(true);
    description.setWrapStyleWord(true);
    description.setBackground(new java.awt.Color(29, 26, 24));
    description.setForeground(new java.awt.Color(220, 210, 190));
    description.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.PLAIN, 12
    ));
    description.setMargin(new java.awt.Insets(5, 0, 5, 5));

    javax.swing.JScrollPane scroll =
        new javax.swing.JScrollPane(description);

    scroll.setBorder(null);
    scroll.getViewport().setBackground(
        new java.awt.Color(29, 26, 24)
    );

    info.add(titlePanel, java.awt.BorderLayout.NORTH);
    info.add(scroll, java.awt.BorderLayout.CENTER);

    content.add(photoPanel);
    content.add(info);

    // FOOTER
    javax.swing.JPanel footer = new javax.swing.JPanel(
        new java.awt.FlowLayout(
            java.awt.FlowLayout.RIGHT, 15, 12
        )
    );

    footer.setBackground(new java.awt.Color(18, 17, 17));

    javax.swing.JButton close = new javax.swing.JButton(
        "CLOSE DOCUMENT"
    );

    close.setBackground(new java.awt.Color(100, 25, 30));
    close.setForeground(java.awt.Color.WHITE);
    close.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));
    close.setFocusPainted(false);

    close.addActionListener(e -> dialog.dispose());

    footer.add(close);

    main.add(header, java.awt.BorderLayout.NORTH);
    main.add(content, java.awt.BorderLayout.CENTER);
    main.add(footer, java.awt.BorderLayout.SOUTH);

    dialog.setContentPane(main);
    dialog.setVisible(true);
}

    
private void showCassetteDialog(String message) {

    java.awt.Window owner =
        javax.swing.SwingUtilities.getWindowAncestor(this);

    javax.swing.JDialog dialog = new javax.swing.JDialog(
        owner,
        "AUDIO RECORDING",
        java.awt.Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(560, 430);
    dialog.setLocationRelativeTo(this);

    javax.swing.JPanel main = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );

    main.setBackground(new java.awt.Color(17, 17, 20));
    main.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(125, 35, 35), 2
        )
    );

    // HEADER
    javax.swing.JPanel header = new javax.swing.JPanel(
        new java.awt.BorderLayout()
    );
    header.setBackground(new java.awt.Color(85, 20, 24));
    header.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            14, 20, 14, 20
        )
    );

    javax.swing.JLabel heading = new javax.swing.JLabel(
        "▣  CLASSIFIED AUDIO FILE"
    );
    heading.setForeground(new java.awt.Color(255, 220, 210));
    heading.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 16
    ));

    javax.swing.JLabel secret = new javax.swing.JLabel(
        "REC #004"
    );
    secret.setForeground(new java.awt.Color(255, 100, 100));
    secret.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));

    header.add(heading, java.awt.BorderLayout.WEST);
    header.add(secret, java.awt.BorderLayout.EAST);

    // CONTENT
    javax.swing.JPanel content = new javax.swing.JPanel(
        new java.awt.GridLayout(2, 1, 0, 12)
    );
    content.setBackground(new java.awt.Color(24, 23, 23));
    content.setBorder(
        javax.swing.BorderFactory.createEmptyBorder(
            18, 22, 12, 22
        )
    );

    // CASSETTE PLAYER
    javax.swing.JPanel player = new javax.swing.JPanel(
        new java.awt.BorderLayout(0, 15)
    );
    player.setBackground(new java.awt.Color(35, 32, 29));
    player.setBorder(
        javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(
                new java.awt.Color(105, 80, 58), 2
            ),
            javax.swing.BorderFactory.createEmptyBorder(
                15, 18, 15, 18
            )
        )
    );

    javax.swing.JLabel cassetteTitle = new javax.swing.JLabel(
        "UNKNOWN CASSETTE  /  SIDE A"
    );
    cassetteTitle.setForeground(new java.awt.Color(220, 200, 165));
    cassetteTitle.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 13
    ));
    cassetteTitle.setHorizontalAlignment(
        javax.swing.SwingConstants.CENTER
    );

    javax.swing.JPanel tape = new javax.swing.JPanel(
        new java.awt.GridLayout(1, 3, 10, 0)
    );
    tape.setBackground(new java.awt.Color(35, 32, 29));
    tape.setBorder(
        javax.swing.BorderFactory.createLineBorder(
            new java.awt.Color(130, 110, 85), 2
        )
    );

    javax.swing.JLabel reel1 = new javax.swing.JLabel("◉");
    javax.swing.JLabel tapeLabel = new javax.swing.JLabel(
        "19 / 4 / 8"
    );
    javax.swing.JLabel reel2 = new javax.swing.JLabel("◉");

    reel1.setFont(new java.awt.Font("Monospaced", 35, 35));
    reel2.setFont(new java.awt.Font("Monospaced", 35, 35));
    tapeLabel.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 14
    ));

    reel1.setForeground(new java.awt.Color(190, 150, 100));
    reel2.setForeground(new java.awt.Color(190, 150, 100));
    tapeLabel.setForeground(new java.awt.Color(210, 75, 65));

    reel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    reel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    tapeLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

    tape.add(reel1);
    tape.add(tapeLabel);
    tape.add(reel2);

    javax.swing.JLabel status = new javax.swing.JLabel(
        "STATUS: STANDBY"
    );
    status.setForeground(new java.awt.Color(190, 75, 65));
    status.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 11
    ));
    status.setHorizontalAlignment(
        javax.swing.SwingConstants.CENTER
    );

    javax.swing.JPanel controls = new javax.swing.JPanel(
        new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 0)
    );
    controls.setBackground(new java.awt.Color(35, 32, 29));

    javax.swing.JButton play = new javax.swing.JButton("▶ PLAY");
    javax.swing.JButton stop = new javax.swing.JButton("■ STOP");

    for (javax.swing.JButton button :
            new javax.swing.JButton[]{play, stop}) {
        button.setBackground(new java.awt.Color(85, 20, 24));
        button.setForeground(java.awt.Color.WHITE);
        button.setFont(new java.awt.Font(
            "Monospaced", java.awt.Font.BOLD, 12
        ));
        button.setFocusPainted(false);
        button.setBorder(
            javax.swing.BorderFactory.createEmptyBorder(
                9, 22, 9, 22
            )
        );
    }

    controls.add(play);
    controls.add(stop);

    javax.swing.JPanel playerBottom = new javax.swing.JPanel(
        new java.awt.BorderLayout(0, 10)
    );
    playerBottom.setBackground(new java.awt.Color(35, 32, 29));
    playerBottom.add(status, java.awt.BorderLayout.NORTH);
    playerBottom.add(controls, java.awt.BorderLayout.SOUTH);

    player.add(cassetteTitle, java.awt.BorderLayout.NORTH);
    player.add(tape, java.awt.BorderLayout.CENTER);
    player.add(playerBottom, java.awt.BorderLayout.SOUTH);

    // TRANSKRIP
    javax.swing.JPanel transcript = new javax.swing.JPanel(
        new java.awt.BorderLayout(0, 8)
    );
    transcript.setBackground(new java.awt.Color(24, 23, 23));

    javax.swing.JLabel transcriptTitle = new javax.swing.JLabel(
        "TRANSCRIPT / RECORDED MESSAGE"
    );
    transcriptTitle.setForeground(new java.awt.Color(205, 85, 75));
    transcriptTitle.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));

    javax.swing.JTextArea text = new javax.swing.JTextArea(message);
    text.setEditable(false);
    text.setLineWrap(true);
    text.setWrapStyleWord(true);
    text.setBackground(new java.awt.Color(24, 23, 23));
    text.setForeground(new java.awt.Color(215, 205, 185));
    text.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.PLAIN, 12
    ));

    javax.swing.JScrollPane scroll =
        new javax.swing.JScrollPane(text);
    scroll.setBorder(null);
    scroll.getViewport().setBackground(
        new java.awt.Color(24, 23, 23)
    );

    transcript.add(transcriptTitle, java.awt.BorderLayout.NORTH);
    transcript.add(scroll, java.awt.BorderLayout.CENTER);

    content.add(player);
    content.add(transcript);

    // AUDIO PLAYER
    final javax.sound.sampled.Clip[] audio = {null};

    play.addActionListener(e -> {
        try {
            if (audio[0] != null && audio[0].isRunning()) {
                return;
            }

            java.net.URL soundURL =
                getClass().getResource("/audio/recording.wav");

            if (soundURL == null) {
                status.setText("STATUS: AUDIO FILE NOT FOUND");
                return;
            }

            javax.sound.sampled.AudioInputStream stream =
                javax.sound.sampled.AudioSystem
                    .getAudioInputStream(soundURL);

            audio[0] = javax.sound.sampled.AudioSystem.getClip();
            audio[0].open(stream);
            stream.close();

            audio[0].addLineListener(event -> {
                if (event.getType() ==
                        javax.sound.sampled.LineEvent.Type.STOP) {
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        status.setText("STATUS: PLAYBACK FINISHED");
                    });
                }
            });

            status.setText("STATUS: PLAYING RECORDING...");
            audio[0].start();

        } catch (Exception ex) {
            status.setText("STATUS: PLAYBACK ERROR");
            ex.printStackTrace();
        }
    });

    stop.addActionListener(e -> {
        if (audio[0] != null) {
            audio[0].stop();
            audio[0].close();
            audio[0] = null;
        }
        status.setText("STATUS: PLAYBACK STOPPED");
    });

    javax.swing.JPanel footer = new javax.swing.JPanel(
        new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 15, 12)
    );
    footer.setBackground(new java.awt.Color(17, 17, 20));

    javax.swing.JButton close = new javax.swing.JButton(
        "CLOSE RECORDING"
    );
    close.setBackground(new java.awt.Color(85, 20, 24));
    close.setForeground(java.awt.Color.WHITE);
    close.setFont(new java.awt.Font(
        "Monospaced", java.awt.Font.BOLD, 12
    ));
    close.setFocusPainted(false);

    close.addActionListener(e -> dialog.dispose());
    footer.add(close);

    dialog.addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
        public void windowClosed(java.awt.event.WindowEvent e) {
            if (audio[0] != null) {
                audio[0].stop();
                audio[0].close();
                audio[0] = null;
            }
        }
    });

    main.add(header, java.awt.BorderLayout.NORTH);
    main.add(content, java.awt.BorderLayout.CENTER);
    main.add(footer, java.awt.BorderLayout.SOUTH);

    dialog.setContentPane(main);
    dialog.setVisible(true);
}
    
private void showFinalDoorPuzzle() {

    int found = 0;

    for (InteractableObject obj : room4.getInteractableObjects()) {

        if (obj.getType() == ObjectType.NOTE
                && obj.isInspected()) {
            found++;
        }
    }

    if (found < 4) {

        showHorrorMessage(
            "EMERGENCY EXIT",
            "ACCESS INCOMPLETE",
            "Panel pintu membutuhkan empat digit.\n\n"
            + "Kamu baru menemukan "
            + found + " dari 4 bukti.\n\n"
            + "Periksa tabung eksperimen, monitor utama, "
            + "dokumen rahasia, dan rekaman terakhir."
        );

        return;
    }

    String code = showSecurityCodeDialog();

    if (code == null) {
        return;
    }

    if (code.trim().equals(FINAL_DOOR_CODE)) {

        finalDoorUnlocked = true;

        storyEvent.show(
            "THE FINAL TRUTH IS WAITING...",
            300
        );

        audioManager.playOnce("/audio/horror.wav");

        showHorrorMessage(
            "ACCESS GRANTED",
            "EMERGENCY EXIT UNLOCKED",
            "Kode diterima.\n\n"
            + "Kunci pintu terbuka perlahan.\n\n"
            + "Di balik pintu, kamu melihat sebuah ruangan "
            + "yang selama ini hanya muncul dalam ingatanmu.\n\n"
            + "Tempat semuanya dimulai..."
        );

    } else {

        showHorrorMessage(
            "ACCESS DENIED",
            "INVALID CODE",
            "Kode yang kamu masukkan salah.\n\n"
            + "Periksa kembali semua bukti yang telah ditemukan."
        );
    }
}
    
private void showCinematicTerminal(
    String chapter,
    String title,
    String message,
    Color accent,
    boolean upload
) {

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(this),
        chapter,
        Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(760, 520);
    dialog.setLocationRelativeTo(this);

    Color background = new Color(5, 7, 11);
    Color panel = new Color(13, 16, 22);
    Color muted = new Color(145, 150, 155);

    JPanel main = new JPanel(new BorderLayout());
    main.setBackground(background);
    main.setBorder(
        BorderFactory.createLineBorder(accent, 2)
    );

    // HEADER
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(new Color(30, 12, 17));
    header.setBorder(
        BorderFactory.createEmptyBorder(13, 20, 13, 20)
    );

    JLabel system = new JLabel(
        "▣ CENTRAL FACILITY  /  TERMINAL 019"
    );

    system.setForeground(new Color(235, 170, 165));
    system.setFont(
        new Font("Monospaced", Font.BOLD, 13)
    );

    JLabel status = new JLabel("● CONNECTION ACTIVE");
    status.setForeground(accent);
    status.setFont(
        new Font("Monospaced", Font.BOLD, 10)
    );

    header.add(system, BorderLayout.WEST);
    header.add(status, BorderLayout.EAST);

    // CONTENT
    JPanel content = new JPanel();
    content.setLayout(
        new BoxLayout(content, BoxLayout.Y_AXIS)
    );
    content.setBackground(background);
    content.setBorder(
        BorderFactory.createEmptyBorder(35, 45, 25, 45)
    );

    JLabel chapterLabel = new JLabel(chapter);
    chapterLabel.setForeground(accent);
    chapterLabel.setFont(
        new Font("Monospaced", Font.BOLD, 12)
    );
    chapterLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

    JPanel heading = createGlitchPanel(title, accent);

heading.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel divider = new JLabel(
        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    );
    divider.setForeground(accent);
    divider.setAlignmentX(Component.CENTER_ALIGNMENT);

    JTextArea story = new JTextArea();
    story.setEditable(false);
    story.setFocusable(false);
    story.setLineWrap(true);
    story.setWrapStyleWord(true);
    story.setBackground(panel);
    story.setForeground(new Color(220, 220, 215));
    story.setFont(
        new Font("Monospaced", Font.PLAIN, 13)
    );
    story.setBorder(
        BorderFactory.createEmptyBorder(22, 22, 22, 22)
    );

    JScrollPane scroll = new JScrollPane(story);
    scroll.setBorder(
        BorderFactory.createLineBorder(
            new Color(65, 70, 78)
        )
    );
    scroll.setBackground(panel);
    scroll.setPreferredSize(new Dimension(660, 220));

    JLabel footer = new JLabel(
        "SUBJECT 019  //  MEMORY RESTORATION COMPLETE"
    );
    footer.setForeground(muted);
    footer.setFont(
        new Font("Monospaced", Font.PLAIN, 10)
    );
    footer.setAlignmentX(Component.CENTER_ALIGNMENT);

    JProgressBar progress = new JProgressBar(0, 100);
    progress.setValue(0);
    progress.setStringPainted(true);
    progress.setString("INITIALIZING...");
    progress.setForeground(accent);
    progress.setBackground(new Color(25, 27, 33));
    progress.setBorderPainted(false);
    progress.setPreferredSize(new Dimension(650, 18));
    progress.setMaximumSize(new Dimension(650, 18));

    content.add(chapterLabel);
    content.add(Box.createVerticalStrut(12));
    content.add(heading);
    content.add(Box.createVerticalStrut(12));
    content.add(divider);
    content.add(Box.createVerticalStrut(24));
    content.add(scroll);
    content.add(Box.createVerticalStrut(20));

    if (upload) {
        content.add(progress);
        content.add(Box.createVerticalStrut(15));
    }

    content.add(footer);

    // BUTTON
    JPanel bottom = new JPanel(
        new FlowLayout(FlowLayout.CENTER)
    );
    bottom.setBackground(background);
    bottom.setBorder(
        BorderFactory.createEmptyBorder(10, 15, 20, 15)
    );

    JButton continueButton = new JButton("CONTINUE");

    continueButton.setBackground(new Color(40, 42, 49));
    continueButton.setForeground(Color.WHITE);
    continueButton.setFont(
        new Font("Monospaced", Font.BOLD, 12)
    );
    continueButton.setFocusPainted(false);
    continueButton.setBorder(
        BorderFactory.createLineBorder(accent, 1)
    );
    continueButton.setPreferredSize(
        new Dimension(180, 38)
    );

    continueButton.addActionListener(e -> dialog.dispose());

    bottom.add(continueButton);

    main.add(header, BorderLayout.NORTH);
    main.add(content, BorderLayout.CENTER);
    main.add(bottom, BorderLayout.SOUTH);

    dialog.setContentPane(main);
    
    final int[] flickerCount = {0};

Timer flickerTimer = new Timer(180, e -> {

    flickerCount[0]++;

    if (flickerCount[0] % 2 == 0) {
        main.setBackground(new Color(5, 7, 11));
    } else {
        main.setBackground(new Color(10, 8, 13));
    }

    main.repaint();

    if (flickerCount[0] >= 8) {
        ((Timer) e.getSource()).stop();
        main.setBackground(new Color(5, 7, 11));
        main.repaint();
    }
});

flickerTimer.start();
    // ANIMASI TEKS
    String[] lines = message.split("\n", -1);

    final int[] lineIndex = {0};
    final int[] charIndex = {0};

    Timer textTimer = new Timer(24, e -> {

        if (lineIndex[0] >= lines.length) {
            ((Timer) e.getSource()).stop();
            continueButton.setEnabled(true);
            return;
        }

        String line = lines[lineIndex[0]];

        if (charIndex[0] < line.length()) {

            story.append(
                String.valueOf(line.charAt(charIndex[0]))
            );

            charIndex[0]++;

        } else {

            story.append("\n");
            lineIndex[0]++;
            charIndex[0] = 0;
        }

        story.setCaretPosition(
            story.getDocument().getLength()
        );
    });

    continueButton.setEnabled(false);

    // PROGRESS BAR UNTUK UPLOAD
    if (upload) {

        final int[] value = {0};

        Timer progressTimer = new Timer(70, e -> {

            value[0] += 2;

            if (value[0] > 100) {
                value[0] = 100;
            }

            progress.setValue(value[0]);

            if (value[0] < 30) {
                progress.setString("ACCESSING DATABASE...");
            } else if (value[0] < 65) {
                progress.setString("UPLOADING EXPERIMENT DATA...");
            } else if (value[0] < 100) {
                progress.setString("TRANSMITTING FILES...");
            } else {
                progress.setString("UPLOAD COMPLETED");
                ((Timer) e.getSource()).stop();
            }
        });

        progressTimer.start();
    }

    textTimer.start();

dialog.setVisible(true);

textTimer.stop();
}
    
private void showTrueEnding() {

    showCinematicTerminal(
        "ENDING 01  /  TRUTH",
        "THE TRUTH REVEALED",

        "Kamu memilih mengunggah seluruh data "
        + "eksperimen ke jaringan publik.\n\n"
        + "Nama para peneliti, laporan pasien, "
        + "dan seluruh kejahatan fasilitas "
        + "akhirnya diketahui dunia.\n\n"
        + "Beberapa saat kemudian, layar monitor "
        + "menampilkan pesan:\n\n"
        + "\"UPLOAD COMPLETED.\"\n\n"
        + "Untuk pertama kalinya, kamu bebas "
        + "dari masa lalu yang selama ini menghantuimu.\n\n"
        + "Namun sebelum layar mati, muncul satu pesan:\n\n"
        + "\"SUBJECT 020: ACTIVATED.\"\n\n"
        + "THE TRUTH IS OUT.\n"
        + "BUT THE EXPERIMENT CONTINUES.",

        new Color(65, 205, 125),
        true
    );
}
    
private void showBadEnding() {

    showCinematicTerminal(
        "ENDING 02  /  CLASSIFIED",
        "THE LAST SECRET",

        "Kamu memilih mengabaikan peringatan terminal "
        + "dan menghapus seluruh bukti eksperimen.\n\n"
        + "Tidak ada lagi dokumen.\n"
        + "Tidak ada lagi rekaman.\n"
        + "Tidak ada lagi bukti yang bisa ditemukan.\n\n"
        + "Kamu meninggalkan fasilitas itu "
        + "dan mencoba memulai hidup baru.\n\n"
        + "Beberapa minggu kemudian, sebuah pesan "
        + "muncul di ponselmu:\n\n"
        + "\"WE KNOW WHAT YOU REMEMBER.\"\n\n"
        + "Kamu menyadari bahwa mereka "
        + "belum pernah berhenti mengawasimu.\n\n"
        + "THE SECRET REMAINS BURIED.",

        new Color(205, 55, 55),
        false
    );
}

private JPanel createGlitchPanel(String text, Color accent) {

    JPanel panel = new JPanel() {

        private int glitchOffset = 0;
        private int tick = 0;

        private final Timer glitchTimer = new Timer(100, e -> {
            tick++;

            if (tick % 3 == 0) {
                glitchOffset = (int) (Math.random() * 7) - 3;
            } else {
                glitchOffset = 0;
            }

            repaint();
        });

        {
            setOpaque(false);
            setPreferredSize(new Dimension(600, 65));
            glitchTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            Font font = new Font(
                "Serif",
                Font.BOLD,
                32
            );

            g2.setFont(font);

            FontMetrics fm = g2.getFontMetrics();

            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = 43;

            // SHADOW
            g2.setColor(new Color(100, 0, 0, 120));
            g2.drawString(
                text,
                x + 3 + glitchOffset,
                y + 2
            );

            // GLITCH RED
            g2.setColor(new Color(255, 35, 45, 100));
            g2.drawString(
                text,
                x - 2 - glitchOffset,
                y
            );

            // MAIN TEXT
            g2.setColor(Color.WHITE);
            g2.drawString(text, x, y);

            // SCAN LINE
            g2.setColor(new Color(255, 255, 255, 20));

            int scanY = (tick * 5) % Math.max(1, getHeight());

            g2.drawLine(
                0,
                scanY,
                getWidth(),
                scanY
            );

            g2.dispose();
        }
    };

    return panel;
}


}
