package ecospeller;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.HashMap;

public class Level2 extends JPanel {

    // ==============
    // game settings
    // ==============

    private static final int GAME_WIDTH = 1000;
    private static final int GAME_HEIGHT = 600;

    // garbage picture box, wider than tall since most garbage images are wide.
    // sits inside the black card (see drawGarbageCard)
    private static final int TRASH_W = 172;
    private static final int TRASH_H = 125;

    // black card: picture on top, garbage name at the bottom
    private static final int CARD_W = 200;
    private static final int CARD_H = 188;

    private static final int MAX_LIVES = 3;

    // ==============
    // fonts
    // Oxanium = titles / score / timer / bin names
    // Rajdhani = instructions / small text
    // ==============

    private static final String TITLE_FONT = "Oxanium";
    private static final String UI_FONT = "Rajdhani";

    // ==============
    // exit button + confirm popup
    // ==============

    private static final String MENU_SCREEN_NAME = "MENU";

    // X button size / position
    private final Rectangle exitButtonBounds =
            new Rectangle(GAME_WIDTH - 70, 25, 50, 50);

    // popup + yes / no buttons
    private final Rectangle popupBounds =
            new Rectangle(250, 170, 500, 260);

    private final Rectangle yesButtonBounds =
            new Rectangle(295, 345, 190, 50);

    private final Rectangle noButtonBounds =
            new Rectangle(515, 345, 190, 50);

    private boolean exitPopupVisible = false;
    private boolean hoverExit = false;
    private boolean hoverYes = false;
    private boolean hoverNo = false;
    private boolean exitPressed = false;
    private boolean yesPressed = false;
    private boolean noPressed = false;

    // ==============
    // loading + ready 3 2 1 go
    // ==============

    private enum Phase { LOADING, COUNTDOWN, PLAYING }

    private Phase phase = Phase.LOADING;

    private final String[] readySteps = { "3", "2", "1", "GO!" };

    private int readyStep = 0;

    // how long each number stays on screen (ms)
    private static final int READY_STEP_MS = 280;

    // time on the current number, used for the pop animation
    private int readyElapsed = 0;

    private Timer readyTimer;
    private Timer loadingTimer;

    private SwingWorker<Void, Void> loadingWorker;

    private int loadingTick = 0;

    // ==============
    // images
    // ==============

    private BufferedImage background;
    private BufferedImage currentTrashImage;
    private BufferedImage characterImage;
    private BufferedImage heartImage;

    private final BufferedImage[] binImages = new BufferedImage[3];

    private final HashMap<String, BufferedImage> imageCache =
            new HashMap<>();

    private String thinkingImage;
    private String happyImage;
    private String sadImage;

    // ==============
    // bins (3 of them)
    // ==============

    private final String[] binNames = {
        "BIODEGRADABLE",
        "NON-BIODEGRADABLE",
        "RECYCLABLE"
    };

    // label colors: green, orange, blue
    private final Color[] binLabelColors = {
        new Color(46, 160, 67),
        new Color(245, 130, 20),
        new Color(50, 120, 230)
    };

    private final String[] binFileNames = {
        "biodegradable.png",
        "non_biodegradable.png",
        "recyclable.png"
    };

    private final Rectangle[] binBounds = {
        new Rectangle(40, 385, 205, 145),
        new Rectangle(275, 385, 205, 145),
        new Rectangle(510, 385, 205, 145)
    };

    // ==============
    // garbage categories
    // biodegradable, recyclable, non-biodegradable
    // add new items here, names have to match the file names (no .png)
    // ==============

    private static final java.util.Set<String> BIODEGRADABLE_ITEMS =
            new java.util.HashSet<>(java.util.Arrays.asList(
                    "banana_peel",
                    "apple_core",
                    "food_waste",
                    "orange_peel",
                    "mango_seed",
                    "mango_peel",
                    "watermelon_rind",
                    "pineapple_peel",
                    "corn_husk",
                    "corn_cob",
                    "eggshells",
                    "fish_bones",
                    "chicken_bones",
                    "potato_peel",
                    "carrot_peel",
                    "onion_peel",
                    "cabbage_leaves",
                    "lettuce_waste",
                    "coconut_shell",
                    "coconut_husk"
            ));

    private static final java.util.Set<String> RECYCLABLE_ITEMS =
            new java.util.HashSet<>(java.util.Arrays.asList(
                    "bottle",
                    "can",
                    "glass",
                    "carton",
                    "newspaper",
                    "paper",
                    "cardboard_box",
                    "magazine",
                    "office_paper",
                    "paper_bag",
                    "egg_carton",
                    "cereal_box",
                    "milk_carton",
                    "juice_carton",
                    "plastic_container",
                    "plastic_jar",
                    "detergent_bottle",
                    "shampoo_bottle",
                    "water_jug",
                    "soda_bottle"
            ));

    private static final java.util.Set<String> NON_BIODEGRADABLE_ITEMS =
            new java.util.HashSet<>(java.util.Arrays.asList(
                    "plastic_bag",
                    "styrofoam_cup",
                    "styrofoam_container",
                    "plastic_straw",
                    "plastic_spoon",
                    "plastic_fork",
                    "plastic_knife",
                    "candy_wrapper",
                    "snack_wrapper",
                    "chip_bag",
                    "cigarette_butt",
                    "rubber_tire",
                    "rubber_gloves",
                    "old_sponge",
                    "disposable_diaper",
                    "broken_mirror",
                    "toothbrush",
                    "broken_toy",
                    "plastic_hanger",
                    "marker_pen"
            ));

    // ==============
    // garbage state
    // ==============

