package ecospeller;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import javax.swing.border.EmptyBorder;
import java.net.URL;

public class CharacterSelection extends JPanel {

    // =========================================
    // VARIABLES
    // =========================================

    private final String TITLE_FONT = "Oxanium";
    private final String UI_FONT = "Rajdhani";

    private BufferedImage background;

    private BufferedImage[] characters = new BufferedImage[3];

    private String[] characterNames = {
        "Seraphine",
        "Jayce",
        "Aurelia"
    };

    private String[] imageFiles = {
        "character1.png",
        "character2.png",
        "character3.png"
    };

    private int selectedCharacter = -1;

    private JPanel[] characterCards = new JPanel[3];

    private JLabel[] characterLabels = new JLabel[3];

    private JButton[] selectButtons = new JButton[3];

    private JLabel title;

    private JButton playButton;

    private JButton backButton;

    // =========================================
    // CHARACTER POWERS 
    // =========================================

    private String[] powerNames = {
        "GREEN CYCLONE",
        "ECO MAGNET",
        "WORD WISDOM"
    };

    // \u00A0 is a space that never breaks
    private String[] powerDescriptions = {
        "Run faster for 5\u00A0seconds. 3\u00A0uses.",
        "Pulls nearby garbage to you for 5\u00A0seconds. 3\u00A0uses.",
        "Picks the right letter in a spelling question. 3\u00A0uses."
    };

    // cyan, red, gold
    private Color[] powerColors = {
        new Color(90, 210, 255),
        new Color(255, 105, 90),
        new Color(255, 215, 60)
    };

    private String[] powerImageFiles = {
        "green_cyclone.png",
        "eco_magnet.png",
        "word_wisdom.png"
    };

    private BufferedImage[] powerImages = new BufferedImage[3];

    // space at the bottom of each card for the power name and definition
    private static final int POWER_BLOCK_HEIGHT = 70;

    // =========================================
    // BLACK WARNING POPUP
    // (shown when PLAY is pressed with no character selected)
    // =========================================

    private JPanel warningOverlay;

    private JButton warningOkButton;

