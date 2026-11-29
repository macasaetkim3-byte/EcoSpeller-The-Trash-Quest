package ecospeller;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class GameMenu extends JPanel {

    // =========================================
    // FONTS
    // =========================================

    private static final String TITLE_FONT = "Oxanium";
    private static final String UI_FONT = "Rajdhani";

    // =========================================
    // POPUP SETTINGS
    // =========================================

    private static final int POP_W = 700;
    private static final int POP_H = 470;

    private static final int POPUP_NONE = 0;
    private static final int POPUP_HIGH_SCORE = 1;
    private static final int POPUP_INSTRUCTIONS = 2;

    private int popupType = POPUP_NONE;

    private String highScoreText = "0";

    // =========================================
    // BUTTON STYLE SETTINGS
    // =========================================

    // Extra space around each button.
    private static final int BUTTON_MARGIN = 5;

    // Icons drawn in code 
    private static final int ICON_NONE = 0;
    private static final int ICON_PLAY = 1;
    private static final int ICON_TROPHY = 2;
    private static final int ICON_HELP = 3;

    // =========================================
    // IMAGES
    // =========================================

    private BufferedImage background;
    private BufferedImage logo;
    private BufferedImage characters;
    private BufferedImage monsters;

    // =========================================
    // BUTTONS
    // =========================================

    private JButton startButton;
    private JButton highScoreButton;
    private JButton instructionsButton;
    private JButton closeButton;

    // =========================================
    // IDLE ANIMATION
    // =========================================

    private double animTime = 0;

    private Timer animTimer;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public GameMenu() {

        setLayout(null);

        setPreferredSize(new Dimension(
                Main.SCREEN_WIDTH,
                Main.SCREEN_HEIGHT
        ));

        setOpaque(true);

        loadImages();

        // Background music: main menu until the final results.
        // except level 1
        MusicPlayer.play(MusicPlayer.Track.MENU);

        // START GAME (gold, with a play icon and a soft pulsing glow)
        startButton = createStartButton("START GAME");

        startButton.addActionListener(e -> {

            StoryScreen story = new StoryScreen();

            Main.addScreen(story, "STORY");

            Main.showScreen("STORY");
        });

        // HIGH SCORE (green, trophy icon)
        highScoreButton = createMenuButton("HIGH SCORE", ICON_TROPHY);

        highScoreButton.addActionListener(e -> {

            highScoreText = String.valueOf(
                    HighScore.getHighScore()
            );

            showPopup(POPUP_HIGH_SCORE);
        });

        // INSTRUCTIONS (green, question mark icon)
        instructionsButton = createMenuButton("INSTRUCTIONS", ICON_HELP);

        instructionsButton.addActionListener(e ->
                showPopup(POPUP_INSTRUCTIONS)
        );

        // CLOSE (green)
        closeButton = createMenuButton("CLOSE", ICON_NONE);

        closeButton.setVisible(false);

        closeButton.addActionListener(e -> closePopup());

        add(startButton);
        add(highScoreButton);
        add(instructionsButton);
        add(closeButton);

        setupInput();

        // =====================================
        // INITIAL LAYOUT
        // =====================================

        updateLayout();

        // =====================================
        // IDLE ANIMATION
        // =====================================

        animTimer = new Timer(33, e -> {

            if (isShowing()) {

                animTime += 0.033;

                repaint();
            }
        });

        animTimer.start();

        // =====================================
        // WINDOW RESIZE LISTENER
        // =====================================

        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {

                updateLayout();

                repaint();
            }
        });
    }

    // =========================================
    // FONT HELPERS
    // =========================================

    private Font titleFont(int style, float size) {

        return new Font(
                TITLE_FONT,
                style,
                Math.round(size)
        );
    }

    private Font uiFont(int style, float size) {

        return new Font(
                UI_FONT,
                style,
                Math.round(size)
        );
    }

    // =========================================
    // KEYBOARD + MOUSE
    // =========================================

    private void setupInput() {

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"),
                "closePopup"
        );

        getActionMap().put("closePopup", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (popupType != POPUP_NONE) {

                    closePopup();
                }
            }
        });

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                if (popupType != POPUP_NONE
                        && !getPopupRect().contains(e.getPoint())) {

                    closePopup();
                }
            }
        });
    }

    // =========================================
    // SHOW / CLOSE POPUP
    // =========================================

    private void showPopup(int type) {

        popupType = type;

        startButton.setVisible(false);
        highScoreButton.setVisible(false);
        instructionsButton.setVisible(false);

        closeButton.setVisible(true);

        updateLayout();

        repaint();
    }

    private void closePopup() {

        popupType = POPUP_NONE;

        closeButton.setVisible(false);

        startButton.setVisible(true);
        highScoreButton.setVisible(true);
        instructionsButton.setVisible(true);

        updateLayout();

        repaint();
    }

    // =========================================
    // LOAD IMAGES
    // =========================================

    private void loadImages() {

        background = loadImage("/images/main_menu.png");

        logo = trimTransparent(
                loadImage("/images/logo.png")
        );

        characters = trimTransparent(
                loadImage("/images/characters.png")
        );

        monsters = trimTransparent(
                loadImage("/images/monsters.png")
        );
    }

    private BufferedImage loadImage(String path) {

        try {

            return ImageIO.read(
                    getClass().getResource(path)
            );

        } catch (Exception e) {

            System.out.println("Image not found: " + path);

            return null;
        }
    }

    // =========================================
    // TRIM TRANSPARENT PADDING
    // =========================================

    private BufferedImage trimTransparent(BufferedImage img) {

        if (img == null) {

            return null;
        }

        int minX = img.getWidth();
        int minY = img.getHeight();

        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < img.getHeight(); y++) {

            for (int x = 0; x < img.getWidth(); x++) {

                int alpha = (img.getRGB(x, y) >>> 24) & 0xFF;

                if (alpha > 20) {

                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;

                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        if (maxX < minX || maxY < minY) {

            return img;
        }

        return img.getSubimage(
                minX,
                minY,
                maxX - minX + 1,
                maxY - minY + 1
        );
    }

    // =========================================
    // BUTTON FACTORIES
    // =========================================

    // Gold START GAME button.
    private JButton createStartButton(String text) {

        return new StyledButton(
                text,
                new Color(255, 232, 125),   // top
                new Color(232, 156, 28),    // bottom
                new Color(255, 248, 205),   // outline
                new Color(88, 48, 4),       // text
                new Color(255, 240, 170, 170), // text shadow
                new Color(255, 210, 80),    // glow
                ICON_PLAY,
                true                        // soft pulsing glow
        );
    }

    // Green button (HIGH SCORE, INSTRUCTIONS, CLOSE).
    private JButton createMenuButton(String text, int iconType) {

        return new StyledButton(
                text,
                new Color(84, 182, 94),     // top
                new Color(31, 104, 50),     // bottom
                new Color(190, 230, 175),   // outline
                Color.WHITE,                // text
                new Color(0, 0, 0, 150),    // text shadow
                new Color(170, 255, 170),   // glow
                iconType,
                false
        );
    }

    // Mixes a color toward another color 
    private static Color mix(Color from, Color to, float amount) {

        amount = Math.max(0f, Math.min(1f, amount));

        int r = Math.round(from.getRed()
                + (to.getRed() - from.getRed()) * amount);

        int g = Math.round(from.getGreen()
                + (to.getGreen() - from.getGreen()) * amount);

        int b = Math.round(from.getBlue()
                + (to.getBlue() - from.getBlue()) * amount);

        return new Color(r, g, b, from.getAlpha());
    }

    // =========================================
    // STYLED BUTTON
    // =========================================

    private class StyledButton extends JButton {

        private final Color topColor;
        private final Color bottomColor;
        private final Color outlineColor;
        private final Color textColor;
        private final Color textShadow;
        private final Color glowColor;

        private final int iconType;
        private final boolean pulse;

        // fully hovered 
        private float hover = 1f;

        private final Timer hoverTimer;

        StyledButton(
                String text,
                Color topColor,
                Color bottomColor,
                Color outlineColor,
                Color textColor,
                Color textShadow,
                Color glowColor,
                int iconType,
                boolean pulse
        ) {

            super(text);

            this.topColor = topColor;
            this.bottomColor = bottomColor;
            this.outlineColor = outlineColor;
            this.textColor = textColor;
            this.textShadow = textShadow;
            this.glowColor = glowColor;
            this.iconType = iconType;
            this.pulse = pulse;

            setFont(titleFont(Font.BOLD, 20f));

            setForeground(textColor);

            setFocusPainted(false);

            setContentAreaFilled(false);

            setBorderPainted(false);

            setBorder(new EmptyBorder(0, 0, 0, 0));

            setOpaque(false);

            setRolloverEnabled(true);

            setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Smooth hover animation
            hoverTimer = new Timer(16, e -> {

                float target = getModel().isRollover() ? 1f : 0f;

                if (hover < target) {

                    hover = Math.min(target, hover + 0.14f);

                } else if (hover > target) {

                    hover = Math.max(target, hover - 0.14f);
                }

                repaint();

                if (hover == target) {

                    ((Timer) e.getSource()).stop();
                }
            });

            getModel().addChangeListener(e -> {

                if (!hoverTimer.isRunning()) {

                    hoverTimer.start();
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

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_FRACTIONALMETRICS,
                    RenderingHints.VALUE_FRACTIONALMETRICS_ON
            );

            boolean pressed = getModel().isPressed();

            int m = BUTTON_MARGIN;

            int arc = 18;

            // The button face 
            int fx = m;
            int fh = getHeight() - (m * 2) - 4;
            int fw = getWidth() - (m * 2);
            int fy = m + (pressed ? 3 : 0);

            // =================================
            // GLOW (hover, and a soft pulse for START GAME)
            // =================================

            float glow = hover * 0.9f;

            if (pulse && !pressed) {

                float wave = (float) (
                        Math.sin(System.nanoTime() / 3.0e8) * 0.5 + 0.5
                );

                glow = Math.max(glow, 0.22f + 0.28f * wave);
            }

            if (glow > 0f && !pressed) {

                g2.setStroke(new BasicStroke(1.6f));

                for (int i = 1; i <= m; i++) {

                    float fade = 1f - ((i - 1) / (float) m);

                    int alpha = Math.max(0, Math.min(255,
                            Math.round(255 * glow * 0.32f * fade)));

                    g2.setColor(new Color(
                            glowColor.getRed(),
                            glowColor.getGreen(),
                            glowColor.getBlue(),
                            alpha
                    ));

                    g2.drawRoundRect(
                            fx - i,
                            fy - i,
                            fw + i * 2,
                            fh + i * 2,
                            arc + i * 2,
                            arc + i * 2
                    );
                }
            }

            // =================================
            // SHADOW
            // =================================

            if (!pressed) {

                g2.setColor(new Color(0, 0, 0, 110));

                g2.fillRoundRect(
                        fx + 1,
                        fy + 4,
                        fw - 2,
                        fh,
                        arc,
                        arc
                );
            }

            // =================================
            // FACE (gradient, brighter on hover, darker when pressed)
            // =================================

            Color top = mix(topColor, Color.WHITE, hover * 0.14f);

            Color bottom = mix(bottomColor, Color.WHITE, hover * 0.14f);

            if (pressed) {

                top = mix(topColor, Color.BLACK, 0.22f);

                bottom = mix(bottomColor, Color.BLACK, 0.22f);
            }

            g2.setPaint(new GradientPaint(
                    0, fy, top,
                    0, fy + fh, bottom
            ));

            g2.fillRoundRect(fx, fy, fw, fh, arc, arc);

            // =================================
            // SHINY HIGHLIGHT 
            // =================================

            Shape oldClip = g2.getClip();

            g2.clip(new RoundRectangle2D.Float(
                    fx, fy, fw, fh, arc, arc
            ));

            int glossHeight = (int) (fh * 0.52f);

            g2.setPaint(new GradientPaint(
                    0, fy, new Color(255, 255, 255, 105),
                    0, fy + glossHeight, new Color(255, 255, 255, 8)
            ));

            g2.fillRect(fx, fy, fw, glossHeight);

            g2.setClip(oldClip);

            // =================================
            // OUTLINE
            // =================================

            g2.setStroke(new BasicStroke(2.5f));

            g2.setColor(outlineColor);

            g2.drawRoundRect(
                    fx + 1,
                    fy + 1,
                    fw - 2,
                    fh - 2,
                    arc - 1,
                    arc - 1
            );

            // =================================
            // ICON + TEXT (centered together)
            // =================================

            g2.setFont(getFont());

            FontMetrics fm = g2.getFontMetrics();

            String text = getText();

            int textWidth = fm.stringWidth(text);

            int iconSize = (iconType == ICON_NONE)
                    ? 0
                    : (int) (fh * 0.52f);

            int gap = (iconType == ICON_NONE)
                    ? 0
                    : (int) (fh * 0.22f);

            // If the button is too narrow, skip the icon.
            if (iconSize + gap + textWidth > fw - 16) {

                iconSize = 0;

                gap = 0;
            }

            int total = iconSize + gap + textWidth;

            int startX = fx + (fw - total) / 2;

            int centerY = fy + fh / 2;

            if (iconSize > 0) {

                drawIcon(
                        g2,
                        iconType,
                        startX + iconSize / 2,
                        centerY,
                        iconSize
                );
            }

            g2.setFont(getFont());

            int textX = startX + iconSize + gap;

            int textY = centerY
                    + (fm.getAscent() - fm.getDescent()) / 2;

            // Text shadow
            g2.setColor(textShadow);

            g2.drawString(text, textX + 1, textY + 2);

            // Text
            g2.setColor(textColor);

            g2.drawString(text, textX, textY);

            g2.dispose();
        }

        // =========================================
        // ICONS 
        // =========================================

        private void drawIcon(
                Graphics2D g2,
                int type,
                int cx,
                int cy,
                int s
        ) {

            if (type == ICON_PLAY) {

                // Play triangle
                Path2D.Float triangle = new Path2D.Float();

                triangle.moveTo(cx - s * 0.30f, cy - s * 0.48f);
                triangle.lineTo(cx - s * 0.30f, cy + s * 0.48f);
                triangle.lineTo(cx + s * 0.52f, cy);
                triangle.closePath();

                g2.setColor(textColor);

                g2.fill(triangle);

                // Soft rounded corners
                g2.setStroke(new BasicStroke(
                        s * 0.14f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

                g2.draw(triangle);

            } else if (type == ICON_TROPHY) {

                Color gold = new Color(255, 215, 60);

                Color edge = new Color(0, 0, 0, 90);

                // Cup
                Path2D.Float cup = new Path2D.Float();

                cup.moveTo(cx - s * 0.36f, cy - s * 0.46f);
                cup.lineTo(cx + s * 0.36f, cy - s * 0.46f);
                cup.quadTo(
                        cx + s * 0.36f, cy + s * 0.12f,
                        cx + s * 0.06f, cy + s * 0.14f
                );
                cup.lineTo(cx - s * 0.06f, cy + s * 0.14f);
                cup.quadTo(
                        cx - s * 0.36f, cy + s * 0.12f,
                        cx - s * 0.36f, cy - s * 0.46f
                );
                cup.closePath();

                // Handles
                g2.setColor(gold);

                g2.setStroke(new BasicStroke(
                        s * 0.09f,
                        BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND
                ));

                g2.drawArc(
                        Math.round(cx - s * 0.62f),
                        Math.round(cy - s * 0.40f),
                        Math.round(s * 0.40f),
                        Math.round(s * 0.40f),
                        90,
                        180
                );

                g2.drawArc(
                        Math.round(cx + s * 0.22f),
                        Math.round(cy - s * 0.40f),
                        Math.round(s * 0.40f),
                        Math.round(s * 0.40f),
                        270,
                        180
                );

                // Cup, stem and base
                g2.fill(cup);

                g2.fillRect(
                        Math.round(cx - s * 0.06f),
                        Math.round(cy + s * 0.12f),
                        Math.max(2, Math.round(s * 0.12f)),
                        Math.round(s * 0.22f)
                );

                g2.fillRoundRect(
                        Math.round(cx - s * 0.26f),
                        Math.round(cy + s * 0.32f),
                        Math.round(s * 0.52f),
                        Math.max(3, Math.round(s * 0.14f)),
                        4,
                        4
                );

                // Thin dark edge so it stays visible on the green
                g2.setColor(edge);

                g2.setStroke(new BasicStroke(1.2f));

                g2.draw(cup);

            } else if (type == ICON_HELP) {

                // White circle with a green question mark
                g2.setColor(new Color(255, 255, 255, 235));

                g2.fillOval(cx - s / 2, cy - s / 2, s, s);

                g2.setFont(titleFont(Font.BOLD, s * 0.78f));

                FontMetrics qm = g2.getFontMetrics();

                g2.setColor(new Color(30, 100, 50));

                g2.drawString(
                        "?",
                        cx - qm.stringWidth("?") / 2,
                        cy + (qm.getAscent() - qm.getDescent()) / 2
                );
            }
        }
    }

    // =========================================
    // GET EFFECTIVE PANEL SIZE
    // =========================================

    private Dimension getEffectiveSize() {

        int w = getWidth();
        int h = getHeight();

        if (w <= 0 || h <= 0) {

            Dimension preferred = getPreferredSize();

            w = preferred.width;
            h = preferred.height;
        }

        return new Dimension(w, h);
    }

    // =========================================
    // POPUP SIZE AND POSITION
    // =========================================

    private double getPopupScale() {

        Dimension size = getEffectiveSize();

        double scale = Math.min(
                size.width * 0.78 / POP_W,
                size.height * 0.86 / POP_H
        );

        return Math.min(scale, 1.4);
    }

    private Rectangle getPopupRect() {

        Dimension size = getEffectiveSize();

        double scale = getPopupScale();

        int pw = (int) (POP_W * scale);
        int ph = (int) (POP_H * scale);

        return new Rectangle(
                (size.width - pw) / 2,
                (size.height - ph) / 2,
                pw,
                ph
        );
    }

    // =========================================
    // PLACE A BUTTON (adds the glow margin around it)
    // =========================================

    private void placeButton(JButton button, int x, int y, int w, int h) {

        int m = BUTTON_MARGIN;

        button.setBounds(
                x - m,
                y - m,
                w + (m * 2),
                h + (m * 2)
        );
    }

    // =========================================
    // RESPONSIVE LAYOUT
    // =========================================

    private void updateLayout() {

        Dimension size = getEffectiveSize();

        int w = size.width;
        int h = size.height;

        if (w <= 0 || h <= 0) {

            return;
        }

        // =====================================
        // MENU BUTTONS
        // =====================================

        int buttonWidth = Math.max(
                210,
                Math.min(290, (int) (w * 0.19))
        );

        int buttonHeight = Math.max(
                46,
                Math.min(66, (int) (h * 0.092))
        );

        int startHeight = (int) (buttonHeight * 1.2);

        int buttonGap = Math.max(
                12,
                (int) (h * 0.022)
        );

        int totalButtonHeight =
                startHeight
                + (buttonHeight * 2)
                + (buttonGap * 2);

        int buttonX = (w - buttonWidth) / 2;

        int areaTop = (int) (h * 0.52);

        int areaBottom = getBaseline(h);

        int buttonStartY = areaTop
                + ((areaBottom - areaTop) - totalButtonHeight) / 2;

        // START GAME
        placeButton(
                startButton,
                buttonX,
                buttonStartY,
                buttonWidth,
                startHeight
        );

        // HIGH SCORE
        placeButton(
                highScoreButton,
                buttonX,
                buttonStartY + startHeight + buttonGap,
                buttonWidth,
                buttonHeight
        );

        // INSTRUCTIONS
        placeButton(
                instructionsButton,
                buttonX,
                buttonStartY + startHeight
                + buttonHeight + (buttonGap * 2),
                buttonWidth,
                buttonHeight
        );

        // =====================================
        // BUTTON FONTS
        // =====================================

        int fontSize = Math.max(
                15,
                Math.min(24, (int) (w * 0.0185))
        );

        startButton.setFont(
                titleFont(Font.BOLD, fontSize + 3)
        );

        highScoreButton.setFont(
                titleFont(Font.BOLD, fontSize)
        );

        instructionsButton.setFont(
                titleFont(Font.BOLD, fontSize)
        );

        // =====================================
        // CLOSE BUTTON
        // =====================================

        double scale = getPopupScale();

        Rectangle pop = getPopupRect();

        placeButton(
                closeButton,
                pop.x + (int) (250 * scale),
                pop.y + (int) (405 * scale),
                (int) (200 * scale),
                (int) (48 * scale)
        );

        closeButton.setFont(
                titleFont(Font.BOLD, (float) (20 * scale))
        );
    }

    // =========================================
    // ENSURE LAYOUT BEFORE CHILD COMPONENTS
    // =========================================

    @Override
    public void doLayout() {

        super.doLayout();

        updateLayout();
    }

    // =========================================
    // GROUND LINE
    // =========================================

    private int getBaseline(int h) {

        return (int) (h * 0.955);
    }

    // =========================================
    // IMAGE HELPERS
    // =========================================

    private Rectangle fitRect(
            BufferedImage image,
            int x,
            int y,
            int width,
            int height,
            int hAlign,
            int vAlign
    ) {

        if (image == null) {

            return new Rectangle(0, 0, 0, 0);
        }

        double scale = Math.min(
                (double) width / image.getWidth(),
                (double) height / image.getHeight()
        );

        int newWidth = (int) (image.getWidth() * scale);

        int newHeight = (int) (image.getHeight() * scale);

        int drawX = x;

        if (hAlign == 0) {

            drawX = x + (width - newWidth) / 2;

        } else if (hAlign > 0) {

            drawX = x + (width - newWidth);
        }

        int drawY = y;

        if (vAlign == 0) {

            drawY = y + (height - newHeight) / 2;

        } else if (vAlign > 0) {

            drawY = y + (height - newHeight);
        }

        return new Rectangle(
                drawX,
                drawY,
                newWidth,
                newHeight
        );
    }

    private void drawSprite(
            Graphics2D g2,
            BufferedImage image,
            Rectangle r,
            int yOffset
    ) {

        if (image == null) {

            return;
        }

        g2.drawImage(
                image,
                r.x,
                r.y + yOffset,
                r.width,
                r.height,
                this
        );
    }

    // =========================================
    // GROUND SHADOW
    // =========================================

    private void drawGroundShadow(Graphics2D g2, Rectangle r) {

        if (r.width <= 0) {

            return;
        }

        int shadowWidth = (int) (r.width * 0.9);

        int shadowHeight = Math.max(
                14,
                (int) (r.width * 0.06)
        );

        int shadowX = r.x + (r.width - shadowWidth) / 2;

        int shadowY = r.y + r.height - shadowHeight / 2;

        g2.setColor(new Color(0, 0, 0, 55));

        g2.fillOval(
                shadowX - 8,
                shadowY - 3,
                shadowWidth + 16,
                shadowHeight + 6
        );

        g2.setColor(new Color(0, 0, 0, 85));

        g2.fillOval(
                shadowX,
                shadowY,
                shadowWidth,
                shadowHeight
        );
    }

    // =========================================
    // PAINT COMPONENT
    // =========================================

    @Override
    protected void paintComponent(Graphics g) {

        updateLayout();

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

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

        g2.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON
        );

        int w = getWidth();
        int h = getHeight();

        // =====================================
        // BACKGROUND
        // =====================================

        if (background != null) {

            g2.drawImage(
                    background,
                    0, 0,
                    w, h,
                    this
            );

        } else {

            g2.setColor(new Color(25, 75, 45));

            g2.fillRect(0, 0, w, h);
        }

        // =====================================
        // BOTTOM DARK GRADIENT
        // =====================================

        int fadeY = (int) (h * 0.5);

        g2.setPaint(new GradientPaint(
                0, fadeY, new Color(0, 0, 0, 0),
                0, h, new Color(0, 0, 0, 120)
        ));

        g2.fillRect(
                0,
                fadeY,
                w,
                h - fadeY
        );

        double t = animTime;

        double k = h / 700.0;

        // =====================================
        // LOGO - TOP CENTER
        // =====================================

        int logoWidth = (int) (w * 0.46);

        int logoHeight = (int) (h * 0.46);

        Rectangle logoRect = fitRect(
                logo,
                (w - logoWidth) / 2,
                (int) (h * 0.045),
                logoWidth,
                logoHeight,
                0,
                -1
        );

        drawSprite(
                g2,
                logo,
                logoRect,
                (int) (Math.sin(t * 1.6) * 6 * k)
        );

        // =====================================
        // CHARACTERS AND MONSTERS
        // =====================================

        int margin = (int) (w * 0.012);

        int sideWidth = (int) (w * 0.375);

        int sideHeight = (int) (h * 0.66);

        int sideY = getBaseline(h) - sideHeight;

        Rectangle charRect = fitRect(
                characters,
                margin,
                sideY,
                sideWidth,
                sideHeight,
                -1,
                1
        );

        Rectangle monsterRect = fitRect(
                monsters,
                w - margin - sideWidth,
                sideY,
                sideWidth,
                sideHeight,
                1,
                1
        );

        drawGroundShadow(g2, charRect);

        drawGroundShadow(g2, monsterRect);

        // CHARACTER IDLE ANIMATION
        drawSprite(
                g2,
                characters,
                charRect,
                -(int) (
                        (Math.sin(t * 2.0) + 1)
                        / 2 * 4 * k
                )
        );

        // MONSTER IDLE ANIMATION
        drawSprite(
                g2,
                monsters,
                monsterRect,
                -(int) (
                        (Math.sin(t * 1.7 + 1.2) + 1)
                        / 2 * 6 * k
                )
        );

        // =====================================
        // POPUP
        // =====================================

        if (popupType != POPUP_NONE) {

            drawPopup(g2, w, h);
        }

        g2.dispose();
    }

    // =========================================
    // DRAW POPUP
    // =========================================

    private void drawPopup(Graphics2D g2, int w, int h) {

        g2.setColor(new Color(0, 0, 0, 150));

        g2.fillRect(0, 0, w, h);

        double scale = getPopupScale();

        Rectangle pop = getPopupRect();

        Graphics2D p = (Graphics2D) g2.create();

        p.translate(pop.x, pop.y);

        p.scale(scale, scale);

        // BLACK POPUP BOX
        p.setColor(new Color(0, 0, 0, 245));

        p.fillRoundRect(
                0, 0,
                POP_W, POP_H,
                30, 30
        );

        // WHITE OUTLINE
        p.setColor(new Color(255, 255, 255, 200));

        p.setStroke(new BasicStroke(3f));

        p.drawRoundRect(
                1, 1,
                POP_W - 3,
                POP_H - 3,
                30, 30
        );

        p.setStroke(new BasicStroke(1f));

        String title = (popupType == POPUP_HIGH_SCORE)
                ? "HIGH SCORE"
                : "HOW TO PLAY";

        // TITLE
        p.setFont(titleFont(Font.BOLD, 38f));

        p.setColor(Color.WHITE);

        drawCentered(
                p,
                title,
                POP_W / 2,
                62
        );

        // GREEN LINE
        p.setColor(new Color(46, 160, 67));

        p.fillRoundRect(
                POP_W / 2 - 120,
                76,
                240,
                5,
                5,
                5
        );

        if (popupType == POPUP_HIGH_SCORE) {

            drawHighScoreContent(p);

        } else {

            drawInstructionsContent(p);
        }

        p.dispose();
    }

    // =========================================
    // HIGH SCORE CONTENT
    // =========================================

    private void drawHighScoreContent(Graphics2D p) {

        p.setFont(uiFont(Font.BOLD, 24f));

        p.setColor(new Color(200, 200, 200));

        drawCentered(
                p,
                "BEST SCORE",
                POP_W / 2,
                150
        );

        // SCORE NUMBER
        p.setFont(titleFont(Font.BOLD, 100f));

        p.setColor(new Color(255, 215, 60));

        drawCentered(
                p,
                highScoreText,
                POP_W / 2,
                258
        );

        p.setFont(uiFont(Font.BOLD, 24f));

        p.setColor(new Color(200, 200, 200));

        drawCentered(
                p,
                "POINTS",
                POP_W / 2,
                296
        );

        String message = highScoreText.equals("0")
                ? "No high score yet. Be the first to set one!"
                : "Can you beat it? Collect garbage, spell right and sort it correctly to climb higher!";

        p.setFont(uiFont(Font.PLAIN, 20f));

        p.setColor(Color.WHITE);

        drawWrapped(
                p,
                message,
                POP_W / 2,
                346,
                520,
                26,
                true
        );
    }

    // =========================================
    // INSTRUCTIONS CONTENT
    // =========================================

    private void drawInstructionsContent(Graphics2D p) {

        String[] headings = {

            "Collect garbage, avoid the monster",
            "Answer the spelling questions",
            "Sort the garbage into the right bins",
            "Earn points, protect the forest!"
        };

        String[] details = {

            "RIGHT ARROW to run, SPACEBAR to jump, E or click the icon for your power. "
            + "A spelling question appears every 3 garbage.",

            "Pick the correct answer before the timer runs out. "
            + "A wrong answer costs you a life, so spell carefully!",

            "Click Biodegradable, Non-biodegradable or Recyclable. "
            + "You have 5 seconds for each garbage, and a wrong pick costs a life.",

            "Every garbage collected, correct answer and correct sort "
            + "gives you 5 points. Aim for a new high score!"
        };

        int rowStart = 105;

        int rowHeight = 73;

        for (int i = 0; i < 4; i++) {

            int ry = rowStart + (i * rowHeight);

            // NUMBER CIRCLE
            p.setColor(new Color(46, 160, 67));

            p.fillOval(
                    48,
                    ry + 6,
                    44,
                    44
            );

            p.setColor(Color.WHITE);

            p.setFont(titleFont(Font.BOLD, 24f));

            drawCentered(
                    p,
                    String.valueOf(i + 1),
                    70,
                    ry + 38
            );

            // HEADING
            p.setFont(titleFont(Font.BOLD, 19f));

            p.setColor(new Color(190, 230, 175));

            p.drawString(
                    headings[i],
                    112,
                    ry + 22
            );

            // DETAILS
            p.setFont(uiFont(Font.PLAIN, 17f));

            p.setColor(new Color(225, 225, 225));

            drawWrapped(
                    p,
                    details[i],
                    112,
                    ry + 44,
                    550,
                    20,
                    false
            );
        }
    }

    // =========================================
    // TEXT HELPERS
    // =========================================

    private void drawCentered(
            Graphics2D g2,
            String text,
            int cx,
            int y
    ) {

        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(
                text,
                cx - fm.stringWidth(text) / 2,
                y
        );
    }

    // =========================================
    // WRAPPED TEXT
    // =========================================

    private void drawWrapped(
            Graphics2D g2,
            String text,
            int x,
            int y,
            int maxWidth,
            int lineHeight,
            boolean centered
    ) {

        FontMetrics fm = g2.getFontMetrics();

        String[] words = text.split(" ");

        String line = "";

        for (String word : words) {

            String test = line.isEmpty()
                    ? word
                    : line + " " + word;

            if (fm.stringWidth(test) > maxWidth
                    && !line.isEmpty()) {

                int lx = centered
                        ? x - fm.stringWidth(line) / 2
                        : x;

                g2.drawString(line, lx, y);

                y += lineHeight;

                line = word;

            } else {

                line = test;
            }
        }

        if (!line.isEmpty()) {

            int lx = centered
                    ? x - fm.stringWidth(line) / 2
                    : x;

            g2.drawString(line, lx, y);
        }
    }

    @Override
    public void addNotify() {

        super.addNotify();


        updateLayout();
    }
}