    private ArrayList<String> garbageList = new ArrayList<>();

    private int currentIndex = 0;

    private int timeLeft = 5;

    private Timer countdownTimer;
    private Timer reactionTimer;

    private boolean gameFinished = false;
    private boolean answerProcessing = false;

    // card is centered above the 3 bins
    // bin area center is x = 377, so card starts at 377 - 200 / 2 = 277
    private int cardX = 277;
    private int cardY = 152;

    // picture box sits inside the card (14 px from left, 10 px from top)
    private int trashX = cardX + 14;
    private int trashY = cardY + 10;

    // ==============
    // character (right side, big)
    // same position + size for every reaction
    // ==============

    // box is anchored at the bottom so all reactions stand on the same ground line
    private final int CHARACTER_X = 725;
    private final int CHARACTER_Y = 95;
    private final int CHARACTER_WIDTH = 270;
    private final int CHARACTER_HEIGHT = 450;

    // ==============
    // lives + score
    // ==============

    private int lives = MAX_LIVES;

    private String feedbackMessage = "";

    private Color feedbackColor = Color.WHITE;

    // ==============
    // constructor
    // ==============

    public Level2() {

        setLayout(null);

        setPreferredSize(new Dimension(
                Main.SCREEN_WIDTH,
                Main.SCREEN_HEIGHT
        ));

        setFocusable(true);

        // fresh 3 lives
        lives = MAX_LIVES;
        GameData.lives = lives;

        // only the garbage collected in level 1
        garbageList = new ArrayList<>(
                GameData.collectedGarbage
        );

        setupMouseControls();

        setupKeys();

        // nothing to sort -> straight to results
        if (garbageList.isEmpty()) {

            finishSorting();

        } else {

            // images load in the background so NEXT in level 1 is instant.
            // order: loading screen, then 3 2 1 GO!, then the game
            startLoading();
        }
    }

    // ==============
    // loading screen
    // images load in the background
    // ==============

    private void startLoading() {

        phase = Phase.LOADING;

        loadingTimer = new Timer(80, e -> {

            loadingTick++;

            repaint();
        });

        loadingTimer.start();

        loadingWorker = new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() {

                loadImages();

                // preload every garbage image so there's no delay
                // when each item shows up
                for (String item : garbageList) {

                    loadImage(getGarbageFileName(item));
                }

                return null;
            }

            @Override
            protected void done() {

                loadingTimer.stop();

                if (isCancelled() || gameFinished) {
                    return;
                }

                loadCurrentGarbage();

                startReadyCountdown();
            }
        };