    private static final int WARNING_WIDTH = 500;
    private static final int WARNING_HEIGHT = 260;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public CharacterSelection() {

        setLayout(null);

        setPreferredSize(new Dimension(
                Main.SCREEN_WIDTH,
                Main.SCREEN_HEIGHT
        ));

        loadImages();

        // =====================================
        // TITLE
        // =====================================

        title = new JLabel("CHOOSE YOUR ECO RANGER");

        title.setFont(
                new Font(TITLE_FONT, Font.BOLD, 32)
        );

        title.setForeground(Color.WHITE);

        title.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        add(title);

        // =====================================
        // BACK BUTTON
        // =====================================

        backButton = createGameButton(
                "← BACK",
                new Color(30, 90, 50),
                new Font(UI_FONT, Font.BOLD, 16)
        );

        backButton.addActionListener(e -> {

            Main.showScreen("STORY");

        });

        add(backButton);

        // =====================================
        // CHARACTER CARDS
        // =====================================

        for (int i = 0; i < 3; i++) {

            final int index = i;

            JPanel card = new JPanel() {

                @Override
                protected void paintComponent(Graphics g) {

                    super.paintComponent(g);

                    Graphics2D g2 =
                            (Graphics2D) g.create();

                    g2.setRenderingHint(
                            RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC
                    );

                    g2.setRenderingHint(
                            RenderingHints.KEY_RENDERING,
                            RenderingHints.VALUE_RENDER_QUALITY
                    );

                    g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    g2.setRenderingHint(
                            RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                    );

                    // =================================
                    // DRAW LARGE CHARACTER IMAGE
                    // =================================

                    if (characters[index] != null) {

                        BufferedImage character =
                                characters[index];

                        // IMAGE AREA (the bottom has the power info,
                        // the name and the SELECT button)
                        int imageAreaWidth = getWidth() - 10;

                        int imageAreaHeight =
                                getHeight() - 85 - POWER_BLOCK_HEIGHT - 6;

                        // MAXIMUM IMAGE SIZE
                        int maxWidth = imageAreaWidth;

                        int maxHeight = imageAreaHeight;

                        // MAINTAIN IMAGE PROPORTION
                        double scale = Math.min(
                                (double) maxWidth /
                                        character.getWidth(),

                                (double) maxHeight /
                                        character.getHeight()
                        );

                        int imageWidth = (int) (
                                character.getWidth() * scale
                        );

                        int imageHeight = (int) (
                                character.getHeight() * scale
                        );

                        // CENTER IMAGE
                        int imageX =
                                (getWidth() - imageWidth) / 2;

                        int imageY =
                                5 + (imageAreaHeight - imageHeight) / 2;

                        g2.drawImage(
                                character,
                                imageX,
                                imageY,
                                imageWidth,
                                imageHeight,
                                this
                        );

                    } else {

                        // IMAGE NOT FOUND

                        g2.setColor(Color.LIGHT_GRAY);

                        g2.fillRoundRect(
                                20, 20,
                                getWidth() - 40,
                                getHeight() - 110 - POWER_BLOCK_HEIGHT - 6,
                                15, 15
                        );

                        g2.setColor(Color.BLACK);

                        g2.setFont(
                                new Font(UI_FONT, Font.BOLD, 15)
                        );

                        g2.drawString(
                                "Image not found",
                                50,
                                getHeight() / 2
                        );
                    }

                    // =================================
                    // POWER NAME + DEFINITION
                    // =================================

                    drawPowerInfo(
                            g2,
                            index,
                            getWidth(),
                            getHeight()
                    );

                    g2.dispose();
                }
            };

            card.setLayout(null);

            card.setBackground(
                    new Color(30, 75, 45)
            );

            card.setOpaque(true);

            card.setBorder(
                    BorderFactory.createLineBorder(
                            Color.WHITE, 3
                    )
            );

            // =================================
            // CHARACTER NAME
            // =================================

            JLabel name = new JLabel(
                    characterNames[i]
            );

            name.setFont(
                    new Font(TITLE_FONT, Font.BOLD, 20)
            );

            name.setForeground(Color.WHITE);

            name.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            card.add(name);

            characterLabels[i] = name;

            // =================================
            // SELECT BUTTON
            // =================================

            JButton selectButton = createGameButton(
                    "SELECT",
                    new Color(75, 145, 75),
                    new Font(UI_FONT, Font.BOLD, 16)
            );

            selectButton.addActionListener(e -> {

                //  USE 1, 2, 3 index
                selectedCharacter = index + 1;

                updateSelection();

            });

            card.add(selectButton);

            selectButtons[i] = selectButton;

            characterCards[i] = card;

            add(card);
        }

        // =====================================
        // PLAY BUTTON
        // =====================================

        playButton = createGameButton(
                "PLAY",
                new Color(40, 110, 55),
                new Font(TITLE_FONT, Font.BOLD, 23)
        );

        playButton.addActionListener(e -> {

            if (selectedCharacter == -1) {

                // BLACK POPUP 
                showWarning();

                return;
            }

            // SAVE SELECTED CHARACTER
            GameData.selectedCharacter =
                    selectedCharacter;

            // START LEVEL 1
            Level1 level1 = new Level1();

            Main.addScreen(level1, "LEVEL1");

            Main.showScreen("LEVEL1");

        });

        add(playButton);

        // =====================================
        // BLACK WARNING POPUP 
        // =====================================

        createWarningOverlay();

        add(warningOverlay);

        setComponentZOrder(warningOverlay, 0);

        updateSelection();
    }

    // =========================================
    // POWER NAME + DEFINITION (BOTTOM OF EACH CARD)
    // Small icon + power name on top, short definition under it.
    // Sits above the character name and the SELECT button.
    // =========================================

