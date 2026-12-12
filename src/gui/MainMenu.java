
package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenu extends JPanel {

    private final Runnable newGameAction;
    private final Runnable howToPlayAction;
    private final Runnable exitAction;

    private final Color RED = new Color(180, 35, 45);

    public MainMenu(
            Runnable newGameAction,
            Runnable howToPlayAction,
            Runnable exitAction) {

        this.newGameAction = newGameAction;
        this.howToPlayAction = howToPlayAction;
        this.exitAction = exitAction;

        setLayout(new BorderLayout());
        setBackground(new Color(8, 9, 13));

        createMenu();
    }

    private void createMenu() {

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.setBorder(BorderFactory.createEmptyBorder(
                75, 75, 50, 0
        ));

        // SMALL LABEL
        JLabel topLabel = new JLabel(
                "CLASSIFIED FACILITY  //  SUBJECT 019"
        );

        topLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
        topLabel.setForeground(RED);
        topLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // MAIN TITLE
        JLabel title = new JLabel("THE LAST");
        title.setFont(new Font("Serif", Font.BOLD, 65));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title2 = new JLabel("ROOM");
        title2.setFont(new Font("Serif", Font.BOLD, 80));
        title2.setForeground(RED);
        title2.setAlignmentX(Component.LEFT_ALIGNMENT);

        // SUBTITLE
        JLabel subtitle = new JLabel(
                "SOME MEMORIES SHOULD NEVER BE FOUND"
        );

        subtitle.setFont(new Font("Monospaced", Font.PLAIN, 11));
        subtitle.setForeground(new Color(175, 175, 175));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // DECORATIVE LINE
        JPanel line = new JPanel();
        line.setBackground(RED);
        line.setMaximumSize(new Dimension(310, 2));
        line.setPreferredSize(new Dimension(310, 2));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);

        // MENU BUTTONS
        HorrorButton newGame = new HorrorButton("NEW GAME");
        HorrorButton instructions = new HorrorButton("HOW TO PLAY");
        HorrorButton exit = new HorrorButton("EXIT");

        newGame.addActionListener(e -> {
            if (this.newGameAction != null) {
                this.newGameAction.run();
            }
        });

        instructions.addActionListener(e -> {
            if (this.howToPlayAction != null) {
                this.howToPlayAction.run();
            }
        });

        exit.addActionListener(e -> showExitDialog());

        content.add(topLabel);
        content.add(Box.createVerticalStrut(35));

        content.add(title);
        content.add(title2);

        content.add(Box.createVerticalStrut(12));
        content.add(subtitle);

        content.add(Box.createVerticalStrut(20));
        content.add(line);

        content.add(Box.createVerticalStrut(45));
        content.add(newGame);

        content.add(Box.createVerticalStrut(14));
        content.add(instructions);

        content.add(Box.createVerticalStrut(14));
        content.add(exit);

        content.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
                "SYSTEM VERSION 1.0  |  EXPERIMENT LOG 019"
        );

        footer.setFont(new Font("Monospaced", Font.PLAIN, 10));
        footer.setForeground(new Color(100, 100, 100));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(Box.createVerticalStrut(35));
        content.add(footer);

        add(content, BorderLayout.WEST);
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

        // DARK BACKGROUND
        GradientPaint background = new GradientPaint(
                0, 0, new Color(25, 20, 23),
                w, h, new Color(3, 4, 8)
        );

        g2.setPaint(background);
        g2.fillRect(0, 0, w, h);

        // RED LIGHT ON RIGHT SIDE
        g2.setColor(new Color(130, 10, 20, 35));

        for (int i = 0; i < 8; i++) {
            int size = 350 - (i * 35);

            g2.fillOval(
                    w - 300 - size / 2,
                    h / 2 - size / 2,
                    size,
                    size
            );
        }

        // DOOR SILHOUETTE
        int doorX = w - 350;
        int doorY = 65;
        int doorW = 245;
        int doorH = 470;

        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(doorX, doorY, doorW, doorH);

        g2.setStroke(new BasicStroke(4));
        g2.setColor(new Color(110, 35, 42, 150));
        g2.drawRect(doorX, doorY, doorW, doorH);

        g2.setStroke(new BasicStroke(2));
        g2.setColor(new Color(90, 90, 90, 50));
        g2.drawRect(
                doorX + 15,
                doorY + 15,
                doorW - 30,
                doorH - 30
        );

        // DOOR HANDLE
        g2.setColor(new Color(150, 35, 40));
        g2.fillOval(
                doorX + doorW - 45,
                doorY + doorH / 2,
                12,
                12
        );

        // SCAN LINES
        g2.setColor(new Color(255, 255, 255, 8));

        for (int y = 0; y < h; y += 4) {
            g2.drawLine(0, y, w, y);
        }

        // TOP STATUS
        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        g2.setColor(new Color(160, 45, 50));

        g2.drawString(
                "WARNING: RESTRICTED AREA",
                w - 290,
                35
        );

        // BOTTOM STATUS
        g2.setColor(new Color(100, 100, 100));

        g2.drawString(
                "MEMORY RECOVERY SYSTEM // OFFLINE",
                w - 320,
                h - 25
        );

        g2.dispose();
    }

    // CUSTOM HORROR BUTTON
    private class HorrorButton extends JButton {

        private boolean hovered = false;

        public HorrorButton(String text) {

            super(text);

            setFont(new Font("Monospaced", Font.BOLD, 15));
            setForeground(new Color(210, 210, 210));

            setHorizontalAlignment(SwingConstants.LEFT);

            setPreferredSize(new Dimension(310, 48));
            setMaximumSize(new Dimension(310, 48));
            setMinimumSize(new Dimension(310, 48));

            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);

            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (hovered) {
                g2.setColor(new Color(125, 20, 30, 100));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(RED);
            } else {
                g2.setColor(new Color(65, 65, 70, 100));
            }

            g2.fillRect(0, 0, 4, getHeight());

            if (hovered) {
                g2.setColor(RED);
            } else {
                g2.setColor(new Color(80, 80, 85));
            }

            g2.setStroke(new BasicStroke(1));
            g2.drawLine(
                    0, getHeight() - 1,
                    getWidth(), getHeight() - 1
            );

            g2.setFont(getFont());
            g2.setColor(
                    hovered ? Color.WHITE :
                    new Color(190, 190, 190)
            );

            g2.drawString(
                    hovered ? "> " + getText() : "   " + getText(),
                    15,
                    30
            );

            g2.dispose();
        }
    }
    
    
