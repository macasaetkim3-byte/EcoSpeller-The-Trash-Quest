package ecospeller;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class FinalResults extends JPanel {

    // =========================================
    // FONTS 
    // =========================================

    private static final String TITLE_FONT = "Oxanium";
    private static final String UI_FONT = "Rajdhani";

    // =========================================
    // POINTS 
    // =========================================

    private static final int POINTS_PER_GARBAGE = 5;     // Level 1
    private static final int POINTS_PER_SPELLING = 5;    // Level 1
    private static final int POINTS_PER_SORTED = 5;      // Level 2

    // =========================================
    // The results card is designed in a fixed 1000 x 600 area,
    // then scaled and centered to fit the window.
    // =========================================

    private static final int DESIGN_WIDTH = 1000;
    private static final int DESIGN_HEIGHT = 600;

    private BufferedImage background;

    private int previousHighScore;
    private boolean newHighScore;

    // The results are copied when this screen is created, so they
    // stay the same even after GameData.resetGame() is called
    // by the PLAY AGAIN / MAIN MENU buttons.
    private final int garbageCollected;
    private final int spellingCorrect;
    private final int sortedCorrect;
    private final int finalScore;

    // true  = the player still had hearts left (sorted everything)
    // false = all 3 hearts are gone (GAME OVER)
    private final boolean win;

    private JButton playAgainButton;
    private JButton mainMenuButton;

    public FinalResults() {

        setLayout(null);

        setPreferredSize(new Dimension(
                Main.SCREEN_WIDTH,
                Main.SCREEN_HEIGHT
        ));

        loadBackground();

        // Copy the results of this game
        garbageCollected = GameData.totalGarbageCollected;
        spellingCorrect = GameData.correctSpellingAnswers;
        sortedCorrect = GameData.correctlySortedGarbage;
        finalScore = GameData.score;

        // Hearts left > 0  ->  WIN.   Hearts = 0  ->  GAME OVER.
        win = GameData.lives > 0;

        // Get previous high score before updating it
        previousHighScore = HighScore.getHighScore();

        newHighScore = finalScore > previousHighScore;

        if (newHighScore) {
            HighScore.saveHighScore(finalScore);
        }

        createButtons();

        // Keep the card and buttons centered when the window is resized
        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {
                updateLayout();
            }
        });
    }

    // =========================================
    // FONT HELPERS
    // =========================================

    private Font titleFont(int style, float size) {
        return new Font(TITLE_FONT, style, Math.round(size));
    }

    private Font uiFont(int style, float size) {
        return new Font(UI_FONT, style, Math.round(size));
    }

    // ==========================================
    // LOAD BACKGROUND
    // ==========================================

    private void loadBackground() {

       
        String[] paths = {
            "/images/game_over.png",
            "/ecospeller/images/game_over.png"
        };

        for (String path : paths) {

            try {

                java.net.URL url = getClass().getResource(path);

                if (url != null) {

                    background = ImageIO.read(url);

                    if (background != null) {
                        return;
                    }
                }

            } catch (Exception e) {

                e.printStackTrace();
            }
        }

        System.out.println("Results background not found.");

        background = null;
    }

    // ==========================================
    // CREATE BUTTONS
    // ==========================================

    private void createButtons() {

        Color green = new Color(40, 110, 55);

        // PLAY AGAIN
        playAgainButton = createGameButton("PLAY AGAIN", green);

        playAgainButton.addActionListener(e -> {

            GameData.resetGame();

            CharacterSelection selection = new CharacterSelection();

            Main.addScreen(selection, "CHARACTER_SELECTION");
            Main.showScreen("CHARACTER_SELECTION");

        });

        add(playAgainButton);

        // MAIN MENU
        mainMenuButton = createGameButton("MAIN MENU", green);

        mainMenuButton.addActionListener(e -> {

            GameData.resetGame();

            Main.showScreen("MENU");

        });

        add(mainMenuButton);
    }

    // =========================================
    // GAME STYLE BUTTON
    // =========================================

    private JButton createGameButton(String text, Color baseColor) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                ButtonModel model = getModel();

                int width = getWidth();
                int height = getHeight();

                // SHADOW
                if (!model.isPressed()) {

                    g2.setColor(new Color(0, 0, 0, 100));

                    g2.fillRoundRect(
                            2, 4,
                            width - 4,
                            height - 6,
                            16, 16
                    );
                }

                // BUTTON COLOR
                Color buttonColor = baseColor;

                if (model.isPressed()) {

                    buttonColor = baseColor.darker().darker();

                } else if (model.isRollover()) {

                    buttonColor = baseColor.brighter();
                }

                g2.setColor(buttonColor);

                int offset = model.isPressed() ? 3 : 0;

                g2.fillRoundRect(
                        2,
                        2 + offset,
                        width - 4,
                        height - 7,
                        16,
                        16
                );

                // BUTTON OUTLINE
                g2.setStroke(new BasicStroke(2.5f));

                g2.setColor(new Color(190, 230, 175));

                g2.drawRoundRect(
                        2,
                        2 + offset,
                        width - 4,
                        height - 7,
                        16,
                        16
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(titleFont(Font.BOLD, 20f));

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setContentAreaFilled(false);

        button.setBorderPainted(false);

        button.setBorder(new EmptyBorder(5, 12, 8, 12));

        button.setOpaque(false);

        button.setRolloverEnabled(true);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // ==========================================
    // SCALE + LAYOUT
    // ==========================================

    private double getScale() {

        return Math.min(
                (double) getWidth() / DESIGN_WIDTH,
                (double) getHeight() / DESIGN_HEIGHT
        );
    }

    private void updateLayout() {

        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        double scale = getScale();

        int offsetX = (int) ((getWidth() - DESIGN_WIDTH * scale) / 2);
        int offsetY = (int) ((getHeight() - DESIGN_HEIGHT * scale) / 2);

        playAgainButton.setBounds(
                offsetX + (int) (245 * scale),
                offsetY + (int) (510 * scale),
                (int) (220 * scale),
                (int) (52 * scale)
        );

        mainMenuButton.setBounds(
                offsetX + (int) (535 * scale),
                offsetY + (int) (510 * scale),
                (int) (220 * scale),
                (int) (52 * scale)
        );

        Font buttonFont = titleFont(Font.BOLD, (float) (20 * scale));

        playAgainButton.setFont(buttonFont);
        mainMenuButton.setFont(buttonFont);

        repaint();
    }

    @Override
    public void addNotify() {

        super.addNotify();

        SwingUtilities.invokeLater(this::updateLayout);
    }

    // ==========================================
    // DRAW RESULTS SCREEN
    // ==========================================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        // Background (fills the whole window)
        if (background != null) {

            g2.drawImage(
                    background,
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    this
            );

        } else {

            g2.setColor(new Color(25, 75, 45));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        // Everything below is drawn in the 1000 x 600 design area,
        // scaled and centered.
        double scale = getScale();

        int offsetX = (int) ((getWidth() - DESIGN_WIDTH * scale) / 2);
        int offsetY = (int) ((getHeight() - DESIGN_HEIGHT * scale) / 2);

        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        // Black card with a white outline 
        g2.setColor(new Color(0, 0, 0, 235));
        g2.fillRoundRect(150, 35, 700, 440, 30, 30);

        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(151, 36, 698, 438, 30, 30);
        g2.setStroke(new BasicStroke(1f));

        // =====================================
        // TITLE: GAME OVER (red) or YOU WIN! (green)
        // =====================================

        Color titleColor = win
                ? new Color(90, 230, 100)
                : new Color(255, 90, 90);

        g2.setFont(titleFont(Font.BOLD, 42f));
        g2.setColor(titleColor);

        drawCenteredText(g2, win ? "YOU WIN!" : "GAME OVER", 88);

        // Line under the title 
        g2.setColor(titleColor);
        g2.fillRoundRect(DESIGN_WIDTH / 2 - 120, 102, 240, 5, 5, 5);

        // =====================================
        // SUBTITLE
        // =====================================

        if (win) {

            g2.setFont(titleFont(Font.BOLD, 20f));
            g2.setColor(new Color(190, 235, 145));

            drawCenteredText(g2, "GREAT JOB, ECO RANGER!", 138);

        } else {

            g2.setFont(titleFont(Font.BOLD, 18f));
            g2.setColor(new Color(235, 200, 200));

            drawCenteredText(
                    g2,
                    "You ran out of hearts. Try again, Eco Ranger!",
                    138
            );
        }

        // =====================================
        // NEW HIGH SCORE (shown on a win or a game over)
        // =====================================

        if (newHighScore) {

            g2.setFont(titleFont(Font.BOLD, 26f));
            g2.setColor(new Color(255, 215, 60));

            drawCenteredText(g2, "NEW HIGH SCORE!", 175);
        }

        // =====================================
        // RESULTS (count + points beside each)
        // =====================================

        int startY = 218;
        int spacing = 44;

        drawResultRow(
                g2,
                "Total Garbage Collected:",
                garbageCollected,
                garbageCollected * POINTS_PER_GARBAGE,
                startY
        );

        drawResultRow(
                g2,
                "Correct Spelling Answers:",
                spellingCorrect,
                spellingCorrect * POINTS_PER_SPELLING,
                startY + spacing
        );

        drawResultRow(
                g2,
                "Correctly Sorted Garbage:",
                sortedCorrect,
                sortedCorrect * POINTS_PER_SORTED,
                startY + spacing * 2
        );

        drawResult(
                g2,
                "Total Score:",
                String.valueOf(finalScore),
                startY + spacing * 3,
                true
        );

        drawResult(
                g2,
                "Previous High Score:",
                String.valueOf(previousHighScore),
                startY + spacing * 4,
                false
        );

        g2.dispose();
    }

    // ==========================================
    // DRAW RESULT ROW WITH COUNT + POINTS
    // Example:  Total Garbage Collected:      12      +60 pts
    // ==========================================

    private void drawResultRow(
            Graphics2D g2,
            String label,
            int count,
            int points,
            int y
    ) {

        // Label (Rajdhani)
        g2.setFont(uiFont(Font.BOLD, 23f));

        g2.setColor(Color.WHITE);

        g2.drawString(label, 230, y);

        // Count (Oxanium), right aligned at x = 600
        g2.setFont(titleFont(Font.BOLD, 24f));

        g2.setColor(new Color(190, 235, 145));

        FontMetrics countMetrics = g2.getFontMetrics();

        String countText = String.valueOf(count);

        g2.drawString(
                countText,
                600 - countMetrics.stringWidth(countText),
                y
        );

        // Points (Rajdhani), right aligned at x = 770
        g2.setFont(uiFont(Font.BOLD, 22f));

        g2.setColor(new Color(255, 215, 60));

        FontMetrics pointsMetrics = g2.getFontMetrics();

        String pointsText = "+" + points + " pts";

        g2.drawString(
                pointsText,
                770 - pointsMetrics.stringWidth(pointsText),
                y
        );

        // Thin line under the row
        g2.setColor(new Color(255, 255, 255, 40));

        g2.drawLine(225, y + 14, 775, y + 14);
    }

    // ==========================================
    // DRAW RESULT ROW 
    // ==========================================

    private void drawResult(
            Graphics2D g2,
            String label,
            String value,
            int y,
            boolean highlight
    ) {

        // Label (Rajdhani)
        g2.setFont(uiFont(Font.BOLD, highlight ? 26f : 23f));

        g2.setColor(highlight ? new Color(255, 215, 60) : Color.WHITE);

        g2.drawString(label, 230, y);

        // Value (Oxanium), aligned to the right
        g2.setFont(titleFont(Font.BOLD, highlight ? 28f : 24f));

        g2.setColor(highlight
                ? new Color(255, 215, 60)
                : new Color(190, 235, 145));

        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(value, 770 - fm.stringWidth(value), y);

        // Thin line under the row
        g2.setColor(new Color(255, 255, 255, 40));

        g2.drawLine(225, y + 14, 775, y + 14);
    }

    private void drawCenteredText(
            Graphics2D g2,
            String text,
            int y
    ) {

        FontMetrics fm = g2.getFontMetrics();

        int x = (DESIGN_WIDTH - fm.stringWidth(text)) / 2;

        g2.drawString(text, x, y);
    }
}