package gui;

import model.SaveSlot;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Dialog bertema THE LAST ROOM untuk menggantikan tampilan JOptionPane bawaan. */
public final class HorrorDialog {
    private static final Color BG = new Color(8, 9, 13);
    private static final Color PANEL = new Color(18, 20, 27);
    private static final Color RED = new Color(170, 35, 45);
    private static final Color TEXT = new Color(225, 225, 225);
    private static final Font MONO = new Font("Monospaced", Font.PLAIN, 13);

    private HorrorDialog() {}

    public static int showPause(Component owner) {
        final int[] selected = {-1};
        JDialog dialog = createDialog(owner, "SYSTEM PAUSED", 440, 430);
        JPanel body = body("CENTRAL SYSTEM  //  PAUSE MENU", "Permainan dijeda. Pilih tindakan berikut.");
        String[] labels = {"▶   LANJUTKAN PERMAINAN", "▣   SIMPAN PROGRESS", "▤   MUAT PROGRESS", "⌂   KEMBALI KE MENU", "×   KELUAR DARI GAME"};
        for (int i = 0; i < labels.length; i++) {
            final int value = i;
            JButton button = actionButton(labels[i]);
            button.addActionListener(e -> { selected[0] = value; dialog.dispose(); });
            body.add(button);
            body.add(Box.createVerticalStrut(8));
        }
        JButton close = actionButton("TUTUP  /  LANJUTKAN");
        close.addActionListener(e -> dialog.dispose());
        body.add(Box.createVerticalStrut(8));
        body.add(close);
        dialog.setContentPane(body);
        dialog.setVisible(true);
        return selected[0];
    }

    public static String askSlotName(Component owner) {
        JDialog dialog = createDialog(owner, "SAVE PROGRESS", 440, 235);
        JPanel body = body("MEMORY ARCHIVE  //  NEW SAVE", "Masukkan nama untuk perjalanan ini.");
        JTextField field = new JTextField();
        field.setFont(MONO); field.setForeground(TEXT); field.setCaretColor(TEXT);
        field.setBackground(new Color(28, 30, 38));
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(95, 45, 50)), new EmptyBorder(10, 12, 10, 12)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        body.add(field); body.add(Box.createVerticalStrut(16));
        final String[] value = {null};
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0)); row.setOpaque(false);
        JButton save = actionButton("SIMPAN"); JButton cancel = actionButton("BATAL");
        save.addActionListener(e -> { if (!field.getText().trim().isEmpty()) { value[0] = field.getText().trim(); dialog.dispose(); } });
        cancel.addActionListener(e -> dialog.dispose());
        row.add(save); row.add(cancel); body.add(row);
        dialog.setContentPane(body); dialog.setVisible(true);
        return value[0];
    }

    public static SaveSlot chooseSave(Component owner, List<SaveSlot> slots) {
        JDialog dialog = createDialog(owner, "LOAD PROGRESS", 560, 390);
        JPanel body = body("MEMORY ARCHIVE  //  SELECT SAVE", "Pilih perjalanan yang ingin dilanjutkan.");
        DefaultListModel<SaveSlot> model = new DefaultListModel<>();
        for (SaveSlot slot : slots) model.addElement(slot);
        JList<SaveSlot> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFont(MONO); list.setForeground(TEXT); list.setBackground(new Color(24, 26, 33));
        list.setSelectionBackground(new Color(105, 25, 34)); list.setSelectionForeground(Color.WHITE);
        list.setBorder(new EmptyBorder(8, 8, 8, 8));
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(l, value, index, selected, focus);
                SaveSlot slot = (SaveSlot) value;
                label.setText("  " + slot.getSlotName() + "   //   " + slot.getRoomName() + "   //   " + slot.getSavedAt().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
                label.setBorder(new EmptyBorder(12, 8, 12, 8)); label.setFont(MONO);
                if (!selected) { label.setBackground(new Color(24, 26, 33)); label.setForeground(TEXT); }
                return label;
            }
        });
        JScrollPane scroll = new JScrollPane(list); scroll.setBorder(BorderFactory.createLineBorder(new Color(85, 40, 45)));
        body.add(scroll); body.add(Box.createVerticalStrut(12));
        final SaveSlot[] selected = {null};
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0)); row.setOpaque(false);
        JButton load = actionButton("MUAT SAVE"); JButton cancel = actionButton("BATAL");
        load.addActionListener(e -> { selected[0] = list.getSelectedValue(); if (selected[0] != null) dialog.dispose(); });
        list.addListSelectionListener(e -> load.setEnabled(list.getSelectedValue() != null));
        load.setEnabled(false); cancel.addActionListener(e -> dialog.dispose());
        row.add(load); row.add(cancel); body.add(row);
        dialog.setContentPane(body); dialog.setVisible(true);
        return selected[0];
    }

    public static void message(Component owner, String title, String message, boolean error) {
        JDialog dialog = createDialog(owner, title, 440, 220);
        JPanel body = body(error ? "SYSTEM ALERT  //  ERROR" : "CENTRAL SYSTEM  //  NOTICE", message);
        JButton ok = actionButton("UNDERSTOOD"); ok.addActionListener(e -> dialog.dispose());
        body.add(Box.createVerticalGlue()); body.add(ok);
        dialog.setContentPane(body); dialog.setVisible(true);
    }

    private static JDialog createDialog(Component owner, String title, int width, int height) {
        Window window = owner == null ? null : SwingUtilities.getWindowAncestor(owner);
        JDialog dialog = new JDialog(window, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true); dialog.setSize(width, height); dialog.setLocationRelativeTo(owner);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        return dialog;
    }

    private static JPanel body(String heading, String description) {
        JPanel panel = new JPanel(); panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG); panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(RED, 2), new EmptyBorder(22, 26, 22, 26)));
        JLabel title = new JLabel(heading); title.setForeground(new Color(235, 125, 130)); title.setFont(new Font("Monospaced", Font.BOLD, 12)); title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel desc = new JLabel("<html><div style='width:350px'>" + escape(description) + "</div></html>"); desc.setForeground(TEXT); desc.setFont(MONO); desc.setBorder(new EmptyBorder(12, 0, 18, 0)); desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title); panel.add(desc); return panel;
    }

    private static String escape(String value) { return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>"); }

    private static JButton actionButton(String text) {
        JButton button = new JButton(text) {
            private boolean hover;
            { addMouseListener(new java.awt.event.MouseAdapter() { public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); } public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); } }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? new Color(90, 22, 30) : PANEL); g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);
                g2.setColor(hover ? new Color(225, 70, 80) : new Color(95, 48, 53)); g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 5, 5);
                g2.setFont(getFont()); g2.setColor(TEXT); FontMetrics fm = g2.getFontMetrics(); g2.drawString(getText(), 16, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        button.setFont(new Font("Monospaced", Font.BOLD, 12)); button.setForeground(TEXT); button.setPreferredSize(new Dimension(300, 42)); button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); button.setFocusPainted(false); button.setBorderPainted(false); button.setContentAreaFilled(false); button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }
}
