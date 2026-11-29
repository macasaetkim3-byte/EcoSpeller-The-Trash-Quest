
package ecospeller;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Dimension;

    // ==========================================
    // MAIN WINDOW COMPONENTS
    // ==========================================
public class Main {

        // Stores the main application window.
        // This is where all screens of the game will be displayed.
        public static JFrame frame;

        // Manages the switching between different screens
        // without opening a separate window for each screen.
        public static CardLayout cardLayout;

        // Holds all game screens, such as Main Menu, Level 1, and Level 2 etc.
        public static JPanel mainPanel;

        // ==========================================
        // SCREEN DIMENSIONS
        // ==========================================

        // Defines the fixed width of the game window in pixels.
        public static final int SCREEN_WIDTH = 1000;

        // Defines the fixed height of the game window in pixels.
        public static final int SCREEN_HEIGHT = 600;

        // ==========================================
        // MAIN METHOD
        // ==========================================

        public static void main(String[] args) {

            // Ensures that the GUI is created and executed
            // on the Event Dispatch Thread (EDT) for proper Swing operation.
            SwingUtilities.invokeLater(() -> {
                createWindow();
            });
        }

        // ==========================================
        // CREATE GAME WINDOW
        // ==========================================

        private static void createWindow() {

            // Creates the main JFrame and sets the title of the game.
            frame = new JFrame("EcoSpeller - The Trash Quest");

            // Creates a CardLayout to manage and switch between game screens.
            cardLayout = new CardLayout();

            // Creates the main panel that will contain all the game screens.
            // The CardLayout allows only one screen to be displayed at a time.
            mainPanel = new JPanel(cardLayout);

        // =====================================
        // ADD MAIN MENU
        // =====================================

        GameMenu gameMenu = new GameMenu();
        mainPanel.add(gameMenu, "MENU");

        // =====================================
        // CONFIGURE WINDOW
        // =====================================

        frame.setContentPane(mainPanel);

        // Initial window size
        frame.setSize(SCREEN_WIDTH, SCREEN_HEIGHT);

        // Minimum window size
        frame.setMinimumSize(
                new Dimension(800, 500)
        );

        // Allow window resizing
        frame.setResizable(true);

        // Close application
        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        // Center window
        frame.setLocationRelativeTo(null);

        // =====================================
        // SHOW MAIN MENU
        // =====================================

        showScreen("MENU");

        frame.setVisible(true);
    }

    // =========================================
    // DISPLAY SCREEN
    // =========================================

    public static void showScreen(String screenName) {

        if (cardLayout != null && mainPanel != null) {

            cardLayout.show(mainPanel, screenName);

            mainPanel.revalidate();
            mainPanel.repaint();
        }
    }

    // =========================================
    // ADD OR REPLACE SCREEN
    // =========================================

    public static void addScreen(
            JPanel panel,
            String screenName
    ) {

        if (mainPanel == null || cardLayout == null) {
            return;
        }

        java.awt.Component[] components =
                mainPanel.getComponents();

        for (java.awt.Component component : components) {

            if (screenName.equals(component.getName())) {

                mainPanel.remove(component);
                break;
            }
        }

        panel.setName(screenName);

        mainPanel.add(panel, screenName);

        mainPanel.revalidate();
        mainPanel.repaint();

        showScreen(screenName);
    }
}