        loadingWorker.execute();
    }

    // ==============
    // ready 3 2 1 go
    // ==============

    private void startReadyCountdown() {

        phase = Phase.COUNTDOWN;

        readyStep = 0;

        readyElapsed = 0;

        // countdown sound starts with the countdown
        SoundEffects.play("countdown");

        // ticks every 30 ms so the pop animation looks smooth
        readyTimer = new Timer(30, e -> {

            if (gameFinished || exitPopupVisible) {
                return;
            }

            readyElapsed += 30;

            if (readyElapsed >= READY_STEP_MS) {

                readyElapsed = 0;

                readyStep++;

                // done counting, start the first item timer
                if (readyStep >= readySteps.length) {

                    readyTimer.stop();

                    phase = Phase.PLAYING;

                    startItemTimer();
                }
            }

            repaint();
        });

        readyTimer.start();

        repaint();
    }

    private void stopLoadingAndReady() {

        if (loadingTimer != null) {
            loadingTimer.stop();
        }

        if (readyTimer != null) {
            readyTimer.stop();
        }

        if (loadingWorker != null) {
            loadingWorker.cancel(true);
        }
    }

    // ==============
    // font helpers
    // ==============

    private Font titleFont(int style, float size) {
        return new Font(TITLE_FONT, style, Math.round(size));
    }

    private Font uiFont(int style, float size) {
        return new Font(UI_FONT, style, Math.round(size));
    }

    // ==============
    // image loader
    // ==============

    private BufferedImage loadImage(String filename) {

        if (imageCache.containsKey(filename)) {
            return imageCache.get(filename);
        }

        try {

            // images live in src/images
            String path = "/images/" + filename;

            java.net.URL url = getClass().getResource(path);

            if (url == null) {

                System.out.println("IMAGE NOT FOUND: " + path);

                return null;
            }

            BufferedImage image = ImageIO.read(url);

            if (image == null) {

                System.out.println("INVALID IMAGE: " + path);

                return null;
            }

            imageCache.put(filename, image);

            System.out.println("IMAGE LOADED: " + path);

            return image;

        } catch (Exception e) {

            System.out.println("ERROR LOADING IMAGE: " + filename);

            e.printStackTrace();

            return null;
        }
    }

    // ==============
    // load all images
    // ==============

    private void loadImages() {

        background = loadImage("sorting_area.png");

        for (int i = 0; i < binFileNames.length; i++) {

            binImages[i] = loadImage(binFileNames[i]);
        }

        heartImage = loadImage("heart.png");

        // reaction images depend on the selected character
        switch (GameData.selectedCharacter) {

            case 1:
                thinkingImage = "char1_thinking.png";
                happyImage = "char1_happy.png";
                sadImage = "char1_sad.png";
                break;

            case 2:
                thinkingImage = "char2_thinking.png";
                happyImage = "char2_happy.png";
                sadImage = "char2_sad.png";
                break;

            case 3:
                thinkingImage = "char3_thinking.png";
                happyImage = "char3_happy.png";
                sadImage = "char3_sad.png";
                break;

            default:
                thinkingImage = "char1_thinking.png";
                happyImage = "char1_happy.png";
                sadImage = "char1_sad.png";
                break;
        }

        // trim the padding so the character fills the big box
        cropCharacterImages();

        // starts on thinking
        characterImage = loadImage(thinkingImage);
    }

    // ==============
    // trim transparent padding
    // ==============

    private Rectangle getOpaqueBounds(BufferedImage img) {

        int minX = img.getWidth();
        int minY = img.getHeight();
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < img.getHeight(); y++) {

            for (int x = 0; x < img.getWidth(); x++) {

                int alpha = (img.getRGB(x, y) >> 24) & 0xFF;

                if (alpha > 20) {

                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        // fully transparent, keep the whole image
        if (maxX < 0) {

            return new Rectangle(0, 0, img.getWidth(), img.getHeight());
        }

        return new Rectangle(
                minX,
                minY,
                maxX - minX + 1,
                maxY - minY + 1
        );
    }

    private BufferedImage cropImage(BufferedImage img, Rectangle r) {

        return img.getSubimage(r.x, r.y, r.width, r.height);
    }

    private BufferedImage trimTransparent(BufferedImage img) {

        if (img == null) {
            return null;
        }

        return cropImage(img, getOpaqueBounds(img));
    }

    // crops thinking / happy / sad with the SAME rectangle so the
    // character doesn't jump or resize between reactions
    private void cropCharacterImages() {

        String[] names = { thinkingImage, happyImage, sadImage };

        BufferedImage[] imgs = new BufferedImage[names.length];

        BufferedImage ref = null;
        boolean sameSize = true;
        Rectangle union = null;

        for (int i = 0; i < names.length; i++) {

            imgs[i] = loadImage(names[i]);

            if (imgs[i] == null) {
                continue;
            }

            if (ref == null) {

                ref = imgs[i];

            } else if (imgs[i].getWidth() != ref.getWidth()
                    || imgs[i].getHeight() != ref.getHeight()) {

                sameSize = false;
            }
        }

        if (sameSize) {

            for (BufferedImage img : imgs) {

                if (img == null) {
                    continue;
                }

                Rectangle r = getOpaqueBounds(img);

                union = (union == null) ? r : union.union(r);
            }
        }

        for (int i = 0; i < names.length; i++) {

            if (imgs[i] == null) {
                continue;
            }

            Rectangle r = (sameSize && union != null)
                    ? union
                    : getOpaqueBounds(imgs[i]);

            imageCache.put(names[i], cropImage(imgs[i], r));
        }
    }

    // ==============
    // garbage image file name
    // ==============

    private String getGarbageFileName(String filename) {

        if (!filename.toLowerCase().endsWith(".png")) {

            filename = filename + ".png";
        }

        return filename;
    }

    // ==============
    // garbage name label
    // file name -> readable name
    //   banana_peel.png -> Banana Peel
    //   plastic_bag     -> Plastic Bag
    // ==============

    private String getGarbageLabel(String filename) {

        String name = filename.toLowerCase().trim();

        if (name.endsWith(".png")) {

            name = name.substring(0, name.length() - 4);
        }

        String[] words = name.split("[_\\-\\s]+");

        StringBuilder label = new StringBuilder();

        for (String word : words) {

            if (word.isEmpty()) {
                continue;
            }

            if (label.length() > 0) {
                label.append(' ');
            }

            label.append(Character.toUpperCase(word.charAt(0)));

            label.append(word.substring(1));
        }

        return label.toString();
    }

    // ==============
    // load current garbage
    // ==============

    private void loadCurrentGarbage() {

        if (currentIndex >= garbageList.size()) {

            finishSorting();

            return;
        }

        String filename = garbageList.get(currentIndex);

        // trim the padding so the garbage looks bigger
        currentTrashImage = trimTransparent(
                loadImage(getGarbageFileName(filename))
        );

        answerProcessing = false;

        timeLeft = 5;

        feedbackMessage = "";

        // back to thinking for the new garbage
        characterImage = loadImage(thinkingImage);

        repaint();
    }

    // ==============
    // mouse (bins, X button, popup)
    // ==============

    private void setupMouseControls() {

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                if (gameFinished) {
                    return;
                }

                Point p = toGamePoint(e);

                // popup open -> only yes / no work
                if (exitPopupVisible) {

                    yesPressed = yesButtonBounds.contains(p);

                    noPressed = !yesPressed
                            && noButtonBounds.contains(p);

                    repaint();

                    return;
                }

                // X button (the action happens on release)
                if (exitButtonBounds.contains(p)) {

                    exitPressed = true;

                    repaint();

                    return;
                }

                // bins only work after the countdown
                if (phase != Phase.PLAYING || answerProcessing) {
                    return;
                }

                // which bin got clicked?
                for (int i = 0; i < binBounds.length; i++) {

                    if (binBounds[i].contains(p)) {

                        checkAnswer(i);

                        return;
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {

                if (gameFinished) {
                    return;
                }

                Point p = toGamePoint(e);

                // yes / no
                if (exitPopupVisible) {

                    boolean yes = yesPressed
                            && yesButtonBounds.contains(p);

                    boolean no = noPressed
                            && noButtonBounds.contains(p);

                    yesPressed = false;
                    noPressed = false;

                    if (yes) {

                        exitToMenu();

                    } else if (no) {

                        exitPopupVisible = false;

                        hoverYes = false;
                        hoverNo = false;

                        repaint();

                    } else {

                        repaint();
                    }

                    return;
                }

                // X button
                if (exitPressed) {

                    exitPressed = false;

                    if (exitButtonBounds.contains(p)) {

                        exitPopupVisible = true;

                        hoverExit = false;
                    }

                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                hoverExit = false;
                hoverYes = false;
                hoverNo = false;
                exitPressed = false;
                yesPressed = false;
                noPressed = false;

                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {

            @Override
            public void mouseMoved(MouseEvent e) {

                Point p = toGamePoint(e);

                hoverExit = !exitPopupVisible
                        && exitButtonBounds.contains(p);

                hoverYes = exitPopupVisible
                        && yesButtonBounds.contains(p);

                hoverNo = exitPopupVisible
                        && noButtonBounds.contains(p);

                boolean overBin = false;

                if (!exitPopupVisible && phase == Phase.PLAYING && !answerProcessing) {

                    for (Rectangle b : binBounds) {

                        if (b.contains(p)) {
                            overBin = true;
                        }
                    }
                }

                setCursor(Cursor.getPredefinedCursor(
                        (hoverExit || hoverYes || hoverNo || overBin)
                                ? Cursor.HAND_CURSOR
                                : Cursor.DEFAULT_CURSOR
                ));

                repaint();
            }
        });
    }

    // esc opens / closes the exit popup
    private void setupKeys() {

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"),
                "escape"
        );

        getActionMap().put("escape", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (gameFinished) {
                    return;
                }

                exitPopupVisible = !exitPopupVisible;

                hoverExit = false;
                hoverYes = false;
                hoverNo = false;
                exitPressed = false;
                yesPressed = false;
                noPressed = false;

                repaint();
            }
        });
    }

    // real mouse position -> game coords (1000 x 600)
    private Point toGamePoint(MouseEvent e) {

        double scaleX = (double) getWidth() / GAME_WIDTH;

        double scaleY = (double) getHeight() / GAME_HEIGHT;

        return new Point(
                (int) (e.getX() / scaleX),
                (int) (e.getY() / scaleY)
        );
    }

    // YES = stop everything, back to main menu
    private void exitToMenu() {

        gameFinished = true;

        exitPopupVisible = false;

        if (countdownTimer != null) {

            countdownTimer.stop();
        }

        if (reactionTimer != null) {

            reactionTimer.stop();
        }

        stopLoadingAndReady();

        setCursor(Cursor.getDefaultCursor());

        // run is cancelled, next game starts from zero
        resetGameData();

        Main.showScreen(MENU_SCREEN_NAME);
    }

    // clears the score and everything saved from this run
    private void resetGameData() {

        GameData.score = 0;

        GameData.totalGarbageCollected = 0;

        GameData.correctSpellingAnswers = 0;

        GameData.correctlySortedGarbage = 0;

        GameData.collectedGarbage.clear();

        GameData.lives = 3;
    }

    // ==============
    // check the bin
    // ==============

    private void checkAnswer(int selectedBin) {

        if (gameFinished || answerProcessing) {
            return;
        }

        if (currentIndex >= garbageList.size()) {
            return;
        }

        answerProcessing = true;

        if (countdownTimer != null) {

            countdownTimer.stop();
        }

        String filename = garbageList.get(currentIndex);

        int correctBin = getCorrectBin(filename);

        if (selectedBin == correctBin) {

            // correct: happy -> thinking

            GameData.score += 5;

            GameData.correctlySortedGarbage++;

            SoundEffects.play("correct");

            characterImage = loadImage(happyImage);

            feedbackMessage = "CORRECT! +5 POINTS";

            feedbackColor = new Color(120, 255, 120);

            repaint();

            // show happy for a bit, then next garbage (back to thinking)
            reactionTimer = new Timer(800, e -> {

                ((Timer) e.getSource()).stop();

                moveToNextGarbage();
            });

            reactionTimer.setRepeats(false);

            reactionTimer.start();

        } else {

            // wrong: sad -> thinking

            loseLife("WRONG BIN! -1 LIFE");
        }
    }

    // ==============
    // lose a life
    // (wrong bin or time's up)
    // ==============

    private void loseLife(String message) {

        if (gameFinished) {
            return;
        }

        lives--;

        // last heart: play "hearts gone" right away (not when results opens),
        // otherwise just the normal wrong sound
        if (lives <= 0) {

            SoundEffects.play("hearts_gone");

        } else {

            SoundEffects.play("wrong");
        }

        GameData.lives = lives;

        characterImage = loadImage(sadImage);

        feedbackMessage = message;

        feedbackColor = Color.RED;

        repaint();

        // same garbage stays, player can try again if lives are left
        reactionTimer = new Timer(800, e -> {

            ((Timer) e.getSource()).stop();

            if (gameFinished) {
                return;
            }

            if (lives <= 0) {

                finishSorting();

                return;
            }

            // same garbage, fresh 5 seconds
            answerProcessing = false;

            feedbackMessage = "";

            // sad -> thinking
            characterImage = loadImage(thinkingImage);

            startItemTimer();

            repaint();
        });

        reactionTimer.setRepeats(false);

        reactionTimer.start();
    }

    // ==============
    // which bin is correct
    // 0 = biodegradable
    // 1 = non-biodegradable
    // 2 = recyclable
    // ==============

    private int getCorrectBin(String filename) {

        String name = filename.toLowerCase().trim();

        name = name.replace(".png", "");

        if (BIODEGRADABLE_ITEMS.contains(name)) {

            return 0;
        }

        if (RECYCLABLE_ITEMS.contains(name)) {

            return 2;
        }

        if (NON_BIODEGRADABLE_ITEMS.contains(name)) {

            return 1;
        }

        // not in any list, prints a warning so typos in file names are easy to spot
        System.out.println(
                "UNKNOWN GARBAGE (defaulting to NON-BIODEGRADABLE): "
                + name
        );

        return 1;
    }

    // ==============
    // item timer
    // pauses while the exit popup is open
    // ==============

    private void startItemTimer() {

        if (countdownTimer != null) {

            countdownTimer.stop();
        }

        timeLeft = 5;

        countdownTimer = new Timer(1000, e -> {

            if (gameFinished || answerProcessing || exitPopupVisible) {
                return;
            }

            timeLeft--;

            repaint();

            if (timeLeft <= 0) {

                countdownTimer.stop();

                // time's up = lose a life, same garbage stays
                answerProcessing = true;

                loseLife("TIME IS UP! -1 LIFE");
            }
        });

        countdownTimer.start();
    }

    // ==============
    // next garbage
    // ==============

    private void moveToNextGarbage() {

        if (gameFinished) {
            return;
        }

        if (countdownTimer != null) {

            countdownTimer.stop();
        }

        currentIndex++;

        if (currentIndex >= garbageList.size()) {

            // everything sorted
            finishSorting();

            return;
        }

        // loads the next garbage + resets the character to thinking
        loadCurrentGarbage();

        startItemTimer();
    }

    // ==============
    // finish level 2
    // ==============

    private void finishSorting() {

        if (gameFinished) {
            return;
        }

        gameFinished = true;

        exitPopupVisible = false;

        if (countdownTimer != null) {

            countdownTimer.stop();
        }

        if (reactionTimer != null) {

            reactionTimer.stop();
        }

        stopLoadingAndReady();

        GameData.lives = lives;

        // sorted everything with hearts left = win sound
        // ("hearts gone" already played in loseLife)
        if (lives > 0 && !garbageList.isEmpty()) {

            SoundEffects.play("win");
        }

        // all sorted = win, lives hit zero first = game over
        // (FinalResults figures that out)
        FinalResults results = new FinalResults();

        Main.addScreen(results, "RESULTS");

        Main.showScreen("RESULTS");
    }

    // ==============
    // draw image (no stretching, centered in the box)
    // ==============

    private void drawImageFit(
            Graphics2D g2,
            BufferedImage image,
            int x,
            int y,
            int width,
            int height
    ) {

        if (image == null) {
            return;
        }

        double imageRatio =
                (double) image.getWidth() / image.getHeight();

        double boxRatio =
                (double) width / height;

        int drawWidth;
        int drawHeight;

        if (imageRatio > boxRatio) {

            drawWidth = width;

            drawHeight = (int) (width / imageRatio);

        } else {

            drawHeight = height;

            drawWidth = (int) (height * imageRatio);
        }

        int drawX = x + (width - drawWidth) / 2;

        int drawY = y + (height - drawHeight) / 2;

        g2.drawImage(
                image,
                drawX,
                drawY,
                drawWidth,
                drawHeight,
                this
        );
    }

    // ==============
    // draw image (anchored at the bottom)
    // ==============

    private void drawImageFitBottom(
            Graphics2D g2,
            BufferedImage image,
            int x,
            int y,
            int width,
            int height
    ) {

        if (image == null) {
            return;
        }

        double imageRatio =
                (double) image.getWidth() / image.getHeight();

        double boxRatio =
                (double) width / height;

        int drawWidth;
        int drawHeight;

        if (imageRatio > boxRatio) {

            drawWidth = width;

            drawHeight = (int) (width / imageRatio);

        } else {

            drawHeight = height;

            drawWidth = (int) (height * imageRatio);
        }

        int drawX = x + (width - drawWidth) / 2;

        int drawY = y + height - drawHeight;

        g2.drawImage(
                image,
                drawX,
                drawY,
                drawWidth,
                drawHeight,
                this
        );
    }

    // ==============
    // paint
    // ==============

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        double scaleX = (double) getWidth() / GAME_WIDTH;

        double scaleY = (double) getHeight() / GAME_HEIGHT;

        g2.scale(scaleX, scaleY);

        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // crisp text
        g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        g2.setRenderingHint(
                RenderingHints.KEY_FRACTIONALMETRICS,
                RenderingHints.VALUE_FRACTIONALMETRICS_ON
        );

        // ==============
        // background
        // ==============

        if (background != null) {

            g2.drawImage(
                    background,
                    0,
                    0,
                    GAME_WIDTH,
                    GAME_HEIGHT,
                    this
            );

        } else {

            g2.setColor(new Color(125, 180, 105));

            g2.fillRect(
                    0,
                    0,
                    GAME_WIDTH,
                    GAME_HEIGHT
            );
        }

        // dark overlay
        g2.setColor(new Color(0, 0, 0, 75));

        g2.fillRect(
                0,
                0,
                GAME_WIDTH,
                GAME_HEIGHT
        );

        // ==============
        // loading screen
        // ==============

        if (phase == Phase.LOADING) {

            drawLoadingScreen(g2);

            drawExitButton(g2);

            drawExitPopup(g2);

            g2.dispose();

            return;
        }

        // ==============
        // title
        // ==============

        g2.setFont(titleFont(Font.BOLD, 28f));

        // dark green with a white outline
        drawOutlinedCentered(
                g2,
                "WASTE SORTING CHALLENGE",
                GAME_WIDTH / 2,
                40,
                new Color(0, 100, 0),
                Color.WHITE,
                3f
        );

        // outline method leaves the color on dark green,
        // so reset to white for the lines below
        g2.setColor(Color.WHITE);

        // instructions
        g2.setFont(uiFont(Font.PLAIN, 18f));

        drawCenteredText(
                g2,
                "Click the correct waste bin to sort the garbage!",
                72
        );

        // ==============
        // hud: score (top left)
        // ==============

        g2.setColor(new Color(0, 0, 0, 180));

        g2.fillRoundRect(
                20,
                15,
                170,
                50,
                15,
                15
        );

        g2.setColor(Color.WHITE);

        g2.setFont(titleFont(Font.BOLD, 17f));

        g2.drawString(
                "SCORE: " + GameData.score,
                35,
                46
        );

        // ==============
        // hud: lives + hearts (left of the X button)
        // ==============

        g2.setFont(titleFont(Font.BOLD, 15f));

        FontMetrics livesFm = g2.getFontMetrics();

        int livesLabelWidth = livesFm.stringWidth("LIVES:");

        // label + gap + 3 small hearts (24 px each, 30 px spacing)
        int livesBoxWidth = 12 + livesLabelWidth + 8 + 84 + 12;

        // shifted left to make room for the X button
        int livesBoxX = GAME_WIDTH - livesBoxWidth - 85;

        g2.setColor(new Color(0, 0, 0, 180));

        g2.fillRoundRect(
                livesBoxX,
                15,
                livesBoxWidth,
                40,
                15,
                15
        );

        g2.setColor(Color.WHITE);

        // "LIVES:" then the hearts on the same line
        g2.drawString(
                "LIVES:",
                livesBoxX + 12,
                41
        );

        drawHearts(
                g2,
                livesBoxX + 12 + livesLabelWidth + 8,
                23
        );

        drawExitButton(g2);

        // ==============
        // timer
        // ==============

        g2.setFont(titleFont(Font.BOLD, 21f));

        g2.setColor(timeLeft <= 2 ? Color.RED : Color.YELLOW);

        drawCenteredText(
                g2,
                "TIME LEFT: " + timeLeft
                + (timeLeft == 1 ? " SECOND" : " SECONDS"),
                112
        );

        // ==============
        // item number
        // ==============

        g2.setColor(Color.WHITE);

        g2.setFont(uiFont(Font.BOLD, 17f));

        drawCenteredText(
                g2,
                "GARBAGE ITEM: "
                + Math.min(currentIndex + 1, garbageList.size())
                + " / "
                + garbageList.size(),
                138
        );

        // ==============
        // character reaction (right side)
        // ==============

        if (characterImage != null) {

            drawImageFitBottom(
                    g2,
                    characterImage,
                    CHARACTER_X,
                    CHARACTER_Y,
                    CHARACTER_WIDTH,
                    CHARACTER_HEIGHT
            );
        }

        // ==============
        // current garbage
        // ==============

        // black card behind it (picture + name) so light stuff like glass is still visible
        if (!gameFinished) {

            drawGarbageCard(g2);
        }

        if (!gameFinished && currentTrashImage != null) {

            drawImageFit(
                    g2,
                    currentTrashImage,
                    trashX,
                    trashY,
                    TRASH_W,
                    TRASH_H
            );

        } else if (!gameFinished) {

            // white box if the image is missing
            g2.setColor(Color.WHITE);

            g2.fillRoundRect(
                    trashX,
                    trashY,
                    TRASH_W,
                    TRASH_H,
                    15,
                    15
            );

            g2.setColor(Color.BLACK);

            g2.setFont(uiFont(Font.BOLD, 15f));

            g2.drawString(
                    "TRASH",
                    trashX + 35,
                    trashY + 65
            );
        }

        // ==============
        // garbage name
        // bottom of the black card, under the picture
        // ==============

        if (!gameFinished && currentIndex < garbageList.size()) {

            drawGarbageLabel(
                    g2,
                    getGarbageLabel(garbageList.get(currentIndex))
            );
        }

        // ==============
        // feedback message
        // ==============

        if (!feedbackMessage.isEmpty()) {

            g2.setFont(titleFont(Font.BOLD, 20f));

            g2.setColor(feedbackColor);

            // centered over the bin area (x = 40 to 715)
            FontMetrics fm = g2.getFontMetrics();

            int textX = 377 - fm.stringWidth(feedbackMessage) / 2;

            g2.drawString(feedbackMessage, textX, 383);
        }

        // ==============
        // the 3 bins (clickable)
        // ==============

        for (int i = 0; i < binBounds.length; i++) {

            Rectangle bounds = binBounds[i];

            if (binImages[i] != null) {

                drawImageFit(
                        g2,
                        binImages[i],
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height
                );

            } else {

                // plain colored boxes if the bin images are missing
                Color[] binColors = {
                    new Color(70, 150, 70),
                    new Color(90, 110, 120),
                    new Color(55, 130, 210)
                };

                g2.setColor(binColors[i]);

                g2.fillRoundRect(
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height,
                        20,
                        20
                );
            }

            // bin label, colored text on a dark rounded bg
            g2.setFont(titleFont(Font.BOLD, 14f));

            FontMetrics fm = g2.getFontMetrics();

            int labelWidth = fm.stringWidth(binNames[i]);

            int labelX = bounds.x
                    + (bounds.width - labelWidth) / 2;

            int labelY = bounds.y + bounds.height + 22;

            g2.setColor(new Color(0, 0, 0, 170));

            g2.fillRoundRect(
                    labelX - 10,
                    labelY - fm.getAscent() - 2,
                    labelWidth + 20,
                    fm.getHeight() + 4,
                    12,
                    12
            );

            g2.setColor(binLabelColors[i]);

            g2.drawString(
                    binNames[i],
                    labelX,
                    labelY
            );
        }

        // ==============
        // ready 3 2 1 go
        // ==============

        if (phase == Phase.COUNTDOWN && readyStep < readySteps.length) {

            drawCountdownOverlay(g2);
        }

        drawExitPopup(g2);

        g2.dispose();
    }

    // ==============
    // garbage card (black rounded card)
    // same black style as the hud boxes and popups.
    // picture on top, name at the bottom, thin line in between
    // ==============

    private void drawGarbageCard(Graphics2D g2) {

        // soft shadow
        g2.setColor(new Color(0, 0, 0, 80));

        g2.fillRoundRect(cardX + 3, cardY + 5, CARD_W, CARD_H, 26, 26);

        // black card
        g2.setColor(new Color(0, 0, 0, 205));

        g2.fillRoundRect(cardX, cardY, CARD_W, CARD_H, 26, 26);

        // thin light outline (same as the popups)
        g2.setStroke(new BasicStroke(2.5f));

        g2.setColor(new Color(255, 255, 255, 170));

        g2.drawRoundRect(cardX, cardY, CARD_W, CARD_H, 26, 26);

        g2.setStroke(new BasicStroke(1f));

        // gray-green panel behind the picture. not black, not white,
        // so black garbage (tire) and white garbage (styrofoam) both show up.
        // the black part at the bottom is for the name
        g2.setColor(new Color(130, 145, 135, 240));

        g2.fillRoundRect(
                cardX + 8,
                cardY + 8,
                CARD_W - 16,
                130,
                20,
                20
        );
    }

    // garbage name, bottom part of the card
    private void drawGarbageLabel(Graphics2D g2, String text) {

        g2.setFont(titleFont(Font.BOLD, 20f));

        FontMetrics fm = g2.getFontMetrics();

        // light green, same as the numbers in the level 1 hud
        g2.setColor(new Color(190, 235, 145));

        // bottom area: from the line (cardY + 142) to the card's bottom edge,
        // text is centered in there
        int areaTop = cardY + 142;

        int areaHeight = CARD_H - 142;

        int textX = cardX + (CARD_W - fm.stringWidth(text)) / 2;

        int textY = areaTop + (areaHeight - fm.getHeight()) / 2
                + fm.getAscent();

        g2.drawString(text, textX, textY);
    }

    // ==============
    // hearts
    // ==============

    private void drawHearts(Graphics2D g2, int startX, int startY) {

        int heartSize = 24;
        int spacing = 30;

        // always draws 3, lost ones are dimmed
        for (int i = 0; i < MAX_LIVES; i++) {

            int hx = startX + i * spacing;

            boolean alive = i < lives;

            Composite oldComposite = g2.getComposite();

            if (!alive) {

                g2.setComposite(
                        AlphaComposite.getInstance(
                                AlphaComposite.SRC_OVER,
                                0.25f
                        )
                );
            }

            if (heartImage != null) {

                drawImageFit(
                        g2,
                        heartImage,
                        hx,
                        startY,
                        heartSize,
                        heartSize
                );

            } else {

                // red circle if heart.png is missing
                g2.setColor(Color.RED);

                g2.fillOval(hx, startY, heartSize, heartSize);
            }

            g2.setComposite(oldComposite);
        }
    }

    // ==============
    // centered text
    // ==============

    private void drawCenteredText(
            Graphics2D g2,
            String text,
            int y
    ) {

        FontMetrics fm = g2.getFontMetrics();

        int x = (GAME_WIDTH - fm.stringWidth(text)) / 2;

        g2.drawString(text, x, y);
    }

    // ==============
    // X (exit) button
    // ==============

    private void drawExitButton(Graphics2D g2) {

        Rectangle b = exitButtonBounds;

        Color fill;

        if (exitPressed) {

            fill = new Color(120, 30, 30, 235);

        } else if (hoverExit) {

            fill = new Color(200, 60, 60, 235);

        } else {

            fill = new Color(0, 0, 0, 180);
        }

        g2.setColor(fill);

        g2.fillRoundRect(b.x, b.y, b.width, b.height, 18, 18);

        g2.setColor(new Color(255, 255, 255, 140));

        g2.setStroke(new BasicStroke(2f));

        g2.drawRoundRect(b.x, b.y, b.width, b.height, 18, 18);

        // the X itself
        int pad = 16;

        g2.setColor(Color.WHITE);

        g2.setStroke(new BasicStroke(
                4f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.drawLine(
                b.x + pad,
                b.y + pad,
                b.x + b.width - pad,
                b.y + b.height - pad
        );

        g2.drawLine(
                b.x + b.width - pad,
                b.y + pad,
                b.x + pad,
                b.y + b.height - pad
        );

        g2.setStroke(new BasicStroke(1f));
    }

    // ==============
    // exit confirm popup
    // ==============

    private void drawExitPopup(Graphics2D g2) {

        if (!exitPopupVisible) {
            return;
        }

        // dim the screen
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);

        // popup box
        int px = popupBounds.x;
        int py = popupBounds.y;
        int pw = popupBounds.width;
        int ph = popupBounds.height;

        g2.setColor(new Color(0, 0, 0, 240));
        g2.fillRoundRect(px, py, pw, ph, 30, 30);

        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(px, py, pw, ph, 30, 30);
        g2.setStroke(new BasicStroke(1f));

        // title
        g2.setFont(titleFont(Font.BOLD, 30f));
        g2.setColor(Color.RED);
        drawCenteredText(g2, "EXIT GAME", 225);

        // question
        g2.setFont(uiFont(Font.BOLD, 22f));
        g2.setColor(Color.WHITE);
        drawCenteredText(g2, "Do you want to exit?", 275);

        // small note
        g2.setFont(uiFont(Font.PLAIN, 17f));
        g2.setColor(new Color(210, 210, 210));
        drawCenteredText(g2, "You will go back to the main menu.", 308);

        // yes / no
        drawGameButton(g2, yesButtonBounds, "YES",
                new Color(150, 45, 45), hoverYes, yesPressed);

        drawGameButton(g2, noButtonBounds, "NO",
                new Color(40, 110, 55), hoverNo, noPressed);
    }

    // game-style button (same look as level 1): shadow, rounded fill, light outline.
    // hover = brighter, pressed = darker and pushed down
    private void drawGameButton(Graphics2D g2, Rectangle b, String text,
                                Color baseColor, boolean hover,
                                boolean pressed) {

        int width = b.width;
        int height = b.height;

        // shadow
        if (!pressed) {

            g2.setColor(new Color(0, 0, 0, 100));

            g2.fillRoundRect(b.x + 2, b.y + 4,
                    width - 4, height - 6, 16, 16);
        }

        // color
        Color buttonColor = baseColor;

        if (pressed) {

            buttonColor = baseColor.darker().darker();

        } else if (hover) {

            buttonColor = baseColor.brighter();
        }

        int offset = pressed ? 3 : 0;

        g2.setColor(buttonColor);

        g2.fillRoundRect(b.x + 2, b.y + 2 + offset,
                width - 4, height - 7, 16, 16);

        // outline
        g2.setStroke(new BasicStroke(2.5f));

        g2.setColor(new Color(190, 230, 175));

        g2.drawRoundRect(b.x + 2, b.y + 2 + offset,
                width - 4, height - 7, 16, 16);

        g2.setStroke(new BasicStroke(1f));

        // text, centered in the button
        g2.setFont(titleFont(Font.BOLD, 23f));

        g2.setColor(Color.WHITE);

        FontMetrics fm = g2.getFontMetrics();

        int textX = b.x + (width - fm.stringWidth(text)) / 2;

        int centerY = b.y + 2 + offset + (height - 7) / 2;

        int textY = centerY + (fm.getAscent() - fm.getDescent()) / 2;

        g2.drawString(text, textX, textY);
    }

    // ==============
    // loading screen
    // ==============

    private void drawLoadingScreen(Graphics2D g2) {

        int cx = GAME_WIDTH / 2;
        int cy = GAME_HEIGHT / 2 - 30;
        int r = 38;

        g2.setStroke(new BasicStroke(
                8f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setColor(new Color(255, 255, 255, 60));

        g2.drawOval(cx - r, cy - r, r * 2, r * 2);

        // spinning arc
        g2.setColor(new Color(46, 160, 67));

        g2.drawArc(cx - r, cy - r, r * 2, r * 2,
                -(loadingTick * 18) % 360, 100);

        g2.setStroke(new BasicStroke(1f));

        g2.setColor(Color.WHITE);

        g2.setFont(titleFont(Font.BOLD, 30f));

        FontMetrics fm = g2.getFontMetrics();

        // animated dots
        int dotCount = (loadingTick / 5) % 4;

        String dots = "...".substring(0, dotCount);

        int textX = cx - fm.stringWidth("LOADING...") / 2;

        g2.drawString("LOADING" + dots, textX, cy + r + 55);

        g2.setFont(uiFont(Font.PLAIN, 20f));

        drawCenteredText(
                g2,
                "Preparing the waste sorting area",
                cy + r + 90
        );
    }

    // ==============
    // ready 3 2 1 go overlay
    // ==============

    private void drawCountdownOverlay(Graphics2D g2) {

        // light dark layer so the colors stand out
        g2.setColor(new Color(0, 0, 0, 90));

        g2.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);

        Color outline = new Color(25, 25, 25);

        String text = readySteps[readyStep];

        if (text.equals("GO!")) {

            // GO! is green
            g2.setFont(titleFont(Font.BOLD, 130f));

            drawOutlinedCentered(g2, "GO!", GAME_WIDTH / 2, 330,
                    new Color(90, 230, 100), outline, 12f);

            return;
        }

        // number "pops": starts bigger then shrinks a bit
        double fraction = 1.0 - (double) readyElapsed / READY_STEP_MS;

        float size = (float) (120 + 36 * fraction);

        // 3 red, 2 orange, 1 yellow (same as level 1)
        Color fill;

        if (text.equals("3")) {

            fill = new Color(240, 70, 70);

        } else if (text.equals("2")) {

            fill = new Color(255, 165, 30);

        } else {

            fill = new Color(255, 225, 60);
        }

        g2.setFont(uiFont(Font.BOLD, 36f));

        drawOutlinedCentered(g2, "GET READY", GAME_WIDTH / 2, 205,
                Color.WHITE, outline, 7f);

        g2.setFont(titleFont(Font.BOLD, size));

        drawOutlinedCentered(g2, text, GAME_WIDTH / 2, 330,
                fill, outline, 12f);
    }

    // big colored text with a dark outline, centered
    private void drawOutlinedCentered(Graphics2D g2, String text,
                                      int centerX, int baselineY,
                                      Color fill, Color outline,
                                      float outlineWidth) {

        FontMetrics fm = g2.getFontMetrics();

        int x = centerX - fm.stringWidth(text) / 2;

        java.awt.font.GlyphVector glyphs = g2.getFont().createGlyphVector(
                g2.getFontRenderContext(),
                text
        );

        Shape shape = glyphs.getOutline(x, baselineY);

        g2.setStroke(new BasicStroke(
                outlineWidth,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g2.setColor(outline);

        g2.draw(shape);

        g2.setColor(fill);

        g2.fill(shape);

        g2.setStroke(new BasicStroke(1f));
    }
}