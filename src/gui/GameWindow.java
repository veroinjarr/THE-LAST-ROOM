
package gui;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JOptionPane;

public class GameWindow extends JFrame {

    private CardLayout cardLayout;

    private JPanel mainPanel;

    private GamePanel gamePanel;

    public GameWindow() {

        setTitle("THE LAST ROOM: Forgotten Memories");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(960, 640);

        setMinimumSize(new Dimension(960, 640));

        setResizable(false);

        setLocationRelativeTo(null);

        cardLayout = new CardLayout();

        mainPanel = new JPanel(cardLayout);

        // Membuat menu utama
        MainMenu mainMenu = new MainMenu(
            this::startGame,
            this::showInstructions,
            this::exitGame
        );

        // Membuat gameplay dan aksi kembali ke menu
        gamePanel = new GamePanel(() -> {
            cardLayout.show(mainPanel, "MENU");
        });

        // Memasukkan panel ke CardLayout
        mainPanel.add(mainMenu, "MENU");

        mainPanel.add(gamePanel, "GAME");

        add(mainPanel);

        cardLayout.show(mainPanel, "MENU");

    }

    // Memulai permainan
    private void startGameAfterTransition() {

        cardLayout.show(mainPanel, "GAME");

        gamePanel.startGame();

        gamePanel.requestFocusInWindow();

    }
    
    private void startGame() {

    IntroTransition intro = new IntroTransition(
        this,
        this::startGameAfterTransition
    );

    intro.setVisible(true);
}
    
    // Menampilkan petunjuk
   private void showInstructions() {

    HowToPlayDialog dialog = new HowToPlayDialog(this);

    dialog.setVisible(true);
}

    // Keluar dari permainan
    private void exitGame() {

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin keluar?",
            "EXIT GAME",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {

            gamePanel.stopGame();

            System.exit(0);

        }

    }

}