    private void drawPowerInfo(
            Graphics2D g2,
            int index,
            int cardWidth,
            int cardHeight
    ) {

        int top = cardHeight - 85 - POWER_BLOCK_HEIGHT;

        // THIN LINE ABOVE THE POWER INFO
        g2.setColor(new Color(255, 255, 255, 70));

        g2.drawLine(20, top, cardWidth - 20, top);

        // POWER NAME (icon in front, centered together)
        int nameSize = Math.max(13, cardWidth / 19);

        g2.setFont(new Font(TITLE_FONT, Font.BOLD, nameSize));

        FontMetrics nameMetrics = g2.getFontMetrics();

        String powerName = powerNames[index];

        int iconSize = 26;

        int gap = 8;

        int totalWidth =
                iconSize + gap + nameMetrics.stringWidth(powerName);

        int startX = (cardWidth - totalWidth) / 2;

        int iconY = top + 8;

        BufferedImage icon = powerImages[index];

        if (icon != null) {

            // KEEP THE ICON PROPORTION INSIDE THE 26 x 26 BOX
            double scale = Math.min(
                    (double) iconSize / icon.getWidth(),
                    (double) iconSize / icon.getHeight()
            );

            int drawWidth = (int) (icon.getWidth() * scale);

            int drawHeight = (int) (icon.getHeight() * scale);

            g2.drawImage(
                    icon,
                    startX + (iconSize - drawWidth) / 2,
                    iconY + (iconSize - drawHeight) / 2,
                    drawWidth,
                    drawHeight,
                    this
            );

        } else {

            // COLORED DOT IF THE ICON FILE IS MISSING
            g2.setColor(powerColors[index]);

            g2.fillOval(startX + 3, iconY + 3, iconSize - 6, iconSize - 6);
        }

        int nameBaseline = iconY
                + (iconSize + nameMetrics.getAscent()
                        - nameMetrics.getDescent()) / 2;

        g2.setColor(powerColors[index]);

        g2.drawString(
                powerName,
                startX + iconSize + gap,
                nameBaseline
        );

        // DEFINITION
        int descriptionSize = Math.max(12, cardWidth / 22);

        g2.setFont(new Font(UI_FONT, Font.PLAIN, descriptionSize));

        g2.setColor(new Color(225, 225, 225));

        drawWrappedCentered(
                g2,
                powerDescriptions[index],
                cardWidth / 2,
                iconY + iconSize + 16,
                cardWidth - 30,
                g2.getFontMetrics().getHeight() - 2
        );
    }

    // Draws text that wraps inside maxWidth, centered on centerX.
    private void drawWrappedCentered(
            Graphics2D g2,
            String text,
            int centerX,
            int y,
            int maxWidth,
            int lineHeight
    ) {

        FontMetrics fm = g2.getFontMetrics();

        String[] words = text.split(" ");

        String line = "";

        for (String word : words) {

            String test = line.isEmpty() ? word : line + " " + word;

            if (fm.stringWidth(test) > maxWidth && !line.isEmpty()) {

                g2.drawString(
                        line,
                        centerX - fm.stringWidth(line) / 2,
                        y
                );

                y += lineHeight;

                line = word;

            } else {

                line = test;
            }
        }

        if (!line.isEmpty()) {

            g2.drawString(
                    line,
                    centerX - fm.stringWidth(line) / 2,
                    y
            );
        }
    }

    // =========================================
    // BLACK WARNING POPUP
    // =========================================

    private void createWarningOverlay() {

        warningOverlay = new JPanel(null) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                );

                // Dim the whole screen
                g2.setColor(new Color(0, 0, 0, 150));

                g2.fillRect(0, 0, getWidth(), getHeight());

                // Black popup
                Rectangle box = getWarningBounds(
                        getWidth(),
                        getHeight()
                );

                g2.setColor(new Color(0, 0, 0, 240));

                g2.fillRoundRect(
                        box.x, box.y, box.width, box.height, 30, 30
                );

                g2.setColor(new Color(255, 255, 255, 200));

                g2.setStroke(new BasicStroke(3f));

                g2.drawRoundRect(
                        box.x, box.y, box.width, box.height, 30, 30
                );

                g2.setStroke(new BasicStroke(1f));

                int centerX = box.x + box.width / 2;

                // Title
                g2.setFont(new Font(TITLE_FONT, Font.BOLD, 30));

                g2.setColor(Color.RED);

                drawCenteredString(
                        g2, "SELECT A CHARACTER!",
                        centerX, box.y + 55
                );

                // Message
                g2.setFont(new Font(UI_FONT, Font.BOLD, 22));

                g2.setColor(Color.WHITE);

                drawCenteredString(
                        g2, "Please select an Eco Ranger first!",
                        centerX, box.y + 105
                );

                // Small note
                g2.setFont(new Font(UI_FONT, Font.PLAIN, 17));

                g2.setColor(new Color(210, 210, 210));

                drawCenteredString(
                        g2, "Choose one of the three, then press PLAY.",
                        centerX, box.y + 138
                );

