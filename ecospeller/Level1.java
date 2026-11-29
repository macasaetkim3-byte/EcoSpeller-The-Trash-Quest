package ecospeller;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Level1 extends JPanel {

    // ==============
    // game settings
    // ==============

    private static final int GAME_WIDTH = 1000;
    private static final int GAME_HEIGHT = 600;

    private static final int GROUND_Y = 400;
    private static final int FLOOR_Y = 500;

    // card name of the main menu screen
    private static final String MENU_SCREEN = "MENU";

    // player size
    private static final int PLAYER_WIDTH = 160;
    private static final int PLAYER_HEIGHT = 210;

    // run speed
    private static final int PLAYER_SPEED = 6;

    // run animation: swaps frame every 10 steps (~0.17s), full cycle is ~0.67s
    private static final int RUN_FRAME_DELAY = 10;

    // hurt pose shows while hitCooldown is above this (it starts at 120)
    private static final int HURT_POSE_UNTIL = 70;

    // big chasing monster size
    private static final int MONSTER_WIDTH = 260;
    private static final int MONSTER_HEIGHT = 300;

    // monster starts slow-ish then speeds up over time
    private static final double MONSTER_START_SPEED = 3.2;
    private static final double MONSTER_MAX_SPEED = 6.0;   // same as the player
    private static final int MONSTER_RAMP_SECONDS = 40;

    // small delay after GO! before the monster starts moving
    private static final int MONSTER_START_DELAY_SECONDS = 1;

    // while the player is blinking after a hit, monster can't get closer than this
    private static final int MONSTER_SAFE_GAP = 260;

    // idle monster (the obstacle) size
    private static final int OBSTACLE_WIDTH = 90;
    private static final int OBSTACLE_HEIGHT = 105;

    private static final int TRASH_SIZE = 75;

    // min distance between a trash and an obstacle
    private static final int CLEAR_GAP = 180;

    private static final int POINTS_PER_GARBAGE = 5;

    // question pops up every 3 garbage
    private static final int GARBAGE_PER_QUESTION = 3;

    // ==============
    // countdown (3, 2, 1, go)
    // ==============

    private static final int COUNTDOWN_STEPS = 180;   // 3 sec
    private static final int GO_STEPS = 30;           // how long "GO!" stays

    private int countdownSteps = COUNTDOWN_STEPS;
    private int goSteps = 0;

    // ==============
    // short pauses
    // so the player can actually see what happened
    // ==============

    // pause after the 3rd garbage (so the +5 shows) before the question, ~0.6s
    private static final int COLLECT_PAUSE_STEPS = 36;

    // after the last heart is lost, show the hurt pose first, ~1.25s
    private static final int HURT_REACTION_STEPS = 75;

    private int collectPauseSteps = 0;
    private int hurtReactionSteps = 0;

    // ==============
    // game loop timing
    // fixed 60 steps/sec 
    // ==============

    private static final long STEP_NANOS = 1_000_000_000L / 60L;

    private long lastTickNanos = 0;
    private long accumulator = 0;

    // ==============
    // fonts
    // Oxanium = titles / score / buttons
    // Rajdhani = instructions / definitions / hints
    // ==============

    private static final String TITLE_FONT = "Oxanium";
    private static final String UI_FONT = "Rajdhani";

    private final java.util.HashMap<String, Font> fontCache =
            new java.util.HashMap<>();

    // ==============
    // camera
    // ==============

    private long cameraX = 0;

    // ==============
    // player
    // ==============

    private long playerX = 350;

    private int playerY = GROUND_Y;

    private int playerSpeed = PLAYER_SPEED;

    private int jumpVelocity = 0;

    private final int gravity = 1;

    // tweak this for higher / lower jump
    private final int jumpPower = -23;

    private boolean jumping = false;
    private boolean movingRight = false;

    // used for the run animation
    private int runTick = 0;

    // ==============
    // chasing monster
    // ==============

    private double monsterX = -150;

    // keeps moving even if the player stops
    private double monsterSpeed = MONSTER_START_SPEED;

    // frames played so far (popups don't count)
    private int gameFrames = 0;

    // ==============
    // spawning
    // ==============

    private long nextObstacleSpawn = 0;

    private long nextTrashSpawn = 0;

    // ==============
    // game state
    // ==============

    private int lives = 3;

    private int garbageCollected = 0;

    private int hitCooldown = 0;

    private boolean challengeActive = false;

    private boolean gameFinished = false;

    // guide popup after losing all lives (before level 2)
    private boolean guideActive = false;

    private final Rectangle nextButton = new Rectangle(400, 470, 200, 50);

    // next button hover / pressed look
    private boolean nextHover = false;
    private boolean nextPressed = false;

    // ==============
    // loading screen
    // images load in the background so the game doesn't freeze
    // ==============

    private boolean loading = false;
    private int loadingTick = 0;

    // ==============
    // exit button + confirm popup
    // ==============

    private boolean exitConfirmActive = false;

    // X button, top right
    private final Rectangle exitButton =
            new Rectangle(GAME_WIDTH - 70, 25, 50, 50);

    // yes / no inside the confirm popup
    private final Rectangle yesButton = new Rectangle(295, 345, 190, 50);
    private final Rectangle noButton = new Rectangle(515, 345, 190, 50);

    private boolean exitHover = false;
    private boolean exitPressed = false;
    private boolean yesHover = false;
    private boolean yesPressed = false;
    private boolean noHover = false;
    private boolean noPressed = false;

    // ==============
    // character powers
    // char 1 Seraphine = Green Cyclone (speed), char 2 Jayce = Eco Magnet,
    // char 3 Aurelia = Word Wisdom (free spelling answer, used inside the
    // spelling popup with the icon or the E key, see SpellingChallenge)
    // ==============

    // how many times the power can be used per game
    private static final int POWER_USES = 3;

    // how long cyclone / magnet stay on, 300 steps = 5 sec
    private static final int POWER_STEPS = 300;

    // cyclone: run speed while it's on (normal is PLAYER_SPEED)
    private static final int CYCLONE_SPEED = 10;

    // magnet: how far it reaches (px) and how fast garbage slides in (px per step)
    private static final int MAGNET_RANGE = 450;
    private static final int MAGNET_PULL = 14;

    // power icon size inside the round button
    private static final int POWER_ICON_SIZE = 64;

    private int powerUses = POWER_USES;

    // steps left while a power is on, 0 = off
    private int powerStepsLeft = 0;

    // round icon button, bottom left
    private final Rectangle powerButton = new Rectangle(28, 478, 78, 78);

    private boolean powerHover = false;
    private boolean powerPressed = false;

    // icon of the selected character's power
    private static BufferedImage powerImage;

    // ==============
    // shared images
    // loaded once and reused, so play again starts instantly
    // ==============

    private static final String[] binFiles = {
        "biodegradable.png",
        "non_biodegradable.png",
        "recyclable.png"
    };

    private static final String[] trashNames = {
        // biodegradable
        "banana_peel.png",
        "apple_core.png",
        "food_waste.png",
        "orange_peel.png",
        "mango_seed.png",
        "mango_peel.png",
        "watermelon_rind.png",
        "pineapple_peel.png",
        "corn_husk.png",
        "corn_cob.png",
        "eggshells.png",
        "fish_bones.png",
        "chicken_bones.png",
        "potato_peel.png",
        "carrot_peel.png",
        "onion_peel.png",
        "cabbage_leaves.png",
        "lettuce_waste.png",
        "coconut_shell.png",
        "coconut_husk.png",

        // recyclable
        "bottle.png",
        "can.png",
        "glass.png",
        "carton.png",
        "newspaper.png",
        "paper.png",
        "cardboard_box.png",
        "magazine.png",
        "office_paper.png",
        "paper_bag.png",
        "egg_carton.png",
        "cereal_box.png",
        "milk_carton.png",
        "juice_carton.png",
        "plastic_container.png",
        "plastic_jar.png",
        "detergent_bottle.png",
        "shampoo_bottle.png",
        "water_jug.png",
        "soda_bottle.png",

        // non-biodegradable
        "plastic_bag.png",
        "styrofoam_cup.png",
        "styrofoam_container.png",
        "plastic_straw.png",
        "plastic_spoon.png",
        "plastic_fork.png",
        "plastic_knife.png",
        "candy_wrapper.png",
        "snack_wrapper.png",
        "chip_bag.png",
        "cigarette_butt.png",
        "rubber_tire.png",
        "rubber_gloves.png",
        "old_sponge.png",
        "disposable_diaper.png",
        "broken_mirror.png",
        "toothbrush.png",
        "broken_toy.png",
        "plastic_hanger.png",
        "marker_pen.png"
    };

    private static final ConcurrentHashMap<String, BufferedImage> trashCache =
            new ConcurrentHashMap<>();

    private static BufferedImage background;
    private static BufferedImage monsterImage;
    private static BufferedImage obstacleImage;
    private static BufferedImage heartImage;

    private static final BufferedImage[] binImages = new BufferedImage[3];

    // player poses (depends on the selected character)
    private static final BufferedImage[] runImages = new BufferedImage[4];
    private static BufferedImage idleImage;
    private static BufferedImage jumpImage;
    private static BufferedImage hurtImage;

    private static volatile boolean commonReady = false;
    private static volatile int loadedCharacter = -1;

    private static final AtomicInteger loadDone = new AtomicInteger(0);
    private static volatile int loadTotal = 1;

    // ==============
    // garbage bag
    // every garbage shows once in random order, then reshuffles
    // ==============

    private final ArrayList<String> trashBag = new ArrayList<>();

    private String lastTrashName = "";

    // ==============
    // spelling questions
    // (SpellingChallenge.java) new Level1 = new shuffle
    // ==============

    private final SpellingChallenge spellingChallenge =
            new SpellingChallenge();

    // ==============
    // game objects
    // ==============

    private final ArrayList<TrashItem> trashItems =
            new ArrayList<>();

    private final ArrayList<ObstacleMonster> obstacles =
            new ArrayList<>();

    private final ArrayList<FloatingText> floatingTexts =
            new ArrayList<>();

    private final Random random = new Random();

    private final Timer gameTimer;

    // ==============
    // constructor
    // ==============

    public Level1() {

        setPreferredSize(new Dimension(
                Main.SCREEN_WIDTH,
                Main.SCREEN_HEIGHT
        ));

        setFocusable(true);

        setupControls();

        setupMouse();

        // sounds load in the background
        SoundEffects.preload();

        // timer ticks every 5 ms, but the real logic runs at 60 steps/sec (see updateGame)
        gameTimer = new Timer(5, e -> updateGame());

        // fresh shuffled start
        initGame();

        // only loads the images the first time
        startLoadingIfNeeded();

        gameTimer.start();
    }

    // ==============
    // preload
    // call Level1.preload() once when the game opens (like in Main)
    // so images are ready when PLAY is pressed
    // ==============

    public static void preload() {

        Thread thread = new Thread(Level1::loadCommonAssets, "level1-preload");

        thread.setDaemon(true);

        thread.start();
    }

    // ==============
    // font helpers
    // same font names as CharacterSelection, cached so we don't
    // make a new Font every frame
    // ==============

    private Font cachedFont(String name, int style, float size) {

        String key = name + "|" + style + "|" + Math.round(size);

        Font font = fontCache.get(key);

        if (font == null) {

            font = new Font(name, style, Math.round(size));

            fontCache.put(key, font);
        }

        return font;
    }

    private Font titleFont(int style, float size) {
        return cachedFont(TITLE_FONT, style, size);
    }

    private Font uiFont(int style, float size) {
        return cachedFont(UI_FONT, style, size);
    }

    // ==============
    // start / restart
    // ==============

    private void initGame() {

        // reset everything first, otherwise the old score
        // stayed (like "SCORE: 40" on a new run)
        resetGameData();

        cameraX = 0;

        playerX = 350;
        playerY = GROUND_Y;

        jumping = false;
        jumpVelocity = 0;
        movingRight = false;
        runTick = 0;

        monsterX = -150;
        monsterSpeed = MONSTER_START_SPEED;
        gameFrames = 0;

        lives = 3;
        garbageCollected = 0;
        hitCooldown = 0;

        collectPauseSteps = 0;
        hurtReactionSteps = 0;

        challengeActive = false;
        gameFinished = false;
        guideActive = false;
        nextHover = false;
        nextPressed = false;

        exitConfirmActive = false;
        exitHover = false;
        exitPressed = false;
        yesHover = false;
        yesPressed = false;
        noHover = false;
        noPressed = false;

        countdownSteps = COUNTDOWN_STEPS;
        goSteps = 0;

        lastTickNanos = 0;
        accumulator = 0;

        trashItems.clear();
        obstacles.clear();
        floatingTexts.clear();

        // reshuffle garbage
        trashBag.clear();
        lastTrashName = "";

        // reshuffle questions
        spellingChallenge.reset();

        // powers back to full
        resetPower();

        nextTrashSpawn = playerX + 600;
        nextObstacleSpawn = playerX + 900;

        spawnAhead();
    }

    // use this if play again reuses the same Level1 object
    public void resetGame() {

        initGame();

        startLoadingIfNeeded();

        if (!gameTimer.isRunning()) {
            gameTimer.start();
        }

        requestFocusInWindow();

        repaint();
    }

    // ==============
    // loading (background)
    // ==============

    private static int normalizedCharacter() {

        int character = GameData.selectedCharacter;

        if (character < 1 || character > 3) {
            character = 1;
        }

        return character;
    }

    private static boolean isReady(int character) {
        return commonReady && loadedCharacter == character;
    }

    private void startLoadingIfNeeded() {

        final int character = normalizedCharacter();

        if (isReady(character)) {

            loading = false;

            // already loaded, start the level 1 music
            MusicPlayer.play(MusicPlayer.Track.GAME);

            return;
        }

        loading = true;

        loadingTick = 0;

        Thread loader = new Thread(() -> {

            try {

                loadAssets(character);

            } catch (Throwable t) {

                t.printStackTrace();
            }

            // back to the swing thread, start the game
            SwingUtilities.invokeLater(() -> {

                loading = false;

                // loading done, music time (only if still on this screen)
                if (isShowing()) {
                    MusicPlayer.play(MusicPlayer.Track.GAME);
                }

                lastTickNanos = 0;

                requestFocusInWindow();

                repaint();
            });

        }, "level1-loader");

        loader.setDaemon(true);

        loader.start();
    }

    private static synchronized void loadAssets(int character) {

        long start = System.currentTimeMillis();

        loadDone.set(0);

        // +7 common images, +7 player poses (for the loading bar)
        loadTotal = (commonReady ? 0 : trashNames.length + 7) + 7;

        loadCommonAssets();

        loadPlayerImages(character);

        System.out.println(
                "LEVEL 1 images ready in "
                + (System.currentTimeMillis() - start) + " ms"
        );
    }

    // loads everything that doesn't depend on the character,
    // runs in parallel to save time
    private static synchronized void loadCommonAssets() {

        if (commonReady) {
            return;
        }

        ArrayList<Runnable> tasks = new ArrayList<>();

        tasks.add(() -> {

            // resize the background once
            background = scaleExact(
                    loadImage("forest_level1.png"),
                    GAME_WIDTH,
                    GAME_HEIGHT
            );

            loadDone.incrementAndGet();
        });

        tasks.add(() -> {

            // big chasing monster
            monsterImage = scaleToFit(
                    trimTransparent(loadImage("monster_chase.png")),
                    MONSTER_WIDTH,
                    MONSTER_HEIGHT
            );

            loadDone.incrementAndGet();
        });

        tasks.add(() -> {

            // idle monster on the floor (trimmed so it looks bigger)
            obstacleImage = scaleToFit(
                    trimTransparent(loadImage("monster_Idle.png")),
                    OBSTACLE_WIDTH,
                    OBSTACLE_HEIGHT
            );

            loadDone.incrementAndGet();
        });

        tasks.add(() -> {

            heartImage = scaleToFit(loadImage("heart.png"), 30, 30);

            loadDone.incrementAndGet();
        });

        for (int i = 0; i < binFiles.length; i++) {

            final int index = i;

            tasks.add(() -> {

                binImages[index] = scaleToFit(
                        trimTransparent(loadImage(binFiles[index])),
                        120,
                        105
                );

                loadDone.incrementAndGet();
            });
        }

        for (String name : trashNames) {

            tasks.add(() -> {

                getTrashImage(name);

                loadDone.incrementAndGet();
            });
        }

        tasks.parallelStream().forEach(Runnable::run);

        commonReady = true;
    }

    // ==============
    // player poses
    // files: char1_idle.png, char1_run1.png to char1_run4.png,
    // char1_jump.png, char1_hurt.png (same for char2_ and char3_)
    // ==============

    private static synchronized void loadPlayerImages(int character) {

        String prefix = "char" + character + "_";

        // order matters: run1-4, idle, jump, hurt
        final String[] files = {
            prefix + "run1.png",
            prefix + "run2.png",
            prefix + "run3.png",
            prefix + "run4.png",
            prefix + "idle.png",
            prefix + "jump.png",
            prefix + "hurt.png"
        };

        final BufferedImage[] raw = new BufferedImage[files.length];

        IntStream.range(0, files.length).parallel().forEach(i -> {

            raw[i] = loadImage(files[i]);

            loadDone.incrementAndGet();
        });

        BufferedImage ref = null;
        boolean sameSize = true;

        for (int i = 0; i < files.length; i++) {

            if (raw[i] == null) {
                continue;
            }

            if (ref == null) {

                ref = raw[i];

            } else if (raw[i].getWidth() != ref.getWidth()
                    || raw[i].getHeight() != ref.getHeight()) {

                sameSize = false;
            }
        }

        // if all poses have the same canvas size, crop them all with the
        // same rectangle so the character doesn't jump or resize between poses
        Rectangle union = null;

        if (sameSize) {

            for (BufferedImage img : raw) {

                if (img == null) {
                    continue;
                }

                Rectangle r = getOpaqueBounds(img);

                union = (union == null) ? r : union.union(r);
            }

        } else {

            System.out.println(
                    "WARNING: player images have different canvas sizes. "
                    + "Make all poses the same size so the animation is smooth."
            );
        }

        BufferedImage[] poses = new BufferedImage[files.length];

        for (int i = 0; i < files.length; i++) {

            if (raw[i] == null) {

                System.out.println("PLAYER IMAGE MISSING: " + files[i]);

                continue;
            }

            if (sameSize && union != null) {

                poses[i] = raw[i].getSubimage(
                        union.x,
                        union.y,
                        union.width,
                        union.height
                );

            } else {

                poses[i] = trimTransparent(raw[i]);
            }

            // resize once to the draw size
            poses[i] = scaleToFit(poses[i], PLAYER_WIDTH, PLAYER_HEIGHT);
        }

        runImages[0] = poses[0];
        runImages[1] = poses[1];
        runImages[2] = poses[2];
        runImages[3] = poses[3];

        idleImage = poses[4];
        jumpImage = poses[5];
        hurtImage = poses[6];

        // fallbacks so the player is never invisible
        if (idleImage == null) {
            idleImage = runImages[0];
        }

        if (idleImage == null) {

            idleImage = scaleToFit(
                    trimTransparent(loadImage("char1_idle.png")),
                    PLAYER_WIDTH,
                    PLAYER_HEIGHT
            );
        }

        // power icon for this character (green cyclone / eco magnet / word wisdom)
        String[] powerFiles = {
            "green_cyclone.png",
            "eco_magnet.png",
            "word_wisdom.png"
        };

        powerImage = scaleToFit(
                trimTransparent(loadImage(powerFiles[character - 1])),
                POWER_ICON_SIZE,
                POWER_ICON_SIZE
        );

        loadedCharacter = character;
    }

    // any player image that exists, so the character never disappears
    private static BufferedImage anyPlayerImage() {

        if (idleImage != null) {
            return idleImage;
        }

        for (BufferedImage image : runImages) {

            if (image != null) {
                return image;
            }
        }

        if (jumpImage != null) {
            return jumpImage;
        }

        return hurtImage;
    }

    // ==============
    // pick the player image
    // priority: hurt > jump > run > idle
    // ==============

    private BufferedImage getCurrentPlayerImage() {

        // last heart just lost
        if (hurtReactionSteps > 0 && hurtImage != null) {
            return hurtImage;
        }

        // just got hit
        if (hitCooldown > HURT_POSE_UNTIL && hurtImage != null) {
            return hurtImage;
        }

        // in the air
        if (jumping && jumpImage != null) {
            return jumpImage;
        }

        // running, loops run 1 to 4
        if (movingRight && countdownSteps == 0) {

            int frame = (runTick / RUN_FRAME_DELAY) % runImages.length;

            if (runImages[frame] != null) {
                return runImages[frame];
            }
        }

        // standing still (or whatever image exists)
        return anyPlayerImage();
    }

    // ==============
    // image loader
    // ==============

    private static BufferedImage loadImage(String fileName) {

        try {

            String path = "/images/" + fileName;

            java.net.URL url = Level1.class.getResource(path);

            if (url == null) {

                System.out.println("IMAGE NOT FOUND: " + path);

                return null;
            }

            BufferedImage image = ImageIO.read(url);

            if (image == null) {

                System.out.println("INVALID IMAGE: " + path);

                return null;
            }

            return image;

        } catch (IOException e) {

            System.out.println("ERROR LOADING IMAGE: " + fileName);

            e.printStackTrace();

            return null;
        }
    }

    // ==============
    // trim transparent padding
    // sprites fill their box, so they look bigger
    // ==============

    private static Rectangle getOpaqueBounds(BufferedImage img) {

        int width = img.getWidth();
        int height = img.getHeight();

        int minX = width;
        int minY = height;
        int maxX = -1;
        int maxY = -1;

        int[] row = new int[width];

        for (int y = 0; y < height; y++) {

            // read a whole row at once, way faster than pixel by pixel
            img.getRGB(0, y, width, 1, row, 0, width);

            for (int x = 0; x < width; x++) {

                int alpha = (row[x] >> 24) & 0xFF;

                if (alpha > 20) {

                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }

        // fully transparent image, just return the whole thing
        if (maxX < 0) {

            return new Rectangle(
                    0,
                    0,
                    width,
                    height
            );
        }

        return new Rectangle(
                minX,
                minY,
                maxX - minX + 1,
                maxY - minY + 1
        );
    }

    private static BufferedImage trimTransparent(BufferedImage img) {

        if (img == null) {
            return null;
        }

        Rectangle r = getOpaqueBounds(img);

        return img.getSubimage(r.x, r.y, r.width, r.height);
    }

    // ==============
    // resizing (done once, keeps quality)
    // ==============

    // fits the image inside boxW x boxH, keeps the ratio
    private static BufferedImage scaleToFit(BufferedImage src, int boxW, int boxH) {

        if (src == null) {
            return null;
        }

        double ratio = (double) src.getWidth() / src.getHeight();

        int w;
        int h;

        if (ratio > (double) boxW / boxH) {

            w = boxW;

            h = Math.max(1, (int) (boxW / ratio));

        } else {

            h = boxH;

            w = Math.max(1, (int) (boxH * ratio));
        }

        return scaleExact(src, w, h);
    }

    // resizes to exactly w x h
    // big images shrink in halves so they stay smooth
    private static BufferedImage scaleExact(BufferedImage src, int w, int h) {

        if (src == null) {
            return null;
        }

        w = Math.max(1, w);
        h = Math.max(1, h);

        int type = (src.getTransparency() == Transparency.OPAQUE)
                ? BufferedImage.TYPE_INT_RGB
                : BufferedImage.TYPE_INT_ARGB;

        BufferedImage current = src;

        int cw = src.getWidth();
        int ch = src.getHeight();

        while (cw > w * 2 || ch > h * 2) {

            cw = Math.max(w, cw / 2);
            ch = Math.max(h, ch / 2);

            current = resizeOnce(current, cw, ch, type);
        }

        if (cw != w || ch != h || current == src) {

            current = resizeOnce(current, w, h, type);
        }

        return current;
    }

    private static BufferedImage resizeOnce(BufferedImage src, int w, int h, int type) {

        BufferedImage out = new BufferedImage(w, h, type);

        Graphics2D g = out.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        g.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        g.drawImage(src, 0, 0, w, h, null);

        g.dispose();

        return out;
    }

    // trimmed + resized trash image, loads it if it's not cached yet
    private static BufferedImage getTrashImage(String fileName) {

        BufferedImage cached = trashCache.get(fileName);

        if (cached != null) {
            return cached;
        }

        BufferedImage result = scaleToFit(
                trimTransparent(loadImage(fileName)),
                TRASH_SIZE,
                TRASH_SIZE
        );

        if (result != null) {
            trashCache.put(fileName, result);
        }

        return result;
    }

    // ==============
    // next garbage name
    // shuffled, never runs out
    // ==============

    private String nextTrashName() {

        if (trashBag.isEmpty()) {

            for (String name : trashNames) {
                trashBag.add(name);
            }

            Collections.shuffle(trashBag);

            // don't repeat the same garbage right after a reshuffle
            int last = trashBag.size() - 1;

            if (trashBag.size() > 1
                    && trashBag.get(last).equals(lastTrashName)) {

                Collections.swap(trashBag, last, 0);
            }
        }

        String name = trashBag.remove(trashBag.size() - 1);

        lastTrashName = name;

        return name;
    }

    // ==============
    // spawning
    // spawns by distance, so new stuff keeps coming
    // even if the player skips a garbage
    // ==============

    private void spawnAhead() {

        long limit = playerX + GAME_WIDTH + 400;

        while (nextObstacleSpawn <= limit) {
            spawnObstacle();
        }

        while (nextTrashSpawn <= limit) {
            spawnTrash();
        }
    }

    // ==============
    // no overlap between garbage and obstacles
    // ==============

    private long findClearX(long x) {

        boolean moved = true;

        // guard so it can't loop forever
        int guard = 0;

        while (moved && guard < 10) {

            moved = false;

            guard++;

            for (ObstacleMonster o : obstacles) {

                if (Math.abs(o.x - x) < CLEAR_GAP) {

                    x = o.x + CLEAR_GAP;

                    moved = true;
                }
            }

            for (TrashItem t : trashItems) {

                if (Math.abs(t.x - x) < CLEAR_GAP) {

                    x = t.x + CLEAR_GAP;

                    moved = true;
                }
            }
        }

        return x;
    }

    // ==============
    // spawn garbage
    // ==============

    private void spawnTrash() {

        long x = findClearX(nextTrashSpawn);

        String fileName = nextTrashName();

        trashItems.add(
                new TrashItem(
                        x,
                        FLOOR_Y - TRASH_SIZE,
                        fileName
                )
        );

        // random gap before the next one
        nextTrashSpawn = x + 420 + random.nextInt(300);
    }

    // ==============
    // spawn idle monster obstacle
    // ==============

    private void spawnObstacle() {

        long x = findClearX(nextObstacleSpawn);

        obstacles.add(
                new ObstacleMonster(
                        x,
                        FLOOR_Y - OBSTACLE_HEIGHT
                )
        );

        nextObstacleSpawn = x + 650 + random.nextInt(350);
    }

    // ==============
    // controls
    // ==============

    private void setupControls() {

        InputMap inputMap = getInputMap(
                WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actionMap = getActionMap();

        // right arrow
        inputMap.put(
                KeyStroke.getKeyStroke("RIGHT"),
                "rightPressed"
        );

        inputMap.put(
                KeyStroke.getKeyStroke("released RIGHT"),
                "rightReleased"
        );

        // space = jump
        inputMap.put(
                KeyStroke.getKeyStroke("SPACE"),
                "jump"
        );

        // enter = NEXT on the guide popup
        inputMap.put(
                KeyStroke.getKeyStroke("ENTER"),
                "next"
        );

        // esc opens / closes the exit confirm
        inputMap.put(
                KeyStroke.getKeyStroke("ESCAPE"),
                "escape"
        );

        // e = use the character power (cyclone / magnet)
        inputMap.put(
                KeyStroke.getKeyStroke("E"),
                "power"
        );

        actionMap.put("rightPressed", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                movingRight = true;
            }
        });

        actionMap.put("rightReleased", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                movingRight = false;
            }
        });

        actionMap.put("jump", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                jump();
            }
        });

        actionMap.put("power", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                activatePower();
            }
        });

        actionMap.put("next", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                // enter does nothing while the exit popup is open
                if (guideActive && !exitConfirmActive) {
                    goToLevel2();
                }
            }
        });

        actionMap.put("escape", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (exitConfirmActive) {

                    closeExitConfirm();

                } else if (canShowExitButton()) {

                    openExitConfirm();
                }
            }
        });
    }

    // ==============
    // mouse (next, X, yes / no)
    // ==============

    // converts mouse position to game coords (window can be resized)
    private int toGameX(MouseEvent e) {
        return (int) (e.getX() * GAME_WIDTH / (double) getWidth());
    }

    private int toGameY(MouseEvent e) {
        return (int) (e.getY() * GAME_HEIGHT / (double) getHeight());
    }

    // X shows on the loading screen, during the game, and stays on the
    // guide popup. Only hidden on the game over path (no garbage collected)
    private boolean canShowExitButton() {
        return guideActive || !gameFinished;
    }

    private void setupMouse() {

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                int mx = toGameX(e);
                int my = toGameY(e);

                // exit popup is open
                if (exitConfirmActive) {

                    yesPressed = yesButton.contains(mx, my);

                    noPressed = !yesPressed && noButton.contains(mx, my);

                    repaint();

                    return;
                }

                // guide popup: next or X
                if (guideActive) {

                    if (nextButton.contains(mx, my)) {

                        nextPressed = true;

                        repaint();

                    } else if (exitButton.contains(mx, my)) {

                        exitPressed = true;

                        repaint();
                    }

                    return;
                }

                // power button
                if (powerClickable() && powerButton.contains(mx, my)) {

                    powerPressed = true;

                    repaint();

                    return;
                }

                // X button
                if (canShowExitButton() && exitButton.contains(mx, my)) {

                    exitPressed = true;

                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {

                int mx = toGameX(e);
                int my = toGameY(e);

                // yes / no
                if (exitConfirmActive) {

                    boolean yes = yesPressed && yesButton.contains(mx, my);

                    boolean no = noPressed && noButton.contains(mx, my);

                    yesPressed = false;
                    noPressed = false;

                    if (yes) {

                        confirmExit();

                    } else if (no) {

                        closeExitConfirm();

                    } else {

                        repaint();
                    }

                    return;
                }

                // guide popup: next or X
                if (guideActive) {

                    if (nextPressed) {

                        nextPressed = false;

                        if (nextButton.contains(mx, my)) {

                            goToLevel2();

                        } else {

                            repaint();
                        }

                        return;
                    }

                    if (exitPressed) {

                        exitPressed = false;

                        if (exitButton.contains(mx, my)) {

                            openExitConfirm();

                        } else {

                            repaint();
                        }
                    }

                    return;
                }

                // power button
                if (powerPressed) {

                    powerPressed = false;

                    if (powerButton.contains(mx, my)) {
                        activatePower();
                    }

                    repaint();

                    return;
                }

                // X button
                if (exitPressed) {

                    exitPressed = false;

                    if (canShowExitButton() && exitButton.contains(mx, my)) {

                        openExitConfirm();

                    } else {

                        repaint();
                    }
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                boolean changed = nextHover || nextPressed
                        || exitHover || exitPressed
                        || yesHover || yesPressed
                        || noHover || noPressed
                        || powerHover || powerPressed;

                nextHover = false;
                nextPressed = false;
                exitHover = false;
                exitPressed = false;
                yesHover = false;
                yesPressed = false;
                noHover = false;
                noPressed = false;
                powerHover = false;
                powerPressed = false;

                if (changed) {
                    repaint();
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {

            @Override
            public void mouseMoved(MouseEvent e) {

                int mx = toGameX(e);
                int my = toGameY(e);

                boolean overNext = guideActive
                        && !exitConfirmActive
                        && nextButton.contains(mx, my);

                boolean overExit = !exitConfirmActive
                        && canShowExitButton()
                        && exitButton.contains(mx, my);

                boolean overYes = exitConfirmActive
                        && yesButton.contains(mx, my);

                boolean overNo = exitConfirmActive
                        && noButton.contains(mx, my);

                boolean overPower = powerClickable()
                        && powerButton.contains(mx, my);

                boolean overAny = overNext || overExit || overYes || overNo
                        || overPower;

                setCursor(Cursor.getPredefinedCursor(
                        overAny ? Cursor.HAND_CURSOR
                                : Cursor.DEFAULT_CURSOR));

                if (overNext != nextHover
                        || overExit != exitHover
                        || overYes != yesHover
                        || overNo != noHover
                        || overPower != powerHover) {

                    nextHover = overNext;
                    exitHover = overExit;
                    yesHover = overYes;
                    noHover = overNo;
                    powerHover = overPower;

                    repaint();
                }
            }
        });
    }

    // ==============
    // exit confirm (X button)
    // ==============

    // opens the "do you want to exit?" popup, game pauses while it's open
    private void openExitConfirm() {

        if (!canShowExitButton() || challengeActive) {
            return;
        }

        exitConfirmActive = true;

        movingRight = false;

        exitHover = false;
        exitPressed = false;
        yesHover = false;
        yesPressed = false;
        noHover = false;
        noPressed = false;
        nextHover = false;
        nextPressed = false;

        lastTickNanos = 0;
        accumulator = 0;

        repaint();
    }

    // NO = close popup, keep playing
    private void closeExitConfirm() {

        exitConfirmActive = false;

        yesHover = false;
        yesPressed = false;
        noHover = false;
        noPressed = false;

        lastTickNanos = 0;
        accumulator = 0;

        requestFocusInWindow();

        repaint();
    }

    // YES = stop the game, back to main menu
    private void confirmExit() {

        exitConfirmActive = false;

        gameTimer.stop();

        movingRight = false;

        // run is cancelled, so score starts fresh next time
        resetGameData();

        initGame();

        // back to menu music
        MusicPlayer.play(MusicPlayer.Track.MENU);

        Main.showScreen(MENU_SCREEN);
    }

    private void resetGameData() {

        GameData.score = 0;

        GameData.totalGarbageCollected = 0;

        GameData.correctSpellingAnswers = 0;

        GameData.correctlySortedGarbage = 0;

        GameData.collectedGarbage.clear();

        GameData.lives = 3;
    }

    // ==============
    // jump
    // ==============

    private void jump() {

        // can't jump during popups, pauses, loading or the countdown
        if (!jumping && !gameFinished && !challengeActive
                && !exitConfirmActive && !guideActive
                && collectPauseSteps == 0 && hurtReactionSteps == 0
                && !loading && countdownSteps == 0) {

            jumping = true;

            jumpVelocity = jumpPower;

            SoundEffects.play("jump");
        }
    }

    // ==============
    // game loop
    // timer calls this a lot, but logic only runs in fixed 1/60 sec
    // steps so the speed stays the same and movement is smooth
    // ==============

    private void updateGame() {

        // still loading, just update the bar
        if (loading) {

            lastTickNanos = 0;

            loadingTick++;

            if (loadingTick % 20 == 0) {
                repaint();
            }

            return;
        }

        // paused (popups / finished)
        if (gameFinished || challengeActive || exitConfirmActive) {

            lastTickNanos = 0;

            return;
        }

        long now = System.nanoTime();

        if (lastTickNanos == 0) {

            // first tick after start / resume
            lastTickNanos = now;

            accumulator = STEP_NANOS;

        } else {

            accumulator += now - lastTickNanos;

            lastTickNanos = now;
        }

        // don't catch up too much after a big pause
        if (accumulator > STEP_NANOS * 5) {
            accumulator = STEP_NANOS * 5;
        }

        boolean stepped = false;

        while (accumulator >= STEP_NANOS) {

            accumulator -= STEP_NANOS;

            stepGame();

            stepped = true;

            if (gameFinished || challengeActive) {
                break;
            }
        }

        if (stepped) {
            repaint();
        }
    }

    // one game step (1/60 sec)
    private void stepGame() {

        if (gameFinished || challengeActive) {
            return;
        }

        // 3rd garbage just collected: short pause so +5 is visible,
        // then the question pops up
        if (collectPauseSteps > 0) {

            collectPauseSteps--;

            updateFloatingTexts();

            if (collectPauseSteps == 0) {
                showSpellingChallenge();
            }

            return;
        }

        // last heart lost: show hurt pose first, then next popup / game over
        if (hurtReactionSteps > 0) {

            hurtReactionSteps--;

            updateFloatingTexts();

            if (hurtReactionSteps == 0) {
                endGame();
            }

            return;
        }

        // get ready countdown, nothing moves yet
        if (countdownSteps > 0) {

            // countdown sound starts with the countdown
            if (countdownSteps == COUNTDOWN_STEPS) {
                SoundEffects.play("countdown");
            }

            countdownSteps--;

            if (countdownSteps == 0) {
                goSteps = GO_STEPS;
            }

            return;
        }

        if (goSteps > 0) {
            goSteps--;
        }

        updatePower();

        updatePlayer();

        updateCamera();

        updateMonster();

        updateJump();

        updateCooldown();

        updateSpawning();

        updateFloatingTexts();

        checkMonsterCollision();

        if (gameFinished || hurtReactionSteps > 0) {
            return;
        }

        checkObstacleCollision();

        if (gameFinished || hurtReactionSteps > 0) {
            return;
        }

        checkTrashCollection();
    }

    // ==============
    // character powers
    // ==============

    // powers back to full, called from initGame()
    private void resetPower() {

        powerStepsLeft = 0;

        playerSpeed = PLAYER_SPEED;

        powerUses = POWER_USES;

        powerHover = false;
        powerPressed = false;

        // char 3: the free answers live in SpellingChallenge
        spellingChallenge.setFreeAnswers(
                normalizedCharacter() == 3 ? POWER_USES : 0
        );
    }

    // cyclone / magnet can only be used while the game is really running
    private boolean powerClickable() {

        return normalizedCharacter() != 3
                && powerUses > 0
                && powerStepsLeft == 0
                && !loading
                && !gameFinished
                && !challengeActive
                && !exitConfirmActive
                && !guideActive
                && collectPauseSteps == 0
                && hurtReactionSteps == 0
                && countdownSteps == 0;
    }

    // click on the icon or press E
    private void activatePower() {

        if (!powerClickable()) {
            return;
        }

        powerUses--;

        powerStepsLeft = POWER_STEPS;

        // char 1 = cyclone, faster run
        if (normalizedCharacter() == 1) {
            playerSpeed = CYCLONE_SPEED;
        }
    }

    // counts the power down every step, ends it when time is up
    private void updatePower() {

        if (powerStepsLeft <= 0) {
            return;
        }

        powerStepsLeft--;

        // char 2 = magnet, pulls garbage while it's on
        if (normalizedCharacter() == 2) {
            pullTrash();
        }

        if (powerStepsLeft == 0) {
            endPower();
        }
    }

    private void endPower() {

        powerStepsLeft = 0;

        playerSpeed = PLAYER_SPEED;
    }

    // magnet: garbage in range slides toward the player,
    // checkTrashCollection() picks it up like normal
    private void pullTrash() {

        long targetX = playerX + PLAYER_WIDTH / 2 - TRASH_SIZE / 2;

        for (TrashItem item : trashItems) {

            if (item.collected) {
                continue;
            }

            long dx = targetX - item.x;

            if (Math.abs(dx) > MAGNET_RANGE) {
                continue;
            }

            if (Math.abs(dx) <= MAGNET_PULL) {

                item.x = targetX;

            } else {

                item.x += (dx > 0) ? MAGNET_PULL : -MAGNET_PULL;
            }
        }
    }

    // ==============
    // update player
    // ==============

    private void updatePlayer() {

        // only moves to the right
        if (movingRight) {

            playerX += playerSpeed;

            // run animation
            runTick++;

        } else {

            // next run starts at frame 1 again
            runTick = 0;
        }
    }

    // ==============
    // update camera
    // ==============

    private void updateCamera() {

        // keeps the player center-left
        cameraX = playerX - 350;

        if (cameraX < 0) {
            cameraX = 0;
        }
    }

    // ==============
    // update chasing monster
    // ==============

    private void updateMonster() {

        // moves on its own, keeps coming even if the player stops.
        // waits a bit after GO!, starts at medium speed, then ramps up

        gameFrames++;

        int delayFrames = MONSTER_START_DELAY_SECONDS * 60;

        if (gameFrames <= delayFrames) {
            return;
        }

        double progress = Math.min(
                1.0,
                (gameFrames - delayFrames) / (MONSTER_RAMP_SECONDS * 60.0)
        );

        monsterSpeed = MONSTER_START_SPEED
                + (MONSTER_MAX_SPEED - MONSTER_START_SPEED) * progress;

        monsterX += monsterSpeed;

        // while the player blinks after a hit, monster can't run through him,
        // it waits behind and chases again after
        if (hitCooldown > 0 && monsterX > playerX - MONSTER_SAFE_GAP) {
            monsterX = playerX - MONSTER_SAFE_GAP;
        }

        // safety: monster should never get ahead of the player,
        // if it does, put it back behind
        if (monsterX > playerX + 50) {
            monsterX = playerX - 500;
        }
    }

    // ==============
    // update jump
    // ==============

    private void updateJump() {

        if (!jumping) {
            return;
        }

        playerY += jumpVelocity;

        jumpVelocity += gravity;

        if (playerY >= GROUND_Y) {

            playerY = GROUND_Y;

            jumpVelocity = 0;

            jumping = false;
        }
    }

    // ==============
    // update hit cooldown
    // ==============

    private void updateCooldown() {

        if (hitCooldown > 0) {
            hitCooldown--;
        }
    }

    // ==============
    // spawning + cleanup
    // ==============

    private void updateSpawning() {

        spawnAhead();

        // remove stuff that's far behind
        obstacles.removeIf(
                obstacle -> obstacle.x < cameraX - 300
        );

        trashItems.removeIf(
                item -> item.x < cameraX - 300
        );
    }

    // ==============
    // floating +5 text
    // ==============

    private void updateFloatingTexts() {

        for (FloatingText text : floatingTexts) {

            text.y -= 1;

            text.life--;
        }

        floatingTexts.removeIf(text -> text.life <= 0);
    }

    // ==============
    // player hitbox
    // ==============

    private Rectangle getPlayerBounds() {

        int playerScreenX = (int) (playerX - cameraX);

        // a bit smaller than the sprite so hits feel fair
        return new Rectangle(
                playerScreenX + 30,
                playerY - 40,
                PLAYER_WIDTH - 60,
                135
        );
    }

    // ==============
    // big monster collision
    // ==============

    private void checkMonsterCollision() {

        if (hitCooldown > 0) {
            return;
        }

        int monsterScreenX = (int) (monsterX - cameraX);

        Rectangle playerBounds = getPlayerBounds();

        Rectangle monsterBounds = new Rectangle(
                monsterScreenX + 45,
                FLOOR_Y - MONSTER_HEIGHT + 45,
                MONSTER_WIDTH - 90,
                MONSTER_HEIGHT - 50
        );

        if (playerBounds.intersects(monsterBounds)) {

            lives--;

            SoundEffects.play("hurt");

            hitCooldown = 120;

            // push the monster farther back, player doesn't move back
            monsterX = playerX - 500;

            jumping = false;

            jumpVelocity = 0;

            playerY = GROUND_Y;

            if (lives <= 0) {
                startHurtReaction();
            }
        }
    }

    // ==============
    // idle monster obstacle collision
    // ==============

    private void checkObstacleCollision() {

        if (hitCooldown > 0) {
            return;
        }

        Rectangle playerBounds = getPlayerBounds();

        for (ObstacleMonster obstacle : obstacles) {

            if (obstacle.hit) {
                continue;
            }

            int obstacleScreenX =
                    (int) (obstacle.x - cameraX);

            Rectangle obstacleBounds = new Rectangle(
                    obstacleScreenX + 10,
                    obstacle.y + 15,
                    OBSTACLE_WIDTH - 20,
                    OBSTACLE_HEIGHT - 15
            );

            if (playerBounds.intersects(obstacleBounds)) {

                lives--;

                SoundEffects.play("hurt");

                hitCooldown = 120;

                obstacle.hit = true;

                jumping = false;

                jumpVelocity = 0;

                playerY = GROUND_Y;

                if (lives <= 0) {
                    startHurtReaction();
                }

                return;
            }
        }
    }

    // ==============
    // trash collection (+5 each)
    // ==============

    private void checkTrashCollection() {

        Rectangle playerBounds = getPlayerBounds();

        for (TrashItem item : trashItems) {

            if (item.collected) {
                continue;
            }

            int trashScreenX = (int) (item.x - cameraX);

            Rectangle trashBounds = new Rectangle(
                    trashScreenX + 5,
                    item.y + 5,
                    TRASH_SIZE - 10,
                    TRASH_SIZE - 10
            );

            if (playerBounds.intersects(trashBounds)) {

                item.collected = true;

                SoundEffects.play("collect");

                garbageCollected++;

                GameData.totalGarbageCollected++;

                GameData.score += POINTS_PER_GARBAGE;

                GameData.collectedGarbage.add(
                        item.fileName.replace(".png", "")
                );

                floatingTexts.add(
                        new FloatingText(
                                playerX + PLAYER_WIDTH / 2,
                                playerY - 125,
                                "+" + POINTS_PER_GARBAGE
                        )
                );

                // remove it, new ones keep spawning by distance
                trashItems.remove(item);

                if (garbageCollected % GARBAGE_PER_QUESTION == 0) {

                    // short pause first so the 3rd pickup is visible,
                    // question shows after (see stepGame)
                    collectPauseSteps = COLLECT_PAUSE_STEPS;

                    movingRight = false;
                }

                return;
            }
        }
    }

    // ==============
    // spelling challenge (every 3 garbage)
    // ==============

    private void showSpellingChallenge() {

        challengeActive = true;

        gameTimer.stop();

        // key release gets lost while the popup is open
        movingRight = false;

        // Word Wisdom (char 3) shows the same icon inside the popup
        spellingChallenge.setPowerIcon(powerImage);

        boolean correct = spellingChallenge.askQuestion(this);

        if (correct) {

            GameData.score += 5;

            GameData.correctSpellingAnswers++;

        } else {

            lives--;
        }

        challengeActive = false;

        // lost the last heart from a wrong answer, show hurt pose first
        if (lives <= 0) {
            startHurtReaction();
        }

        // restart the game clock after the popup
        lastTickNanos = 0;
        accumulator = 0;

        gameTimer.start();

        requestFocusInWindow();

        repaint();
    }

    // ==============
    // last heart lost
    // freeze with the hurt pose for a bit, then endGame()
    // ==============

    private void startHurtReaction() {

        if (gameFinished || hurtReactionSteps > 0) {
            return;
        }

        hurtReactionSteps = HURT_REACTION_STEPS;

        movingRight = false;

        jumping = false;

        jumpVelocity = 0;

        playerY = GROUND_Y;

        // no blinking here, hurt pose should stay clear
        hitCooldown = 0;
    }

    // ==============
    // end game
    // ==============

    private void endGame() {

        if (gameFinished) {
            return;
        }

        // all hearts gone
        SoundEffects.play("hearts_gone");

        // at least 1 garbage collected -> guide popup then level 2
        if (garbageCollected >= 1) {

            proceedToLevel2();

        } else {

            // nothing collected -> game over

            gameFinished = true;

            gameTimer.stop();

            GameData.lives = lives;

            // level 1 is over, back to menu music
            MusicPlayer.play(MusicPlayer.Track.MENU);

            FinalResults results = new FinalResults();

            Main.addScreen(results, "RESULTS");
        }
    }

    // ==============
    // guide popup (before level 2)
    // ==============

    private void proceedToLevel2() {

        if (gameFinished) {
            return;
        }

        gameFinished = true;

        gameTimer.stop();

        movingRight = false;

        GameData.lives = lives;

        // show the black guide popup first
        guideActive = true;

        repaint();
    }

    // ==============
    // next button -> level 2
    // level 2 loads its own images with its own loading screen,
    // so this click is instant
    // ==============

    private void goToLevel2() {

        if (!guideActive) {
            return;
        }

        guideActive = false;

        // back to menu music
        MusicPlayer.play(MusicPlayer.Track.MENU);

        Level2 level2 = new Level2();

        Main.addScreen(level2, "LEVEL2");
    }

    // ==============
    // draw image
    // images are already resized, so mostly just draws them as is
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

        // already fits, draw directly (bottom center of the box)
        if (image.getWidth() <= width && image.getHeight() <= height) {

            int dx = x + (width - image.getWidth()) / 2;

            int dy = y + height - image.getHeight();

            g2.drawImage(image, dx, dy, null);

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

    // centered text
    private void drawCentered(Graphics2D g2, String text,
                              int centerX, int baselineY) {

        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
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

        // speed over quality here, images are already resized
        g2.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_SPEED
        );

        // ==============
        // loading screen
        // ==============

        if (loading) {

            drawLoadingScreen(g2);

            if (canShowExitButton()) {
                drawExitButton(g2);
            }

            if (exitConfirmActive) {
                drawExitPopup(g2);
            }

            g2.dispose();

            return;
        }

        // ==============
        // background
        // drawn side by side so it loops forever
        // ==============

        if (background != null) {

            int backgroundOffset =
                    (int) (cameraX % GAME_WIDTH);

            int startX = -backgroundOffset;

            for (int x = startX; x < GAME_WIDTH; x += GAME_WIDTH) {

                g2.drawImage(background, x, 0, null);
            }

        } else {

            g2.setColor(new Color(125, 190, 110));

            g2.fillRect(
                    0,
                    0,
                    GAME_WIDTH,
                    GAME_HEIGHT
            );
        }

        // ==============
        // ground
        // ==============

        g2.setColor(new Color(90, 65, 40));

        g2.fillRect(
                0,
                FLOOR_Y,
                GAME_WIDTH,
                GAME_HEIGHT - FLOOR_Y
        );

        // ==============
        // trash
        // ==============

        for (TrashItem item : trashItems) {

            if (!item.collected) {

                int trashScreenX =
                        (int) (item.x - cameraX);

                BufferedImage trashImage =
                        trashCache.get(item.fileName);

                if (trashImage != null) {

                    drawImageFit(
                            g2,
                            trashImage,
                            trashScreenX,
                            item.y,
                            TRASH_SIZE,
                            TRASH_SIZE
                    );

                } else {

                    // yellow circle if the image is missing
                    g2.setColor(Color.YELLOW);

                    g2.fillOval(
                            trashScreenX,
                            item.y,
                            TRASH_SIZE,
                            TRASH_SIZE
                    );
                }
            }
        }

        // ==============
        // idle monster obstacles
        // ==============

        for (ObstacleMonster obstacle : obstacles) {

            if (!obstacle.hit) {

                int obstacleScreenX =
                        (int) (obstacle.x - cameraX);

                if (obstacleImage != null) {

                    drawImageFit(
                            g2,
                            obstacleImage,
                            obstacleScreenX,
                            obstacle.y,
                            OBSTACLE_WIDTH,
                            OBSTACLE_HEIGHT
                    );

                } else {

                    g2.setColor(Color.GREEN);

                    g2.fillOval(
                            obstacleScreenX,
                            obstacle.y,
                            OBSTACLE_WIDTH,
                            OBSTACLE_HEIGHT
                    );
                }
            }
        }

        // ==============
        // big chasing monster
        // ==============

        int monsterScreenX =
                (int) (monsterX - cameraX);

        if (monsterImage != null) {

            drawImageFit(
                    g2,
                    monsterImage,
                    monsterScreenX,
                    FLOOR_Y - MONSTER_HEIGHT,
                    MONSTER_WIDTH,
                    MONSTER_HEIGHT
            );

        } else {

            g2.setColor(Color.RED);

            g2.fillRect(
                    monsterScreenX,
                    FLOOR_Y - MONSTER_HEIGHT,
                    MONSTER_WIDTH,
                    MONSTER_HEIGHT
            );
        }

        // ==============
        // player
        // blinks (faded) after a hit but never fully hidden
        // ==============

        int playerScreenX =
                (int) (playerX - cameraX);

        Composite oldComposite = g2.getComposite();

        if (hitCooldown > 0 && hitCooldown % 10 < 5) {

            g2.setComposite(
                    AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER,
                            0.45f
                    )
            );
        }

        BufferedImage playerSprite = getCurrentPlayerImage();

        if (playerSprite != null) {

            drawImageFit(
                    g2,
                    playerSprite,
                    playerScreenX,
                    playerY - (PLAYER_HEIGHT - 100),
                    PLAYER_WIDTH,
                    PLAYER_HEIGHT
            );

        } else {

            g2.setColor(Color.BLUE);

            g2.fillRect(
                    playerScreenX,
                    playerY - (PLAYER_HEIGHT - 100),
                    PLAYER_WIDTH,
                    PLAYER_HEIGHT
            );
        }

        g2.setComposite(oldComposite);

        // ==============
        // power effect (cyclone swirl / magnet ring)
        // ==============

        drawPowerEffect(g2, playerScreenX);

        // ==============
        // floating +5
        // ==============

        g2.setFont(titleFont(Font.BOLD, 30f));

        FontMetrics floatMetrics = g2.getFontMetrics();

        for (FloatingText text : floatingTexts) {

            int alpha = Math.max(0, Math.min(255, text.life * 6));

            int textX = (int) (text.x - cameraX)
                    - floatMetrics.stringWidth(text.text) / 2;

            // shadow first, then the green text on top
            g2.setColor(new Color(0, 0, 0, alpha));

            g2.drawString(text.text, textX + 2, text.y + 2);

            g2.setColor(new Color(120, 255, 120, alpha));

            g2.drawString(text.text, textX, text.y);
        }

        // ==============
        // hud
        // ==============

        drawHUD(g2);

        // ==============
        // countdown
        // ==============

        drawCountdown(g2);

        // ==============
        // guide popup
        // X is drawn again on top so it stays bright
        // ==============

        if (guideActive) {

            drawGuidePopup(g2);

            drawExitButton(g2);
        }

        // ==============
        // exit confirm popup
        // ==============

        if (exitConfirmActive) {
            drawExitPopup(g2);
        }

        g2.dispose();

        // helps the animation stay smooth on some systems
        Toolkit.getDefaultToolkit().sync();
    }

    // ==============
    // loading screen
    // ==============

    private void drawLoadingScreen(Graphics2D g2) {

        g2.setColor(new Color(18, 40, 28));

        g2.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);

        g2.setFont(titleFont(Font.BOLD, 44f));

        g2.setColor(Color.WHITE);

        drawCentered(g2, "LOADING...", GAME_WIDTH / 2, 280);

        // progress bar
        int percent = Math.min(
                100,
                loadDone.get() * 100 / Math.max(1, loadTotal)
        );

        int barX = 300;
        int barY = 315;
        int barW = 400;
        int barH = 24;

        g2.setColor(new Color(255, 255, 255, 50));

        g2.fillRoundRect(barX, barY, barW, barH, 14, 14);

        g2.setColor(new Color(60, 170, 80));

        g2.fillRoundRect(barX, barY, barW * percent / 100, barH, 14, 14);

        g2.setColor(new Color(255, 255, 255, 140));

        g2.setStroke(new BasicStroke(2f));

        g2.drawRoundRect(barX, barY, barW, barH, 14, 14);

        g2.setStroke(new BasicStroke(1f));

        g2.setFont(uiFont(Font.BOLD, 20f));

        g2.setColor(new Color(210, 210, 210));

        drawCentered(g2, percent + "%", GAME_WIDTH / 2, 375);
    }

    // ==============
    // countdown (3, 2, 1, go)
    // ==============

    private void drawCountdown(Graphics2D g2) {

        Color outline = new Color(25, 25, 25);

        if (countdownSteps > 0) {

            int number = (countdownSteps + 59) / 60;

            // number "pops": starts bigger then shrinks a bit
            double fraction = ((countdownSteps - 1) % 60) / 59.0;

            float size = (float) (120 + 36 * fraction);

            // 3 red, 2 orange, 1 yellow
            Color fill;

            if (number >= 3) {

                fill = new Color(240, 70, 70);

            } else if (number == 2) {

                fill = new Color(255, 165, 30);

            } else {

                fill = new Color(255, 225, 60);
            }

            g2.setFont(uiFont(Font.BOLD, 36f));

            drawOutlinedCentered(g2, "GET READY", GAME_WIDTH / 2, 185,
                    Color.WHITE, outline, 7f);

            g2.setFont(titleFont(Font.BOLD, size));

            drawOutlinedCentered(g2, String.valueOf(number), GAME_WIDTH / 2, 310,
                    fill, outline, 12f);

        } else if (goSteps > 0) {

            // GO! is green
            g2.setFont(titleFont(Font.BOLD, 130f));

            drawOutlinedCentered(g2, "GO!", GAME_WIDTH / 2, 310,
                    new Color(90, 230, 100), outline, 12f);
        }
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

    // ==============
    // hud
    // ==============

    private void drawHUD(Graphics2D g2) {

        // left panel: score, garbage, correct spelling
        // left panel: width grows with the numbers so nothing sticks out
        int widestRow = Math.max(
                g2.getFontMetrics(titleFont(Font.BOLD, 18f))
                        .stringWidth("SCORE: " + GameData.score),
                Math.max(
                        statWidth(g2, "GARBAGE COLLECTED:",
                                String.valueOf(GameData.totalGarbageCollected)),
                        statWidth(g2, "CORRECT SPELLING:",
                                String.valueOf(GameData.correctSpellingAnswers))
                )
        );

        // left panel: 18 px padding on the left (text starts at x = 38) and 18 on the right
        int leftPanelWidth = Math.max(230, 18 + widestRow + 18);

        g2.setColor(new Color(0, 0, 0, 180));

        g2.fillRoundRect(
                20,
                18,
                leftPanelWidth,
                100,
                18,
                18
        );

        // score
        g2.setColor(Color.WHITE);

        g2.setFont(titleFont(Font.BOLD, 18f));

        g2.drawString(
                "SCORE: " + GameData.score,
                38,
                47
        );

        // garbage collected
        drawHudStat(
                g2,
                "GARBAGE COLLECTED:",
                String.valueOf(GameData.totalGarbageCollected),
                38,
                74
        );

        // correct spelling
        drawHudStat(
                g2,
                "CORRECT SPELLING:",
                String.valueOf(GameData.correctSpellingAnswers),
                38,
                99
        );

        // right panel, moved left to make room for the X button
        int panelWidth = 235;

        int panelX = GAME_WIDTH - panelWidth - 85;

        g2.setColor(new Color(0, 0, 0, 180));

        g2.fillRoundRect(
                panelX,
                18,
                panelWidth,
                65,
                18,
                18
        );

        g2.setColor(Color.WHITE);

        g2.setFont(titleFont(Font.BOLD, 18f));

        g2.drawString(
                "LIVES:",
                panelX + 20,
                57
        );

        // hearts
        for (int i = 0; i < lives; i++) {

            int heartX = panelX + 90 + (i * 38);

            if (heartImage != null) {

                drawImageFit(
                        g2,
                        heartImage,
                        heartX,
                        34,
                        30,
                        30
                );

            } else {

                g2.setColor(Color.RED);

                g2.fillOval(
                        heartX,
                        37,
                        25,
                        25
                );
            }
        }

        // X button (skipped when the guide popup is open,
        // it gets drawn after the popup instead)
        if (canShowExitButton() && !guideActive) {
            drawExitButton(g2);
        }

        // controls hint at the bottom
        String controls =
                "MOVE: RIGHT ARROW     JUMP: SPACEBAR";

        // power hint depends on the character
        if (normalizedCharacter() == 3) {
            controls += "     WORD WISDOM: E OR CLICK (IN THE QUESTION)";
        } else {
            controls += "     POWER: E OR CLICK";
        }

        g2.setFont(uiFont(Font.BOLD, 15f));

        FontMetrics metrics = g2.getFontMetrics();

        int textWidth = metrics.stringWidth(controls);

        int textX = (GAME_WIDTH - textWidth) / 2;

        g2.setColor(new Color(0, 0, 0, 160));

        g2.fillRoundRect(
                textX - 18,
                550,
                textWidth + 36,
                32,
                12,
                12
        );

        g2.setColor(Color.WHITE);

        g2.drawString(
                controls,
                textX,
                571
        );

        // power button, bottom left
        drawPowerButton(g2);
    }

    // one line of the left hud panel: white label + green number after it
    private void drawHudStat(Graphics2D g2, String label, String value,
                             int x, int y) {

        g2.setFont(uiFont(Font.BOLD, 16f));

        g2.setColor(new Color(235, 235, 235));

        g2.drawString(label, x, y);

        int labelWidth = g2.getFontMetrics().stringWidth(label);

        g2.setFont(titleFont(Font.BOLD, 17f));

        g2.setColor(new Color(190, 235, 145));

        g2.drawString(value, x + labelWidth + 8, y);
    }

    // left panel: width of one stat row (label + gap + number),
    // same fonts and gap as drawHudStat above
    private int statWidth(Graphics2D g2, String label, String value) {

        int labelWidth = g2.getFontMetrics(uiFont(Font.BOLD, 16f))
                .stringWidth(label);

        int valueWidth = g2.getFontMetrics(titleFont(Font.BOLD, 17f))
                .stringWidth(value);

        return labelWidth + 8 + valueWidth;
    }

    // ==============
    // power button (round icon, bottom left)
    // ==============

    private void drawPowerButton(Graphics2D g2) {

        int character = normalizedCharacter();

        Rectangle b = powerButton;

        // char 3 shows how many free answers are left
        int uses = (character == 3)
                ? spellingChallenge.getFreeAnswers()
                : powerUses;

        boolean ready = powerClickable();

        boolean active = powerStepsLeft > 0;

        // ring color per character: cyan, red, gold
        Color[] ringColors = {
            new Color(90, 210, 255),
            new Color(255, 105, 90),
            new Color(255, 215, 60)
        };

        String[] names = { "GREEN CYCLONE", "ECO MAGNET", "WORD WISDOM" };

        Color ring = ringColors[character - 1];

        if (uses <= 0) {
            ring = new Color(130, 130, 130);
        }

        int off = powerPressed ? 2 : 0;

        // caption above the button
        g2.setFont(uiFont(Font.BOLD, 14f));

        FontMetrics fm = g2.getFontMetrics();

        String caption = names[character - 1];

        int capX = b.x + (b.width - fm.stringWidth(caption)) / 2;

        g2.setColor(new Color(0, 0, 0, 200));
        g2.drawString(caption, capX + 1, b.y - 7);

        g2.setColor(Color.WHITE);
        g2.drawString(caption, capX, b.y - 8);

        // dark round base (a bit lighter on hover)
        g2.setColor(powerHover ? new Color(40, 40, 40, 215)
                               : new Color(0, 0, 0, 180));

        g2.fillOval(b.x, b.y + off, b.width, b.height);

        // icon (faded when no uses left)
        Composite old = g2.getComposite();

        if (uses <= 0) {
            g2.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, 0.35f));
        }

        if (powerImage != null) {

            drawImageFit(
                    g2,
                    powerImage,
                    b.x + (b.width - POWER_ICON_SIZE) / 2,
                    b.y + off + (b.height - POWER_ICON_SIZE) / 2,
                    POWER_ICON_SIZE,
                    POWER_ICON_SIZE
            );

        } else {

            // fallback if the icon file is missing
            g2.setColor(ring);

            g2.fillOval(b.x + 14, b.y + off + 14,
                    b.width - 28, b.height - 28);
        }

        g2.setComposite(old);

        // ring
        g2.setStroke(new BasicStroke(3f));

        g2.setColor(ring);

        g2.drawOval(b.x, b.y + off, b.width, b.height);

        // time left ring while the power is on
        if (active) {

            int extent = (int) (360.0 * powerStepsLeft / POWER_STEPS);

            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

            g2.setColor(new Color(255, 235, 120));

            g2.drawArc(b.x - 6, b.y - 6 + off,
                    b.width + 12, b.height + 12, 90, extent);
        }

        g2.setStroke(new BasicStroke(1f));

        // key hint (E), all three characters use E

        g2.setColor(new Color(0, 0, 0, 220));

        g2.fillOval(b.x + b.width - 16, b.y - 6, 22, 22);

        g2.setColor(Color.WHITE);

        g2.setFont(titleFont(Font.BOLD, 13f));

        drawCentered(g2, "E", b.x + b.width - 5, b.y + 10);

        // uses left: 3 dots under the button (filled = still available)
        int dotSize = 12;

        int gap = 8;

        int dotsWidth = POWER_USES * dotSize + (POWER_USES - 1) * gap;

        int dotX = b.x + (b.width - dotsWidth) / 2;

        int dotY = b.y + b.height + 8;

        for (int i = 0; i < POWER_USES; i++) {

            int x = dotX + i * (dotSize + gap);

            if (i < uses) {

                g2.setColor(ring);

                g2.fillOval(x, dotY, dotSize, dotSize);

            } else {

                g2.setColor(new Color(255, 255, 255, 110));

                g2.drawOval(x, dotY, dotSize, dotSize);
            }
        }
    }

    // swirl around the player (cyclone) or a pulsing ring (magnet)
    private void drawPowerEffect(Graphics2D g2, int playerScreenX) {

        if (powerStepsLeft <= 0) {
            return;
        }

        int cx = playerScreenX + PLAYER_WIDTH / 2;

        int cy = playerY - 5;

        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));

        if (normalizedCharacter() == 1) {

            // 3 arcs spinning around the player
            g2.setColor(new Color(120, 220, 255, 190));

            for (int i = 0; i < 3; i++) {

                int r = 70 + i * 18;

                int angle = (powerStepsLeft * 14 + i * 120) % 360;

                g2.drawArc(cx - r, cy - r, r * 2, r * 2, angle, 90);
            }

        } else if (normalizedCharacter() == 2) {

            // soft pulsing ring, same idea as the magnet reach
            int r = 95 + (int) (10 * Math.sin(powerStepsLeft / 6.0));

            g2.setColor(new Color(255, 90, 90, 40));

            g2.fillOval(cx - r, cy - r, r * 2, r * 2);

            g2.setColor(new Color(255, 110, 90, 190));

            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
        }

        g2.setStroke(new BasicStroke(1f));
    }

    // ==============
    // X (exit) button
    // ==============

    private void drawExitButton(Graphics2D g2) {

        Rectangle b = exitButton;

        Color fill;

        if (exitPressed) {

            fill = new Color(120, 30, 30, 235);

        } else if (exitHover) {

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
    // exit confirm popup (black)
    // ==============

    private void drawExitPopup(Graphics2D g2) {

        // dim the screen
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);

        // popup box
        int px = 250, py = 170, pw = 500, ph = 260;

        g2.setColor(new Color(0, 0, 0, 240));
        g2.fillRoundRect(px, py, pw, ph, 30, 30);

        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(px, py, pw, ph, 30, 30);
        g2.setStroke(new BasicStroke(1f));

        // title
        g2.setFont(titleFont(Font.BOLD, 30f));
        g2.setColor(Color.RED);
        drawWrapped(g2, "EXIT GAME",
                GAME_WIDTH / 2, 225, 440, 30, true);

        // question
        g2.setFont(uiFont(Font.BOLD, 22f));
        g2.setColor(Color.WHITE);
        drawWrapped(g2, "Do you want to exit?",
                GAME_WIDTH / 2, 275, 440, 26, true);

        // small note
        g2.setFont(uiFont(Font.PLAIN, 17f));
        g2.setColor(new Color(210, 210, 210));
        drawWrapped(g2, "You will go back to the main menu.",
                GAME_WIDTH / 2, 308, 440, 22, true);

        // yes / no
        drawGameButton(g2, yesButton, "YES",
                new Color(150, 45, 45), yesHover, yesPressed);

        drawGameButton(g2, noButton, "NO",
                new Color(40, 110, 55), noHover, noPressed);
    }

    // ==============
    // guide popup (black, before level 2)
    // shows after all 3 hearts are gone
    // ==============

    private void drawGuidePopup(Graphics2D g2) {

        // dim the screen
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, GAME_WIDTH, GAME_HEIGHT);

        // popup box
        int px = 90, py = 45, pw = 820, ph = 495;

        g2.setColor(new Color(0, 0, 0, 240));
        g2.fillRoundRect(px, py, pw, ph, 30, 30);

        g2.setColor(new Color(255, 255, 255, 200));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(px, py, pw, ph, 30, 30);
        g2.setStroke(new BasicStroke(1f));

        // title
        g2.setFont(titleFont(Font.BOLD, 30f));
        g2.setColor(new Color(255, 100, 100));
        drawWrapped(g2, "ALL 3 HEARTS ARE GONE!",
                GAME_WIDTH / 2, 95, 700, 30, true);

        // 3 faded (empty) hearts
        Composite oldComposite = g2.getComposite();

        g2.setComposite(
                AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER,
                        0.3f
                )
        );

        for (int i = 0; i < 3; i++) {

            int heartX = GAME_WIDTH / 2 - 15 + (i - 1) * 42;

            if (heartImage != null) {

                drawImageFit(g2, heartImage, heartX, 105, 30, 30);

            } else {

                g2.setColor(Color.GRAY);

                g2.fillOval(heartX, 108, 25, 25);
            }
        }

        g2.setComposite(oldComposite);

        // subtitle
        g2.setFont(titleFont(Font.BOLD, 26f));
        g2.setColor(Color.WHITE);
        drawWrapped(g2, "Next: Waste Sorting!",
                GAME_WIDTH / 2, 170, 700, 28, true);

        // instructions
        g2.setFont(uiFont(Font.PLAIN, 17f));
        g2.setColor(new Color(210, 210, 210));
        drawWrapped(g2,
                "You ran out of hearts, but the garbage you collected "
                + "is not wasted! Put each garbage into the correct bin. "
                + "Read the guide below so you know where each one belongs.",
                GAME_WIDTH / 2, 198, 700, 22, true);

        // bin guides
        String[] names = {
            "Biodegradable",
            "Non-biodegradable",
            "Recyclable"
        };

        String[] definitions = {
            "Waste that breaks down naturally and turns into soil. "
                + "Example: banana peel, apple core, food waste.",
            "Waste that takes a very long time to break down "
                + "and harms the environment. Example: plastic bag.",
            "Waste that can be cleaned and made into new things. "
                + "Example: bottle, can, paper, glass."
        };

        Color[] colors = {
            new Color(46, 160, 67),    // green
            new Color(245, 130, 20),   // orange
            new Color(50, 120, 230)    // blue
        };

        int[] columnX = { 120, 380, 640 };

        for (int i = 0; i < 3; i++) {

            int centerX = columnX[i] + 120;

            if (binImages[i] != null) {

                drawImageFit(g2, binImages[i],
                        centerX - 60, 238, 120, 105);

            } else {

                // drawn icon if the image is missing
                drawBinIcon(g2, centerX, 250, 80, colors[i], i);
            }

            g2.setFont(titleFont(Font.BOLD, 19f));
            g2.setColor(colors[i]);
            drawWrapped(g2, names[i], centerX, 364, 240, 22, true);

            g2.setFont(uiFont(Font.PLAIN, 15f));
            g2.setColor(Color.WHITE);
            drawWrapped(g2, definitions[i], centerX, 391, 230, 19, true);
        }

        // next button (same style as PLAY in CharacterSelection)
        drawGameButton(g2, nextButton, "NEXT >",
                new Color(40, 110, 55), nextHover, nextPressed);
    }

    // game-style button: shadow, rounded fill, light outline.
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

    // wraps text inside maxWidth
    // if centered is true, x is the center of the text
    private void drawWrapped(Graphics2D g2, String text, int x, int y,
                             int maxWidth, int lineHeight, boolean centered) {

        FontMetrics fm = g2.getFontMetrics();

        String[] words = text.split(" ");

        String line = "";

        for (String word : words) {

            String test = line.isEmpty() ? word : line + " " + word;

            if (fm.stringWidth(test) > maxWidth && !line.isEmpty()) {

                int lx = centered ? x - fm.stringWidth(line) / 2 : x;
                g2.drawString(line, lx, y);

                y += lineHeight;
                line = word;

            } else {
                line = test;
            }
        }

        if (!line.isEmpty()) {

            int lx = centered ? x - fm.stringWidth(line) / 2 : x;
            g2.drawString(line, lx, y);
        }
    }

    // fallback bin icon. type: 0 = leaf, 1 = X, 2 = recycle arrows
    private void drawBinIcon(Graphics2D g2, int cx, int top,
                             int size, Color color, int type) {

        int w = size * 3 / 4;

        // lid + handle
        g2.setColor(color.darker());
        g2.fillRoundRect(cx - w / 2 - 6, top, w + 12, 11, 6, 6);
        g2.fillRoundRect(cx - 11, top - 7, 22, 9, 4, 4);

        // body
        g2.setColor(color);
        g2.fillPolygon(
                new int[] { cx - w / 2, cx + w / 2, cx + w / 2 - 8, cx - w / 2 + 8 },
                new int[] { top + 13, top + 13, top + size, top + size },
                4
        );

        // symbol in the middle
        int sx = cx;
        int sy = top + 13 + (size - 13) / 2;

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));

        if (type == 0) {

            // leaf
            java.awt.geom.AffineTransform old = g2.getTransform();

            g2.rotate(Math.toRadians(40), sx, sy);
            g2.fillOval(sx - 9, sy - 17, 18, 34);

            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(sx, sy - 14, sx, sy + 14);

            g2.setTransform(old);

        } else if (type == 1) {

            // X
            g2.drawLine(sx - 11, sy - 11, sx + 11, sy + 11);
            g2.drawLine(sx + 11, sy - 11, sx - 11, sy + 11);

        } else {

            // recycle arrow
            g2.drawArc(sx - 14, sy - 14, 28, 28, 40, 270);

            int ex = sx + 9;
            int ey = sy + 11;

            g2.fillPolygon(
                    new int[] { ex + 4, ex - 4, ex + 6 },
                    new int[] { ey + 5, ey - 5, ey - 5 },
                    3
            );
        }

        g2.setStroke(new BasicStroke(1f));
    }

    // ==============
    // trash item class
    // ==============

    private static class TrashItem {

        long x;
        int y;

        String fileName;

        boolean collected;

        TrashItem(long x, int y, String fileName) {

            this.x = x;

            this.y = y;

            this.fileName = fileName;

            this.collected = false;
        }
    }

    // ==============
    // idle monster obstacle class
    // ==============

    private static class ObstacleMonster {

        long x;
        int y;

        boolean hit;

        ObstacleMonster(long x, int y) {

            this.x = x;

            this.y = y;

            this.hit = false;
        }
    }

    // ==============
    // floating text class (+5)
    // ==============

    private static class FloatingText {

        long x;
        int y;

        int life = 45;

        String text;

        FloatingText(long x, int y, String text) {

            this.x = x;

            this.y = y;

            this.text = text;
        }
    }
}