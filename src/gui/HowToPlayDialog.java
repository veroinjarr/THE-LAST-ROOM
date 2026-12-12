
package gui;

import javax.swing.*;
import java.awt.*;

public class HowToPlayDialog extends JDialog {

    private final Color RED = new Color(185, 35, 45);
    private final Color BG = new Color(12, 14, 18);
    private final Color PANEL = new Color(24, 26, 32);
    private final Color TEXT = new Color(215, 215, 215);

    public HowToPlayDialog(Window parent) {

        super(parent, "HOW TO PLAY", ModalityType.APPLICATION_MODAL);

        setUndecorated(true);
        setSize(700, 570);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RED, 2),
                BorderFactory.createEmptyBorder(22, 25, 20, 25)
        ));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);

        JLabel title = new JLabel("  SYSTEM MANUAL // 019");
        title.setFont(new Font("Monospaced", Font.BOLD, 18));
        title.setForeground(RED);

        JLabel status = new JLabel("PLAYER GUIDE");
        status.setFont(new Font("Monospaced", Font.BOLD, 11));
        status.setForeground(new Color(130, 130, 130));

        header.add(title, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        // CONTENT
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(PANEL);
        content.setBorder(BorderFactory.createEmptyBorder(
                20, 22, 20, 22
        ));

        addSection(content, "01 // MOVEMENT",
                "Gunakan tombol berikut untuk menggerakkan karakter.");

        addControl(content, "W / A / S / D",
                "Bergerak ke atas, kiri, bawah, dan kanan.");

        addControl(content, "ARROW KEYS",
                "Alternatif untuk menggerakkan karakter.");

        addSection(content, "02 // INTERACTION",
                "Dekati objek dan periksa benda-benda di sekitar.");

        addControl(content, "E",
                "Berinteraksi dengan objek, pintu, dan petunjuk.");

        addSection(content, "03 // INVENTORY",
                "Perhatikan barang yang berhasil kamu temukan.");

        addControl(content, "I",
                "Membuka inventory.");

        addSection(content, "04 // SURVIVAL & PUZZLES",
                "Baca setiap catatan dan kumpulkan informasi penting.");

        addBullet(content,
                "Periksa semua dokumen dan benda misterius.");

        addBullet(content,
                "Gunakan petunjuk untuk menyelesaikan teka-teki.");

        addBullet(content,
                "Perhatikan kondisi ruangan dan lingkungan.");

        addBullet(content,
                "Temukan jalan keluar dan ungkap rahasia fasilitas.");

       
        // STORY
        addSection(content, "05 // THE STORY",
                "A memory buried inside a forgotten facility.");

        addParagraph(content,
                "Kamu terbangun di sebuah ruangan asing tanpa mengingat "
                + "bagaimana kamu bisa sampai di sana. "
                + "Tempat ini tampak seperti fasilitas penelitian "
                + "yang telah lama ditinggalkan.");

        addParagraph(content,
                "Saat menjelajahi setiap ruangan, kamu menemukan "
                + "catatan, foto, rekaman, dan berbagai petunjuk "
                + "yang seolah menyimpan bagian dari masa lalumu.");

        addParagraph(content,
                "Namun, semakin banyak rahasia yang terungkap, "
                + "semakin kamu menyadari bahwa ada sesuatu "
                + "yang tidak beres dengan tempat ini...");

        // OBJECTIVES
        addSection(content, "06 // YOUR OBJECTIVE",
                "Your mission is simple. But the truth is not.");

        addBullet(content,
                "Jelajahi empat ruangan di dalam fasilitas.");

        addBullet(content,
                "Temukan dan kumpulkan semua petunjuk tersembunyi.");

        addBullet(content,
                "Pecahkan teka-teki untuk membuka akses ruangan.");

        addBullet(content,
                "Cari tahu identitas sebenarnya dari Subject 019.");

        addBullet(content,
                "Tentukan pilihan terakhir dan hadapi konsekuensinya.");
        

        // WARNING
        addSection(content, "07 // WARNING",
                "Not every memory should be remembered. "
                + "Not every truth should be revealed.");


        // SCROLL
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(65, 40, 45)
        ));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(PANEL);

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(BG);

        JLabel warning = new JLabel(
                "WARNING: YOUR MEMORY MAY NOT BE TRUSTWORTHY."
        );
        warning.setFont(new Font("Monospaced", Font.PLAIN, 10));
        warning.setForeground(new Color(145, 65, 65));

        JButton back = new JButton("BACK TO MAIN MENU");
        back.setFont(new Font("Monospaced", Font.BOLD, 12));
        back.setForeground(Color.WHITE);
        back.setBackground(new Color(75, 25, 32));
        back.setFocusPainted(false);
        back.setBorder(BorderFactory.createLineBorder(RED));
        back.setPreferredSize(new Dimension(190, 40));
        back.setCursor(new Cursor(Cursor.HAND_CURSOR));

        back.addActionListener(e -> dispose());

        footer.add(warning, BorderLayout.WEST);
        footer.add(back, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);
        main.add(scroll, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        add(main);
    }

    private void addSection(
            JPanel panel, String title, String description) {

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Monospaced", Font.BOLD, 14));
        heading.setForeground(RED);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detail = new JLabel(description);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detail.setForeground(TEXT);
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(detail);
        panel.add(Box.createVerticalStrut(12));
    }

    private void addControl(
            JPanel panel, String key, String description) {

        JPanel row = new JPanel(new BorderLayout(15, 0));
        row.setBackground(PANEL);
        row.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 30
        ));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel keyLabel = new JLabel("[" + key + "]");
        keyLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        keyLabel.setForeground(new Color(230, 75, 75));
        keyLabel.setPreferredSize(new Dimension(150, 25));

        JLabel detail = new JLabel(description);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detail.setForeground(TEXT);

        row.add(keyLabel, BorderLayout.WEST);
        row.add(detail, BorderLayout.CENTER);

        panel.add(row);
        panel.add(Box.createVerticalStrut(7));
    }

    private void addBullet(JPanel panel, String message) {

        JLabel bullet = new JLabel("   > " + message);
        bullet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bullet.setForeground(TEXT);
        bullet.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(bullet);
        panel.add(Box.createVerticalStrut(6));
    }
    
    private void addParagraph(JPanel panel, String message) {

        JTextArea paragraph = new JTextArea(message);

        paragraph.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        paragraph.setForeground(TEXT);
        paragraph.setBackground(PANEL);

        paragraph.setLineWrap(true);
        paragraph.setWrapStyleWord(true);
        paragraph.setEditable(false);
        paragraph.setFocusable(false);

        paragraph.setBorder(BorderFactory.createEmptyBorder(
                0, 0, 10, 0
        ));

        paragraph.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(paragraph);
    }

}
