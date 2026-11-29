package ecospeller;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

public class SpellingChallenge {

    // 10 seconds per question
    private static final int TIME_LIMIT_MS = 10000;

    // =========================================
    // 100 QUESTIONS
    // {WORD WITH MISSING LETTER, CORRECT LETTER, WRONG 1, WRONG 2}
    // The "_" is the missing letter.
    // =========================================

    private static final String[][] questions = {
        {"PLAS_IC", "T", "S", "C"},
        {"BOT_LE", "T", "D", "P"},
        {"REC_CLE", "Y", "I", "E"},
        {"RECYC_ABLE", "L", "R", "N"},
        {"RED_CE", "U", "O", "A"},
        {"RE_SE", "U", "O", "A"},
        {"GARB_GE", "A", "I", "O"},
        {"TR_SH", "A", "E", "U"},
        {"POLL_TION", "U", "O", "A"},
        {"ENVIRON_ENT", "M", "N", "B"},
        {"BIODEGRAD_BLE", "A", "E", "I"},
        {"COMP_ST", "O", "U", "A"},
        {"PA_ER", "P", "B", "D"},
        {"NEWSPA_ER", "P", "B", "D"},
        {"CARD_OARD", "B", "P", "D"},
        {"CART_N", "O", "U", "A"},
        {"GL_SS", "A", "E", "U"},
        {"ALUM_NUM", "I", "E", "A"},
        {"BATT_RY", "E", "A", "I"},
        {"CHEM_CAL", "I", "A", "E"},
        {"SEGR_GATE", "E", "A", "I"},
        {"WILD_IFE", "L", "R", "N"},
        {"CL_AN", "E", "I", "O"},
        {"NAT_RE", "U", "O", "A"},
        {"FOR_ST", "E", "I", "A"},
        {"RIV_R", "E", "A", "I"},
        {"OCE_N", "A", "E", "O"},
        {"ANIM_L", "A", "E", "O"},
        {"PLAN_T", "E", "A", "I"},
        {"EAR_H", "T", "D", "S"},
        {"CLIM_TE", "A", "E", "I"},
        {"WEATH_R", "E", "A", "O"},
        {"ENER_Y", "G", "J", "C"},
        {"ELECT_ICITY", "R", "L", "N"},
        {"SOL_R", "A", "E", "O"},
        {"WAT_R", "E", "A", "O"},
        {"SUSTAIN_BLE", "A", "I", "E"},
        {"CONS_RVE", "E", "A", "I"},
        {"CONSERV_TION", "A", "E", "I"},
        {"RES_URCE", "O", "A", "E"},
        {"MAT_RIAL", "E", "A", "I"},
        {"PACK_GING", "A", "E", "I"},
        {"CONT_INER", "A", "E", "O"},
        {"BASK_T", "E", "A", "I"},
        {"SCR_P", "A", "E", "O"},
        {"LAND_ILL", "F", "P", "V"},
        {"DISP_SAL", "O", "A", "E"},
        {"SANIT_TION", "A", "E", "I"},
        {"HYG_ENE", "I", "E", "A"},
        {"DIS_ASE", "E", "I", "A"},
        {"POI_ON", "S", "C", "Z"},
        {"TOX_C", "I", "E", "A"},
        {"HAZARD_US", "O", "A", "E"},
        {"DANG_ROUS", "E", "A", "I"},
        {"WA_TE", "S", "C", "Z"},
        {"LIT_ER", "T", "D", "P"},
        {"SW_EP", "E", "I", "A"},
        {"SURROUND_NGS", "I", "E", "A"},
        {"COMMUN_TY", "I", "E", "A"},
        {"VOLUNT_ER", "E", "A", "I"},
        {"RESPONS_BLE", "I", "E", "A"},
        {"DISC_PLINE", "I", "E", "A"},
        {"PROT_CT", "E", "A", "I"},
        {"PRES_RVE", "E", "A", "I"},
        {"REST_RE", "O", "A", "U"},
        {"PL_NT", "A", "E", "O"},
        {"SEED_ING", "L", "R", "N"},
        {"GARD_N", "E", "A", "I"},
        {"FERT_LIZER", "I", "E", "A"},
        {"SO_L", "I", "E", "A"},
        {"LEAV_S", "E", "A", "I"},
        {"BRAN_H", "C", "K", "S"},
        {"INS_CT", "E", "A", "I"},
        {"BUTTER_LY", "F", "P", "V"},
        {"TURT_E", "L", "R", "N"},
        {"DOLP_IN", "H", "K", "T"},
        {"FISH_RMAN", "E", "A", "I"},
        {"COAS_AL", "T", "D", "P"},
        {"MANG_OVE", "R", "L", "N"},
        {"COR_L", "A", "E", "O"},
        {"EXTINC_ION", "T", "S", "C"},
        {"ENDANG_RED", "E", "A", "I"},
        {"HAB_TAT", "I", "E", "A"},
        {"ECOS_STEM", "Y", "I", "E"},
        {"BIODIV_RSITY", "E", "A", "I"},
        {"ATMOSPH_RE", "E", "A", "I"},
        {"EM_SSION", "I", "E", "A"},
        {"CARB_N", "O", "A", "U"},
        {"GREEN_OUSE", "H", "K", "W"},
        {"FLOOD_NG", "I", "E", "A"},
        {"DRAIN_GE", "A", "E", "I"},
        {"SEW_GE", "A", "E", "I"},
        {"FIL_ER", "T", "D", "P"},
        {"PUR_FY", "I", "E", "A"},
        {"BAN_NA", "A", "E", "O"},
        {"COCO_UT", "N", "M", "L"},
        {"PACK_GE", "A", "E", "I"},
        {"STYRO_OAM", "F", "P", "V"},
        {"CELLO_HANE", "P", "B", "F"},
        {"WRAP_ER", "P", "B", "D"}
    };