                g2.dispose();
            }
        };

        // Transparent layer
        warningOverlay.setOpaque(false);

        warningOverlay.setVisible(false);

        // Swallow mouse clicks so the buttons below cannot be pressed
        // while the popup is open.
        warningOverlay.addMouseListener(new MouseAdapter() { });

        warningOverlay.addMouseMotionListener(new MouseMotionAdapter() { });

        // OK button 
        warningOkButton = createGameButton(
                "OK",
                new Color(40, 110, 55),
                new Font(TITLE_FONT, Font.BOLD, 23)
        );

        warningOkButton.addActionListener(e -> hideWarning());

        warningOverlay.add(warningOkButton);

        // ENTER or ESC also close the popup.
        InputMap inputMap = warningOverlay.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actionMap = warningOverlay.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke("ENTER"), "closeWarning");

        inputMap.put(KeyStroke.getKeyStroke("ESCAPE"), "closeWarning");

        actionMap.put("closeWarning", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                hideWarning();
            }
        });
    }

    // Size and position of the black popup (centered).
    private Rectangle getWarningBounds(int screenWidth, int screenHeight) {

        int width = Math.min(WARNING_WIDTH, screenWidth - 60);

        int height = WARNING_HEIGHT;

        return new Rectangle(
                (screenWidth - width) / 2,
                (screenHeight - height) / 2,
                width,
                height
        );
    }

    private void drawCenteredString(Graphics2D g2, String text,
                                    int centerX, int baselineY) {

        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(
                text,
                centerX - fm.stringWidth(text) / 2,
                baselineY
        );
    }

    private void showWarning() {

        warningOverlay.setVisible(true);

        warningOkButton.requestFocusInWindow();

        revalidate();

        repaint();
    }

    private void hideWarning() {

        warningOverlay.setVisible(false);

        repaint();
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
                g2.setStroke(
                        new BasicStroke(2.5f)
                );

                g2.setColor(
                        new Color(190, 230, 175)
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
    // RESPONSIVE SCREEN LAYOUT
    // =========================================

    @Override
    public void doLayout() {

        int screenWidth = getWidth();

        int screenHeight = getHeight();

        // =====================================
        // BACK BUTTON
        // =====================================

        backButton.setBounds(
                25,
                20,
                120,
                45
        );

        // =====================================
        // TITLE
        // =====================================

        int titleY = Math.max(
                15,
                (int) (screenHeight * 0.035)
        );

        int titleFontSize = Math.max(
                26,
                Math.min(42, screenWidth / 30)
        );

        title.setBounds(
                0,
                titleY,
                screenWidth,
                60
        );

        title.setFont(
                new Font(
                        TITLE_FONT,
                        Font.BOLD,
                        titleFontSize
                )
        );

        // =====================================
        // CHARACTER CARDS
        // =====================================

        int margin = Math.max(
                20,
                screenWidth / 25
        );

        int gap = Math.max(
                15,
                Math.min(45, screenWidth / 30)
        );

        int availableWidth =
                screenWidth - (margin * 2) - (gap * 2);

        int cardWidth = Math.min(
                420,
                availableWidth / 3
        );

        int totalWidth =
                (cardWidth * 3) + (gap * 2);

        int startX =
                (screenWidth - totalWidth) / 2;

        // =====================================
        // CARD HEIGHT
        // =====================================

        int cardY = titleY + 80;

        int bottomSpace = 95;

        int cardHeight = Math.max(
                250,
                screenHeight - cardY - bottomSpace
        );

        // =====================================
        // POSITION CARDS
        // =====================================

        for (int i = 0; i < 3; i++) {

            int cardX =
                    startX + (i * (cardWidth + gap));

            characterCards[i].setBounds(
                    cardX,
                    cardY,
                    cardWidth,
                    cardHeight
            );

            // CHARACTER NAME
            characterLabels[i].setBounds(
                    5,
                    cardHeight - 85,
                    cardWidth - 10,
                    35
            );

            // SELECT BUTTON
            int buttonWidth = Math.min(
                    190,
                    cardWidth - 40
            );

            selectButtons[i].setBounds(
                    (cardWidth - buttonWidth) / 2,
                    cardHeight - 48,
                    buttonWidth,
                    38
            );

            characterLabels[i].setFont(
                    new Font(
                            TITLE_FONT,
                            Font.BOLD,
                            Math.max(17, cardWidth / 14)
                    )
            );
        }

        // =====================================
        // PLAY BUTTON
        // =====================================

        int playWidth = Math.min(
                280,
                screenWidth - 60
        );

        playButton.setBounds(
                (screenWidth - playWidth) / 2,
                screenHeight - 75,
                playWidth,
                55
        );

        // =====================================
        // BLACK WARNING POPUP 
        // =====================================

        warningOverlay.setBounds(
                0,
                0,
                screenWidth,
                screenHeight
        );

        Rectangle box = getWarningBounds(screenWidth, screenHeight);

        int okWidth = 190;

        warningOkButton.setBounds(
                box.x + (box.width - okWidth) / 2,
                box.y + 175,
                okWidth,
                50
        );
    }

    // =========================================
    // LOAD IMAGES
    // =========================================

    private void loadImages() {

        background = loadImage("story_background.png");

        for (int i = 0; i < imageFiles.length; i++) {

            characters[i] = trimTransparentBorders(
                    loadImage(imageFiles[i])
            );
        }

        // POWER ICONS (same files as the power button in Level 1)
        for (int i = 0; i < powerImageFiles.length; i++) {

            powerImages[i] = trimTransparentBorders(
                    loadImage(powerImageFiles[i])
            );
        }
    }

    // =========================================
    // IMAGE LOADER
    // =========================================

    private BufferedImage loadImage(String fileName) {

        String path = "/images/" + fileName;

        try {

            URL imageURL = getClass().getResource(path);

            if (imageURL == null) {

                System.out.println(
                        "IMAGE NOT FOUND: " + path
                );

                return null;
            }

            BufferedImage image =
                    ImageIO.read(imageURL);

            if (image == null) {

                System.out.println(
                        "INVALID IMAGE FILE: " + fileName
                );

                return null;
            }

            System.out.println(
                    "IMAGE LOADED: " + fileName
            );

            return image;

        } catch (Exception e) {

            System.out.println(
                    "ERROR LOADING IMAGE: " + fileName
            );

            e.printStackTrace();

            return null;
        }
    }

    // =========================================
    // REMOVE TRANSPARENT IMAGE BORDERS
    // =========================================

    private BufferedImage trimTransparentBorders(
            BufferedImage image
    ) {

        if (image == null) {
            return null;
        }

        int minX = image.getWidth();

        int minY = image.getHeight();

        int maxX = -1;

        int maxY = -1;

        for (int y = 0; y < image.getHeight(); y++) {

            for (int x = 0; x < image.getWidth(); x++) {

                int alpha =
                        (image.getRGB(x, y) >>> 24) & 0xff;

                if (alpha > 10) {

                    minX = Math.min(minX, x);

                    minY = Math.min(minY, y);

                    maxX = Math.max(maxX, x);

                    maxY = Math.max(maxY, y);
                }
            }
        }

        // NO VISIBLE PIXELS
        if (maxX < minX || maxY < minY) {

            return image;
        }

        // CROP TRANSPARENT BORDERS
        return image.getSubimage(
                minX,
                minY,
                maxX - minX + 1,
                maxY - minY + 1
        );
    }

    // =========================================
    // UPDATE CHARACTER SELECTION
    // =========================================

    private void updateSelection() {

        for (int i = 0;
                i < characterCards.length;
                i++) {

            if (i + 1 == selectedCharacter) {

                characterCards[i].setBorder(
                        BorderFactory.createLineBorder(
                                Color.YELLOW, 5
                        )
                );

                characterCards[i].setBackground(
                        new Color(45, 105, 55)
                );

            } else {

                characterCards[i].setBorder(
                        BorderFactory.createLineBorder(
                                Color.WHITE, 3
                        )
                );

                characterCards[i].setBackground(
                        new Color(30, 75, 45)
                );
            }
        }

        repaint();
    }

    // =========================================
    // BACKGROUND DRAWING
    // =========================================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        // BACKGROUND IMAGE
        if (background != null) {

            g.drawImage(
                    background,
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    this
            );

        } else {

            g.setColor(
                    new Color(25, 75, 45)
            );

            g.fillRect(
                    0,
                    0,
                    getWidth(),
                    getHeight()
            );
        }

        // DARK OVERLAY
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setColor(
                new Color(0, 0, 0, 110)
        );

        g2.fillRect(
                0,
                0,
                getWidth(),
                getHeight()
        );

        g2.dispose();
    }
}