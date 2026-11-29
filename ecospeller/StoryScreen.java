package ecospeller;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.border.EmptyBorder;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class StoryScreen extends JPanel {

    private final String TITLE_FONT = "Oxanium";
    private final String UI_FONT = "Rajdhani";

    private BufferedImage background;

    private JButton continueButton;
    private JButton backButton;

    public StoryScreen() {

        setLayout(null);

        setPreferredSize(new Dimension(
                Main.SCREEN_WIDTH,
                Main.SCREEN_HEIGHT
        ));

        loadBackground();
         
        // =====================================
        // BACK BUTTON
        // =====================================

        backButton = createGameButton(
                "← BACK",
                new Color(40, 110, 55),
                new Font(UI_FONT, Font.BOLD, 17)
        );

        backButton.addActionListener(e -> {

            Main.showScreen("MENU");

        });

        add(backButton);

        // =====================================
        // CONTINUE BUTTON
        // =====================================

        continueButton = createGameButton(
                "CONTINUE →",
                new Color(40, 110, 55),
                new Font(UI_FONT, Font.BOLD, 20)
        );

        continueButton.addActionListener(e -> {

            CharacterSelection selection =
                    new CharacterSelection();

            Main.addScreen(
                    selection,
                    "CHARACTER_SELECTION"
            );

            Main.showScreen("CHARACTER_SELECTION");

        });

        add(continueButton);
    }

    // =========================================
    // GAME STYLE BUTTON
    // =========================================

    private JButton createGameButton(
            String text,
            Color baseColor,
            Font font
    ) {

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

                    g2.setColor(
                            new Color(0, 0, 0, 100)
                    );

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

                int offset = model.isPressed() ? 3 : 0;

                g2.setColor(buttonColor);

                g2.fillRoundRect(
                        2,
                        2 + offset,
                        width - 4,
                        height - 7,
                        16,
                        16
                );

                // BUTTON OUTLINE
                g2.setStroke(
                        new BasicStroke(2.5f)
                );

                g2.setColor(
                        new Color(220, 240, 190)
                );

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

        button.setFont(font);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setContentAreaFilled(false);

        button.setBorderPainted(false);

        button.setBorder(
                new EmptyBorder(5, 12, 8, 12)
        );

        button.setOpaque(false);

        button.setRolloverEnabled(true);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // =========================================
    // RESPONSIVE LAYOUT
    // =========================================

    @Override
    public void doLayout() {

        int screenWidth = getWidth();
        int screenHeight = getHeight();

        int backWidth = Math.min(
                150,
                Math.max(110, screenWidth / 9)
        );

        int buttonWidth = Math.min(
                280,
                screenWidth - 40
        );

        int buttonHeight = Math.max(
                45,
                Math.min(60, screenHeight / 10)
        );

        // BACK BUTTON - TOP LEFT

        backButton.setBounds(
                30,
                25,
                backWidth,
                45
        );

        // CONTINUE BUTTON - BOTTOM CENTER

        continueButton.setBounds(
                (screenWidth - buttonWidth) / 2,
                screenHeight - buttonHeight - 25,
                buttonWidth,
                buttonHeight
        );

        int fontSize = Math.max(
                16,
                Math.min(23, screenWidth / 45)
        );

        backButton.setFont(
                new Font(
                        UI_FONT,
                        Font.BOLD,
                        Math.max(14, fontSize - 3)
                )
        );

        continueButton.setFont(
                new Font(
                        UI_FONT,
                        Font.BOLD,
                        fontSize
                )
        );
    }

    // =========================================
    // LOAD BACKGROUND IMAGE
    // =========================================

    private void loadBackground() {

        try {

            URL imageURL = getClass().getResource(
                    "/images/story_background.png"
            );

            if (imageURL == null) {

                System.out.println(
                        "IMAGE NOT FOUND: /images/story_background.png"
                );

                background = null;

                return;
            }

            background = ImageIO.read(imageURL);

            System.out.println(
                    "IMAGE LOADED: story_background.png"
            );

        } catch (Exception e) {

            System.out.println(
                    "ERROR LOADING STORY BACKGROUND"
            );

            e.printStackTrace();

            background = null;
        }
    }

    // =========================================
    // DRAW BACKGROUND AND STORY
    // =========================================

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

        int screenWidth = getWidth();
        int screenHeight = getHeight();

        // =====================================
        // BACKGROUND IMAGE
        // =====================================

        if (background != null) {

            g2.drawImage(
                    background,
                    0,
                    0,
                    screenWidth,
                    screenHeight,
                    this
            );

        } else {

            g2.setColor(
                    new Color(25, 75, 45)
            );

            g2.fillRect(
                    0,
                    0,
                    screenWidth,
                    screenHeight
            );
        }

        // =====================================
        // RESPONSIVE STORY PANEL
        // =====================================

        int panelWidth = Math.min(
                1100,
                screenWidth - 60
        );

        int panelHeight = Math.min(
                520,
                screenHeight - 140
        );

        int panelX =
                (screenWidth - panelWidth) / 2;

        int panelY =
                Math.max(
                        10,
                        (screenHeight - panelHeight - 65) / 2
                );

        int panelBottom = panelY + panelHeight;

        // DARK TRANSPARENT PANEL

        g2.setColor(
                new Color(0, 0, 0, 190)
        );

        g2.fillRoundRect(
                panelX,
                panelY,
                panelWidth,
                panelHeight,
                30,
                30
        );

        // PANEL BORDER

        g2.setColor(
                new Color(190, 235, 145, 180)
        );

        g2.setStroke(
                new BasicStroke(2)
        );

        g2.drawRoundRect(
                panelX,
                panelY,
                panelWidth,
                panelHeight,
                30,
                30
        );

        // =====================================
        // GAME NAME 
        // =====================================

        int gameNameSize = Math.max(
                18,
                Math.min(26, screenWidth / 45)
        );

        g2.setFont(
                new Font(
                        TITLE_FONT,
                        Font.BOLD,
                        gameNameSize
                )
        );

        drawSpacedCentered(
                g2,
                "ECOSPELLER",
                panelY + 46,
                new Color(255, 215, 100),
                8
        );

        // =====================================
        // STORY TITLE
        // =====================================

        int titleFontSize = Math.max(
                28,
                Math.min(44, screenWidth / 30)
        );

        g2.setFont(
                new Font(
                        TITLE_FONT,
                        Font.BOLD,
                        titleFontSize
                )
        );

        int titleY = panelY + 102;

        drawCenteredText(
                g2,
                "THE STORY",
                titleY,
                new Color(190, 240, 140)
        );

        // =====================================
        // BOTTOM PART: SIZES 
        // =====================================

        int textWidth = panelWidth - 110;

        int bottomPadding = 30;

        // Environmental awareness
        int awarenessTitleSize = Math.max(
                21,
                Math.min(30, screenWidth / 38)
        );

        int messageFontSize = Math.max(
                14,
                Math.min(19, screenWidth / 62)
        );

        Font messageFont = new Font(
                UI_FONT,
                Font.PLAIN,
                messageFontSize
        );

        FontMetrics messageFM = g2.getFontMetrics(messageFont);

        String awarenessMessage =
                "Proper waste disposal helps prevent pollution, protects wildlife, "
                + "and keeps our surroundings clean.";

        List<String> awarenessLines = wrapText(
                awarenessMessage,
                messageFM,
                textWidth
        );

        int messageLineHeight = messageFM.getHeight() + 3;

        // Last line of the panel: "Remember to Reduce, Reuse, and Recycle!"
        int rememberFontSize = messageFontSize + 3;

        int rememberBaseline = panelBottom - bottomPadding;

        int lastMessageBaseline =
                rememberBaseline - (messageLineHeight + 6);

        int firstMessageBaseline =
                lastMessageBaseline
                - (awarenessLines.size() - 1) * messageLineHeight;

        int awarenessTitleY = firstMessageBaseline - 30;

        // =====================================
        // STORY CONTENT 
        // =====================================

        String[] paragraphs = {

            "Once upon a time, there was a beautiful forest filled with trees, plants, and animals.",

            "But because of improper waste disposal, the forest became polluted. Garbage was scattered everywhere, and a mysterious monster appeared, making the situation worse.",

            "Now, it is the Eco Rangers' mission to clean the forest, collect garbage, and learn the importance of proper waste disposal!"
        };

        int storyStartY = titleY + 55;

        int availableStoryHeight =
                awarenessTitleY - awarenessTitleSize - 20 - storyStartY;

        int storyFontSize = Math.max(
                15,
                Math.min(22, screenWidth / 58)
        );

        Font storyFont;

        List<List<String>> wrappedParagraphs;

        FontMetrics fm;

        int totalStoryHeight;

        // AUTO FONT ADJUSTMENT

        while (true) {

            storyFont = new Font(
                    UI_FONT,
                    Font.PLAIN,
                    storyFontSize
            );

            g2.setFont(storyFont);

            fm = g2.getFontMetrics();

            wrappedParagraphs = new ArrayList<>();

            totalStoryHeight = 0;

            for (String paragraph : paragraphs) {

                List<String> lines = wrapText(
                        paragraph,
                        fm,
                        textWidth
                );

                wrappedParagraphs.add(lines);

                totalStoryHeight +=
                        lines.size() * (fm.getHeight() + 4);

                totalStoryHeight += 10;
            }

            if (totalStoryHeight <= availableStoryHeight
                    || storyFontSize <= 14) {

                break;
            }

            storyFontSize--;
        }

        g2.setFont(storyFont);

        // Center the story in the free space between the title and
        // the awareness part.
        int extraSpace = Math.max(
                0,
                (availableStoryHeight - totalStoryHeight) / 2
        );

        int storyY = storyStartY + extraSpace;

        // DRAW PARAGRAPHS

        for (List<String> paragraph : wrappedParagraphs) {

            for (String line : paragraph) {

                drawCenteredText(
                        g2,
                        line,
                        storyY,
                        Color.WHITE
                );

                storyY += fm.getHeight() + 4;
            }

            storyY += 10;
        }

        // =====================================
        // ENVIRONMENTAL AWARENESS TITLE
        // =====================================

        g2.setFont(
                new Font(
                        TITLE_FONT,
                        Font.BOLD,
                        awarenessTitleSize
                )
        );

        drawCenteredText(
                g2,
                "ENVIRONMENTAL AWARENESS",
                awarenessTitleY,
                new Color(255, 215, 100)
        );

        // =====================================
        // ENVIRONMENTAL MESSAGE
        // =====================================

        g2.setFont(messageFont);

        int messageY = firstMessageBaseline;

        for (String line : awarenessLines) {

            drawCenteredText(
                    g2,
                    line,
                    messageY,
                    Color.WHITE
            );

            messageY += messageLineHeight;
        }

        // =====================================
        // REMEMBER TO: REDUCE, REUSE, RECYCLE
        // =====================================

        g2.setFont(
                new Font(
                        UI_FONT,
                        Font.BOLD,
                        rememberFontSize
                )
        );

        drawColoredLine(
                g2,
                new String[] {
                    "Remember to ",
                    "Reduce",
                    ", ",
                    "Reuse",
                    ", and ",
                    "Recycle",
                    "!"
                },
                new Color[] {
                    Color.WHITE,
                    new Color(110, 225, 110),
                    Color.WHITE,
                    new Color(255, 165, 60),
                    Color.WHITE,
                    new Color(105, 175, 255),
                    Color.WHITE
                },
                rememberBaseline
        );

        g2.dispose();
    }

    // =========================================
    // ONE LINE MADE OF DIFFERENT COLORED PARTS, CENTERED
    // =========================================

    private void drawColoredLine(
            Graphics2D g2,
            String[] parts,
            Color[] colors,
            int y
    ) {

        FontMetrics fm = g2.getFontMetrics();

        int total = 0;

        for (String part : parts) {
            total += fm.stringWidth(part);
        }

        int x = (getWidth() - total) / 2;

        for (int i = 0; i < parts.length; i++) {

            // shadow
            g2.setColor(new Color(0, 0, 0, 190));

            g2.drawString(parts[i], x + 2, y + 2);

            // colored text
            g2.setColor(colors[i]);

            g2.drawString(parts[i], x, y);

            x += fm.stringWidth(parts[i]);
        }
    }

    // =========================================
    // AUTOMATIC TEXT WRAPPING
    // =========================================

    private List<String> wrapText(
            String text,
            FontMetrics fm,
            int maxWidth
    ) {

        List<String> lines = new ArrayList<>();

        String[] words = text.split(" ");

        StringBuilder currentLine =
                new StringBuilder();

        for (String word : words) {

            String testLine = currentLine.length() == 0
                    ? word
                    : currentLine + " " + word;

            if (fm.stringWidth(testLine) > maxWidth
                    && currentLine.length() > 0) {

                lines.add(currentLine.toString());

                currentLine = new StringBuilder(word);

            } else {

                if (currentLine.length() > 0) {
                    currentLine.append(" ");
                }

                currentLine.append(word);
            }
        }

        if (currentLine.length() > 0) {

            lines.add(currentLine.toString());
        }

        return lines;
    }

    // =========================================
    // CENTERED TEXT WITH SHADOW
    // =========================================

    private void drawCenteredText(
            Graphics2D g2,
            String text,
            int y,
            Color color
    ) {

        FontMetrics fm = g2.getFontMetrics();

        int x = (
                getWidth() - fm.stringWidth(text)
        ) / 2;

        // TEXT SHADOW

        g2.setColor(
                new Color(0, 0, 0, 190)
        );

        g2.drawString(
                text,
                x + 2,
                y + 2
        );

        // MAIN TEXT

        g2.setColor(color);

        g2.drawString(
                text,
                x,
                y
        );
    }

    // =========================================
    // CENTERED TEXT 
    // (used for the small "ECOSPELLER" name)
    // =========================================

    private void drawSpacedCentered(
            Graphics2D g2,
            String text,
            int y,
            Color color,
            int spacing
    ) {

        FontMetrics fm = g2.getFontMetrics();

        int total = spacing * (text.length() - 1);

        for (int i = 0; i < text.length(); i++) {

            total += fm.charWidth(text.charAt(i));
        }

        int x = (getWidth() - total) / 2;

        for (int i = 0; i < text.length(); i++) {

            String letter = String.valueOf(text.charAt(i));

            // shadow
            g2.setColor(new Color(0, 0, 0, 190));

            g2.drawString(letter, x + 2, y + 2);

            // letter
            g2.setColor(color);

            g2.drawString(letter, x, y);

            x += fm.charWidth(text.charAt(i)) + spacing;
        }
    }
}