    private final Random random = new Random();

    // Questions NOT yet answered correctly in the current game.
    private ArrayList<String[]> unanswered = new ArrayList<>();

    // Shuffled order for the current round.
    private ArrayList<String[]> queue = new ArrayList<>();

    // Word Wisdom (char 3 Aurelia): free answers left,0 = no button
    private int freeAnswers = 0;

    // icon for the Word Wisdom button
    private BufferedImage powerIcon;

    // =========================================
    // CONSTRUCTOR / RESET
    // Create a new SpellingChallenge for every new game
    // (or call reset()) so the questions are reshuffled.
    // =========================================

    public SpellingChallenge() {

        reset();
    }

    public void reset() {

        unanswered = new ArrayList<>(Arrays.asList(questions));

        queue = new ArrayList<>(unanswered);

        Collections.shuffle(queue);
    }

    // how many free answers the player has left
    public int getFreeAnswers() {

        return freeAnswers;
    }

    // called by Level1 at the start of every game
    public void setFreeAnswers(int amount) {

        freeAnswers = Math.max(0, amount);
    }

    // called by Level1 before each question, null = round gold circle instead
    public void setPowerIcon(BufferedImage icon) {

        powerIcon = icon;
    }

    // =========================================
    // NEXT QUESTION (SHUFFLED)
    // - Correct answers never repeat in the current game.
    // - Wrong answers / time up come back in the shuffle.
    // =========================================

    private String[] nextQuestion() {

        // Every question was answered correctly:
        // start a new shuffled round with all questions.
        if (unanswered.isEmpty()) {

            unanswered = new ArrayList<>(Arrays.asList(questions));

            queue.clear();
        }

        if (queue.isEmpty()) {

            queue = new ArrayList<>(unanswered);

            Collections.shuffle(queue);
        }

        return queue.remove(0);
    }

    // =========================================
    // ASK A QUESTION
    // Returns true if the answer is correct.
    // =========================================