private void showExitDialog() {

    JDialog dialog = new JDialog(
        SwingUtilities.getWindowAncestor(this),
        "EXIT GAME",
        Dialog.ModalityType.APPLICATION_MODAL
    );

    dialog.setUndecorated(true);
    dialog.setSize(480, 270);
    dialog.setLocationRelativeTo(this);
    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    Color background = new Color(7, 8, 12);
    Color panel = new Color(17, 19, 25);
    Color red = new Color(190, 35, 45);
    Color white = new Color(225, 225, 225);

    JPanel main = new JPanel(new BorderLayout());
    main.setBackground(background);
    main.setBorder(
        BorderFactory.createLineBorder(red, 2)
    );

    // HEADER TERMINAL
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(new Color(45, 12, 17));
    header.setBorder(
        BorderFactory.createEmptyBorder(12, 18, 12, 12)
    );

    JLabel headerTitle = new JLabel(
        "▣  CENTRAL SYSTEM  /  EXIT CONFIRMATION"
    );

    headerTitle.setForeground(new Color(245, 170, 170));
    headerTitle.setFont(
        new Font("Monospaced", Font.BOLD, 11)
    );

    JButton close = new JButton("X");
    close.setForeground(white);
    close.setBackground(new Color(75, 20, 25));
    close.setFont(
        new Font("Monospaced", Font.BOLD, 12)
    );
    close.setFocusPainted(false);
    close.setBorderPainted(false);
    close.setPreferredSize(new Dimension(35, 28));
    close.setCursor(
        Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
    );

    close.addActionListener(e -> dialog.dispose());

    header.add(headerTitle, BorderLayout.CENTER);
    header.add(close, BorderLayout.EAST);

    // CONTENT
    JPanel content = new JPanel();
    content.setLayout(
        new BoxLayout(content, BoxLayout.Y_AXIS)
    );
    content.setBackground(background);
    content.setBorder(
        BorderFactory.createEmptyBorder(30, 25, 15, 25)
    );

    JLabel warning = new JLabel("WARNING: SESSION TERMINATION");
    warning.setForeground(red);
    warning.setFont(
        new Font("Monospaced", Font.BOLD, 11)
    );
    warning.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel title = new JLabel("LEAVE THE FACILITY?");
    title.setForeground(Color.WHITE);
    title.setFont(
        new Font("Serif", Font.BOLD, 25)
    );
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel message = new JLabel(
        "<html><center>"
        + "Are you sure you want to terminate<br>"
        + "your current session?"
        + "</center></html>"
    );

    message.setForeground(new Color(165, 165, 170));
    message.setFont(
        new Font("Monospaced", Font.PLAIN, 11)
    );
    message.setAlignmentX(Component.CENTER_ALIGNMENT);

    content.add(warning);
    content.add(Box.createVerticalStrut(13));
    content.add(title);
    content.add(Box.createVerticalStrut(15));
    content.add(message);

    // BUTTONS
    JPanel buttons = new JPanel(
        new FlowLayout(FlowLayout.CENTER, 15, 15)
    );

    buttons.setBackground(background);

    JButton yes = new JButton("YES, EXIT");
    JButton no = new JButton("STAY");

    yes.setBackground(new Color(100, 20, 28));
    yes.setForeground(Color.WHITE);

    no.setBackground(new Color(35, 39, 47));
    no.setForeground(Color.WHITE);

    for (JButton button : new JButton[]{yes, no}) {

        button.setFont(
            new Font("Monospaced", Font.BOLD, 12)
        );

        button.setFocusPainted(false);
        button.setBorder(
            BorderFactory.createLineBorder(
                new Color(110, 70, 75)
            )
        );

        button.setPreferredSize(
            new Dimension(150, 40)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );
    }

   yes.addActionListener(e -> {
    dialog.dispose();

    if (this.exitAction != null) {
        this.exitAction.run();
    }
});

    no.addActionListener(e -> dialog.dispose());

    buttons.add(yes);
    buttons.add(no);

    main.add(header, BorderLayout.NORTH);
    main.add(content, BorderLayout.CENTER);
    main.add(buttons, BorderLayout.SOUTH);

    dialog.setContentPane(main);
    dialog.setVisible(true);
}

    
}