    public boolean askQuestion(Component parent) {

        String[] question = nextQuestion();

        boolean correct = showDialog(parent, question);

        if (correct) {

            // Will not appear again in the current game.
            unanswered.remove(question);

        } else {

            // Comes back later at a random place in the shuffle.
            int position = queue.isEmpty()
                    ? 0
                    : 1 + random.nextInt(queue.size());

            queue.add(position, question);
        }

        return correct;
    }

    // "PLAS_IC" -> "P L A S _ I C"
    private static String spaced(String text) {

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {

            if (i > 0) {
                builder.append(' ');
            }

            builder.append(text.charAt(i));
        }

        return builder.toString();
    }

    // =========================================
    // BLACK POPUP WITH 10 SECOND TIMER
    // MOUSE ONLY: the keyboard (SPACE, ENTER, arrow keys, etc.)
    // does nothing while this popup is open.
    // =========================================

    private boolean showDialog(Component parent, String[] question) {

        final String pattern = question[0];

        final String correctLetter = question[1];

        final String fullWord = pattern.replace("_", correctLetter);

        Window owner = SwingUtilities.getWindowAncestor(parent);

        final JDialog dialog = new JDialog(
                owner,
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);

        // No default button, so ENTER can never click anything.
        dialog.getRootPane().setDefaultButton(null);

        final int[] timeLeftMs = { TIME_LIMIT_MS };
        final boolean[] submitted = { false };
        final boolean[] correctResult = { false };

        // true when the player used a free answer on this question
        final boolean[] usedFree = { false };

        final Timer[] countdown = new Timer[1];

        final Color green = new Color(95, 210, 95);
        final Color yellow = new Color(245, 210, 60);
        final Color red = new Color(235, 70, 70);

        // Three choices in a random order.
        final ArrayList<String> options = new ArrayList<>();

        options.add(question[1]);
        options.add(question[2]);
        options.add(question[3]);

        Collections.shuffle(options);

        // ---------- ROOT PANEL (BLACK) ----------

        JPanel root = new JPanel(new BorderLayout(0, 12));

        root.setBackground(new Color(8, 8, 8));

        root.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(green, 4),
                        BorderFactory.createEmptyBorder(22, 30, 22, 30)
                )
        );

        // ---------- TOP: TITLE ----------

        JPanel top = new JPanel();

        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        top.setOpaque(false);

        JLabel title = new JLabel("SPELLING CHALLENGE");

        title.setFont(new Font("Arial", Font.BOLD, 30));

        title.setForeground(green);

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Click the missing letter! Correct answer = +5 points"
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));

        subtitle.setForeground(new Color(190, 190, 190));

        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        top.add(title);

        top.add(Box.createVerticalStrut(6));

        top.add(subtitle);

        // ---------- CENTER: WORD + 3 CHOICES ----------

        JPanel center = new JPanel();

        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        center.setOpaque(false);

        final JLabel wordLabel = new JLabel(
                spaced(pattern),
                SwingConstants.CENTER
        );

        wordLabel.setFont(new Font("Arial", Font.BOLD, 46));

        wordLabel.setForeground(Color.WHITE);

        wordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        final ArrayList<OptionButton> buttons = new ArrayList<>();

        JPanel choices = new JPanel(new GridLayout(1, 3, 18, 0));

        choices.setOpaque(false);

        choices.setPreferredSize(new Dimension(480, 90));

        choices.setMaximumSize(new Dimension(480, 90));

        choices.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ---------- WORD WISDOM (round icon button + caption) ----------
        // only shows if the player still has free answers (char 3 Aurelia)

        final PowerIconButton freeButton = (freeAnswers > 0)
                ? new PowerIconButton(powerIcon)
                : null;

        JPanel powerRow = null;

        if (freeButton != null) {

            JLabel powerName = new JLabel("WORD WISDOM");

            powerName.setFont(new Font("Arial", Font.BOLD, 18));

            powerName.setForeground(new Color(255, 215, 60));

            JLabel powerInfo = new JLabel(
                    freeAnswers + " left  -  press E or click the icon"
            );

            powerInfo.setFont(new Font("Arial", Font.PLAIN, 14));

            powerInfo.setForeground(new Color(190, 190, 190));

            JPanel powerText = new JPanel();

            powerText.setLayout(new BoxLayout(powerText, BoxLayout.Y_AXIS));

            powerText.setOpaque(false);

            powerText.add(powerName);

            powerText.add(Box.createVerticalStrut(2));

            powerText.add(powerInfo);

            powerRow = new JPanel();

            powerRow.setLayout(new BoxLayout(powerRow, BoxLayout.X_AXIS));

            powerRow.setOpaque(false);

            powerRow.setAlignmentX(Component.CENTER_ALIGNMENT);

            powerRow.add(freeButton);

            powerRow.add(Box.createHorizontalStrut(14));

            powerRow.add(powerText);
        }

        center.add(Box.createVerticalGlue());

        center.add(wordLabel);

        center.add(Box.createVerticalStrut(30));

        center.add(choices);

        if (freeButton != null) {

            center.add(Box.createVerticalStrut(16));

            center.add(powerRow);
        }

        center.add(Box.createVerticalGlue());

        // ---------- BOTTOM: TIMER + RESULT ----------

        final JLabel timeLabel = new JLabel(
                "TIME LEFT: " + (TIME_LIMIT_MS / 1000),
                SwingConstants.CENTER
        );

        timeLabel.setFont(new Font("Arial", Font.BOLD, 20));

        timeLabel.setForeground(yellow);

        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel bar = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(45, 45, 45));

                g2.fillRoundRect(
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        getHeight(),
                        getHeight()
                );

                double ratio =
                        timeLeftMs[0] / (double) TIME_LIMIT_MS;

                int fillWidth = (int) (getWidth() * ratio);

                Color barColor = ratio > 0.5
                        ? green
                        : (ratio > 0.3 ? yellow : red);

                g2.setColor(barColor);

                if (fillWidth > 0) {

                    g2.fillRoundRect(
                            0,
                            0,
                            fillWidth,
                            getHeight(),
                            getHeight(),
                            getHeight()
                    );
                }

                g2.dispose();
            }
        };

        bar.setOpaque(false);

        bar.setPreferredSize(new Dimension(100, 16));

        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));

        bar.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);

        resultLabel.setFont(new Font("Arial", Font.BOLD, 24));

        resultLabel.setForeground(Color.WHITE);

        resultLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel revealLabel = new JLabel(" ", SwingConstants.CENTER);

        revealLabel.setFont(new Font("Arial", Font.BOLD, 18));

        revealLabel.setForeground(new Color(220, 220, 220));

        revealLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel bottom = new JPanel();

        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        bottom.setOpaque(false);

        bottom.add(timeLabel);

        bottom.add(Box.createVerticalStrut(8));

        bottom.add(bar);

        bottom.add(Box.createVerticalStrut(10));

        bottom.add(resultLabel);

        bottom.add(revealLabel);

        root.add(top, BorderLayout.NORTH);

        root.add(center, BorderLayout.CENTER);

        root.add(bottom, BorderLayout.SOUTH);

        // ---------- ANSWER HANDLER ----------
        // chosen = -1 means the time is up.

        final java.util.function.IntConsumer onAnswer = chosen -> {

            if (submitted[0]) {
                return;
            }

            submitted[0] = true;

            if (countdown[0] != null) {
                countdown[0].stop();
            }

            boolean timeUp = chosen < 0;

            boolean correct = !timeUp
                    && options.get(chosen).equals(correctLetter);

            correctResult[0] = correct;
            
            // sound effect after answering pop up spelling questions.
            SoundEffects.play(correct ? "correct" : "wrong");
            

            for (int i = 0; i < buttons.size(); i++) {

                OptionButton b = buttons.get(i);

                b.setEnabled(false);

                if (options.get(i).equals(correctLetter)) {

                    b.setFill(new Color(30, 140, 50));

                } else if (i == chosen) {

                    b.setFill(new Color(170, 40, 40));
                }
            }

            // free answer button can't be clicked anymore
            if (freeButton != null) {

                freeButton.setEnabled(false);
            }

            // Show the complete word.
            wordLabel.setText(spaced(fullWord));

            if (correct) {

                wordLabel.setForeground(green);

                resultLabel.setForeground(green);

                resultLabel.setText(
                        usedFree[0]
                                ? "WORD WISDOM!  +5 POINTS"
                                : "CORRECT!  +5 POINTS"
                );

            } else {

                wordLabel.setForeground(yellow);

                resultLabel.setForeground(red);

                resultLabel.setText(
                        timeUp
                                ? "TIME'S UP!  -1 LIFE"
                                : "WRONG ANSWER!  -1 LIFE"
                );

                revealLabel.setText("The answer is: " + fullWord);
            }

            bar.repaint();

            Timer closeTimer = new Timer(
                    correct ? 1200 : 2000,
                    ev -> dialog.dispose()
            );

            closeTimer.setRepeats(false);

            closeTimer.start();
        };

        for (int i = 0; i < options.size(); i++) {

            final int index = i;

            OptionButton button = new OptionButton(options.get(i));

            button.addActionListener(e -> onAnswer.accept(index));

            buttons.add(button);

            choices.add(button);
        }

        // free answer: uses one and picks the right letter for the player
        if (freeButton != null) {

            freeButton.addActionListener(e -> {

                if (submitted[0] || freeAnswers <= 0) {
                    return;
                }

                freeAnswers--;

                usedFree[0] = true;

                onAnswer.accept(options.indexOf(correctLetter));
            });
        }

        // ---------- 10 SECOND COUNTDOWN ----------

        countdown[0] = new Timer(100, ev -> {

            timeLeftMs[0] -= 100;

            if (timeLeftMs[0] <= 0) {

                timeLeftMs[0] = 0;

                timeLabel.setText("TIME LEFT: 0");

                bar.repaint();

                onAnswer.accept(-1);

                return;
            }

            int seconds = (int) Math.ceil(timeLeftMs[0] / 1000.0);

            timeLabel.setText("TIME LEFT: " + seconds);

            timeLabel.setForeground(seconds <= 3 ? red : yellow);

            bar.repaint();
        });

        dialog.setContentPane(root);

        // a bit taller when the Word Wisdom icon is there
        dialog.setSize(640, freeButton != null ? 565 : 470);

        dialog.setLocationRelativeTo(parent);

        // ---------- MOUSE ONLY (+ E for Word Wisdom) ----------
        // While this popup is open, EVERY keyboard event is blocked
        // (SPACE, ENTER, arrow keys...). Only the mouse can answer.
        // The one exception is E: it uses Word Wisdom, same key as the
        // powers in Level1.
        final KeyEventDispatcher keyBlocker = keyEvent -> {

            if (freeButton != null
                    && keyEvent.getID() == KeyEvent.KEY_PRESSED
                    && keyEvent.getKeyCode() == KeyEvent.VK_E) {

                freeButton.doClick(0);
            }

            // true = key is consumed, the popup never reacts to other keys
            return true;
        };

        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(keyBlocker);

        countdown[0].start();

        try {

            // Blocks until the dialog is closed.
            dialog.setVisible(true);

        } finally {

            KeyboardFocusManager.getCurrentKeyboardFocusManager()
                    .removeKeyEventDispatcher(keyBlocker);

            countdown[0].stop();
        }

        return correctResult[0];
    }

    // =========================================
    // ANSWER BUTTON (BLACK POPUP STYLE)
    // Not focusable = the keyboard can never click it.
    // =========================================

    private static class OptionButton extends JButton {

        private Color fill = new Color(32, 32, 32);

        private boolean hover = false;

        OptionButton(String text) {

            super(text);

            setContentAreaFilled(false);

            setFocusPainted(false);

            setBorderPainted(false);

            // MOUSE ONLY: the button never gets keyboard focus,
            // so SPACE / ENTER cannot press it.
            setFocusable(false);

            setRequestFocusEnabled(false);

            // Remove the keyboard shortcuts of the button as well.
            getInputMap(JComponent.WHEN_FOCUSED).clear();

            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).clear();

            setFont(new Font("Arial", Font.BOLD, 40));

            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {

                    hover = true;

                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {

                    hover = false;

                    repaint();
                }
            });
        }

        void setFill(Color color) {

            fill = color;

            repaint();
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

            Color color = (hover && isEnabled())
                    ? new Color(62, 62, 62)
                    : fill;

            g2.setColor(color);

            g2.fillRoundRect(
                    0,
                    0,
                    getWidth(),
                    getHeight(),
                    20,
                    20
            );

            g2.setColor(new Color(95, 210, 95, 170));

            g2.drawRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    20,
                    20
            );

            g2.setFont(getFont());

            g2.setColor(Color.WHITE);

            FontMetrics fm = g2.getFontMetrics();

            int textX = (getWidth() - fm.stringWidth(getText())) / 2;

            int textY = (getHeight() - fm.getHeight()) / 2
                    + fm.getAscent();

            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }

    // =========================================
    // ROUND POWER ICON BUTTON (Word Wisdom)
    // same look as the power icon in Level1.
    // Not focusable = only a mouse click, or the E key
    // (handled in showDialog), can use it.
    // =========================================

    private static class PowerIconButton extends JButton {

        private final BufferedImage icon;

        private boolean hover = false;

        PowerIconButton(BufferedImage icon) {

            this.icon = icon;

            setContentAreaFilled(false);

            setFocusPainted(false);

            setBorderPainted(false);

            setFocusable(false);

            setRequestFocusEnabled(false);

            getInputMap(JComponent.WHEN_FOCUSED).clear();

            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).clear();

            setCursor(new Cursor(Cursor.HAND_CURSOR));

            Dimension size = new Dimension(86, 86);

            setPreferredSize(size);

            setMinimumSize(size);

            setMaximumSize(size);

            addMouseListener(new MouseAdapter() {

                @Override
                public void mouseEntered(MouseEvent e) {

                    hover = true;

                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {

                    hover = false;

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

            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int d = 76;

            int x = 3;

            int y = 8;

            if (!isEnabled()) {

                g2.setComposite(AlphaComposite.getInstance(
                        AlphaComposite.SRC_OVER, 0.4f));
            }

            // dark round base (a bit lighter on hover)
            g2.setColor(hover && isEnabled()
                    ? new Color(45, 45, 45)
                    : new Color(18, 18, 18));

            g2.fillOval(x, y, d, d);

            // icon, or a gold circle if the file is missing
            if (icon != null) {

                g2.drawImage(
                        icon,
                        x + (d - icon.getWidth()) / 2,
                        y + (d - icon.getHeight()) / 2,
                        null
                );

            } else {

                g2.setColor(new Color(255, 215, 60));

                g2.fillOval(x + 16, y + 16, d - 32, d - 32);
            }

            // gold ring
            g2.setStroke(new BasicStroke(3f));

            g2.setColor(new Color(255, 215, 60));

            g2.drawOval(x, y, d, d);

            // E key hint
            g2.setColor(new Color(0, 0, 0, 230));

            g2.fillOval(x + d - 20, y - 8, 24, 24);

            g2.setColor(Color.WHITE);

            g2.setFont(new Font("Arial", Font.BOLD, 14));

            FontMetrics fm = g2.getFontMetrics();

            g2.drawString(
                    "E",
                    x + d - 20 + (24 - fm.stringWidth("E")) / 2,
                    y - 8 + (24 - fm.getHeight()) / 2 + fm.getAscent()
            );

            g2.dispose();
        }
    }
}