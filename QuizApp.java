import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

public class QuizApp extends JFrame {

    // ─── Color Palette ───────────────────────────────────────────────────────
    private static final Color BG_DARK        = new Color(13,  17,  30);
    private static final Color BG_CARD        = new Color(22,  28,  48);
    private static final Color BG_CARD2       = new Color(30,  38,  62);
    private static final Color ACCENT_PURPLE  = new Color(138, 92, 246);
    private static final Color ACCENT_BLUE    = new Color(59, 130, 246);
    private static final Color ACCENT_CYAN    = new Color(34, 211, 238);
    private static final Color ACCENT_GREEN   = new Color(52, 211, 153);
    private static final Color ACCENT_PINK    = new Color(244, 114, 182);
    private static final Color TEXT_PRIMARY   = new Color(240, 240, 255);
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184);
    private static final Color RADIO_HOVER    = new Color(40,  50,  80);
    private static final Color RADIO_SELECTED = new Color(50,  40,  90);
    private static final Color CORRECT_GREEN  = new Color(34, 197, 94);
    private static final Color WRONG_RED      = new Color(239, 68, 68);

    // ─── Quiz Data ────────────────────────────────────────────────────────────
    private static final String[][] QUESTIONS = {
        {
            "What is the main purpose of the JVM (Java Virtual Machine)?",
            "To compile Java source code into bytecode",
            "To execute Java bytecode on any platform",
            "To manage Java database connections",
            "To provide a graphical interface for Java"
        },
        {
            "Which keyword is used to prevent a method from being overridden in Java?",
            "static", "abstract", "final", "private"
        },
        {
            "What does the acronym 'OOP' stand for?",
            "Object-Oriented Programming",
            "Online Operational Processing",
            "Open-source Object Protocol",
            "Optimized Output Processing"
        },
        {
            "Which data structure operates on a LIFO (Last In, First Out) principle?",
            "Queue", "Stack", "LinkedList", "Deque"
        },
        {
            "What is the time complexity of binary search on a sorted array?",
            "O(n)", "O(n²)", "O(log n)", "O(1)"
        },
        {
            "Which Java collection does NOT allow duplicate elements?",
            "ArrayList", "LinkedList", "HashSet", "Vector"
        },
        {
            "What is the output of: System.out.println(10 / 3) in Java?",
            "3.33", "3", "3.0", "Error"
        },
        {
            "Which HTTP method is typically used to UPDATE an existing resource in REST APIs?",
            "GET", "POST", "PUT", "DELETE"
        },
        {
            "In Java, which access modifier makes a member accessible only within its own class?",
            "public", "protected", "default", "private"
        },
        {
            "Which design pattern ensures a class has only one instance?",
            "Factory", "Observer", "Singleton", "Decorator"
        }
    };

    private static final int[] CORRECT_ANSWERS = {1, 2, 0, 1, 2, 2, 1, 2, 3, 2};

    // ─── State ────────────────────────────────────────────────────────────────
    private int currentQuestion = 0;
    private int[] userAnswers;
    private boolean quizFinished = false;

    // ─── UI Components ────────────────────────────────────────────────────────
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JPanel quizPanel;
    private JPanel resultsPanel;

    private JLabel questionNumberLabel;
    private JLabel progressLabel;
    private JProgressBar progressBar;
    private JLabel questionLabel;
    private CustomRadioPanel[] optionPanels;
    private ButtonGroup buttonGroup;
    private JButton prevButton;
    private JButton nextButton;
    private JButton finishButton;

    private JLabel scoreCircleLabel;
    private JLabel scoreMessageLabel;
    private JLabel scoreDetailLabel;
    private JPanel resultsBreakdownPanel;

    public QuizApp() {
        userAnswers = new int[QUESTIONS.length];
        java.util.Arrays.fill(userAnswers, -1);

        setTitle("QuizMaster Pro");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(780, 600));
        setPreferredSize(new Dimension(860, 660));
        setResizable(true);
        setBackground(BG_DARK);
        setIconImage(createAppIcon());

        buildUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUI() {
        cardLayout = new CardLayout();
        mainPanel  = new JPanel(cardLayout);
        mainPanel.setBackground(BG_DARK);

        quizPanel    = buildQuizPanel();
        resultsPanel = buildResultsPanel();

        mainPanel.add(quizPanel,    "quiz");
        mainPanel.add(resultsPanel, "results");

        setContentPane(mainPanel);
        loadQuestion(0);
    }

    private JPanel buildQuizPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(18, 10, 35));
        root.setLayout(new BorderLayout());
        root.setBorder(new EmptyBorder(30, 40, 30, 40));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel("QuizMaster Pro");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(ACCENT_PURPLE);

        questionNumberLabel = new JLabel("Question 1 / " + QUESTIONS.length);
        questionNumberLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        questionNumberLabel.setForeground(TEXT_SECONDARY);
        questionNumberLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(titleLabel,          BorderLayout.WEST);
        header.add(questionNumberLabel, BorderLayout.EAST);

        JPanel progressPanel = new JPanel(new BorderLayout(0, 6));
        progressPanel.setOpaque(false);
        progressPanel.setBorder(new EmptyBorder(0, 0, 22, 0));

        progressLabel = new JLabel("0% Complete");
        progressLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        progressLabel.setForeground(TEXT_SECONDARY);

        progressBar = new GradientProgressBar();
        progressBar.setMinimum(0);
        progressBar.setMaximum(QUESTIONS.length);
        progressBar.setValue(0);
        progressBar.setPreferredSize(new Dimension(0, 8));

        progressPanel.add(progressLabel, BorderLayout.NORTH);
        progressPanel.add(progressBar,   BorderLayout.CENTER);

        JPanel questionCard = new RoundedPanel(18, BG_CARD);
        questionCard.setLayout(new BorderLayout());
        questionCard.setBorder(new EmptyBorder(26, 28, 26, 28));

        questionLabel = new JLabel("<html><body style='width:480px'></body></html>");
        questionLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        questionLabel.setForeground(TEXT_PRIMARY);
        questionLabel.setBorder(new EmptyBorder(0, 0, 20, 0));

        optionPanels  = new CustomRadioPanel[4];
        buttonGroup   = new ButtonGroup();
        JPanel optionsGrid = new JPanel(new GridLayout(4, 1, 0, 10));
        optionsGrid.setOpaque(false);

        String[] optLetters = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            optionPanels[i] = new CustomRadioPanel(optLetters[i], "", i);
            optionPanels[i].addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e)  { selectOption(idx); }
                @Override public void mouseEntered(MouseEvent e)  { if (!optionPanels[idx].isSelected()) optionPanels[idx].setHovered(true); }
                @Override public void mouseExited(MouseEvent e)   { optionPanels[idx].setHovered(false); }
            });
            optionsGrid.add(optionPanels[i]);
            buttonGroup.add(optionPanels[i].radioButton);
        }

        questionCard.add(questionLabel, BorderLayout.NORTH);
        questionCard.add(optionsGrid,   BorderLayout.CENTER);

        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setOpaque(false);
        navPanel.setBorder(new EmptyBorder(22, 0, 0, 0));

        prevButton   = createNavButton("← Previous", BG_CARD2, TEXT_SECONDARY, ACCENT_BLUE);
        nextButton   = createNavButton("Next →",     ACCENT_PURPLE, Color.WHITE, ACCENT_BLUE);
        finishButton = createNavButton("🏁 Finish",  ACCENT_GREEN, Color.WHITE, CORRECT_GREEN);
        finishButton.setVisible(false);

        prevButton.addActionListener(e   -> navigateTo(currentQuestion - 1));
        nextButton.addActionListener(e   -> navigateTo(currentQuestion + 1));
        finishButton.addActionListener(e -> showResults());

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setOpaque(false);
        rightBtns.add(nextButton);
        rightBtns.add(finishButton);

        navPanel.add(prevButton, BorderLayout.WEST);
        navPanel.add(rightBtns, BorderLayout.EAST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(progressPanel);
        center.add(questionCard);
        center.add(navPanel);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildResultsPanel() {
        JPanel root = new GradientPanel(BG_DARK, new Color(18, 10, 35));
        root.setLayout(new BorderLayout());
        root.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Quiz Complete! 🎉");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(ACCENT_PURPLE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setBorder(new EmptyBorder(0, 0, 20, 0));

        JPanel scoreCard = new RoundedPanel(20, BG_CARD);
        scoreCard.setLayout(new BorderLayout(20, 20));
        scoreCard.setBorder(new EmptyBorder(30, 30, 30, 30));

        scoreCircleLabel = new JLabel();
        scoreCircleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        scoreMessageLabel = new JLabel("", SwingConstants.CENTER);
        scoreMessageLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        scoreMessageLabel.setForeground(TEXT_PRIMARY);

        scoreDetailLabel = new JLabel("", SwingConstants.CENTER);
        scoreDetailLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        scoreDetailLabel.setForeground(TEXT_SECONDARY);

        JPanel scoreInfo = new JPanel();
        scoreInfo.setOpaque(false);
        scoreInfo.setLayout(new BoxLayout(scoreInfo, BoxLayout.Y_AXIS));
        scoreInfo.add(Box.createVerticalStrut(10));
        scoreInfo.add(scoreCircleLabel);
        scoreInfo.add(Box.createVerticalStrut(16));
        scoreInfo.add(scoreMessageLabel);
        scoreInfo.add(Box.createVerticalStrut(6));
        scoreInfo.add(scoreDetailLabel);
        scoreInfo.add(Box.createVerticalStrut(10));

        resultsBreakdownPanel = new JPanel();
        resultsBreakdownPanel.setOpaque(false);
        resultsBreakdownPanel.setLayout(new BoxLayout(resultsBreakdownPanel, BoxLayout.Y_AXIS));

        JScrollPane scrollPane = new JScrollPane(resultsBreakdownPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setPreferredSize(new Dimension(0, 240));
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        styleScrollBar(scrollPane.getVerticalScrollBar());

        scoreCard.add(scoreInfo,  BorderLayout.NORTH);
        scoreCard.add(scrollPane, BorderLayout.CENTER);

        JButton replayButton = createNavButton("↺  Play Again", ACCENT_PURPLE, Color.WHITE, ACCENT_BLUE);
        replayButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        replayButton.addActionListener(e -> restartQuiz());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        btnPanel.add(replayButton);

        root.add(title,     BorderLayout.NORTH);
        root.add(scoreCard, BorderLayout.CENTER);
        root.add(btnPanel,  BorderLayout.SOUTH);
        return root;
    }

    private void loadQuestion(int index) {
        currentQuestion = index;
        String[] q = QUESTIONS[index];

        questionNumberLabel.setText("Question " + (index + 1) + " / " + QUESTIONS.length);
        questionLabel.setText("<html><body style='width:480px; line-height:1.4'>" + q[0] + "</body></html>");

        for (int i = 0; i < 4; i++) {
            optionPanels[i].setText(q[i + 1]);
            optionPanels[i].setSelected(false);
            optionPanels[i].setHovered(false);
            optionPanels[i].setAnswerState(CustomRadioPanel.STATE_NORMAL);
        }

        if (userAnswers[index] != -1) {
            optionPanels[userAnswers[index]].setSelected(true);
        }

        int answered = 0;
        for (int a : userAnswers) if (a != -1) answered++;
        int pct = (int) Math.round((double) answered / QUESTIONS.length * 100);
        progressBar.setValue(answered);
        progressLabel.setText(pct + "% Complete  ·  " + answered + " of " + QUESTIONS.length + " answered");

        prevButton.setEnabled(index > 0);
        prevButton.setForeground(index > 0 ? TEXT_SECONDARY : new Color(80, 90, 120));

        boolean isLast = (index == QUESTIONS.length - 1);
        nextButton.setVisible(!isLast);
        finishButton.setVisible(isLast);

        quizPanel.revalidate();
        quizPanel.repaint();
    }

    private void selectOption(int optIdx) {
        userAnswers[currentQuestion] = optIdx;
        for (int i = 0; i < 4; i++) {
            optionPanels[i].setSelected(i == optIdx);
            optionPanels[i].setHovered(false);
        }
        int answered = 0;
        for (int a : userAnswers) if (a != -1) answered++;
        int pct = (int) Math.round((double) answered / QUESTIONS.length * 100);
        progressBar.setValue(answered);
        progressLabel.setText(pct + "% Complete  ·  " + answered + " of " + QUESTIONS.length + " answered");
        progressBar.repaint();
    }

    private void navigateTo(int index) {
        if (index < 0 || index >= QUESTIONS.length) return;
        loadQuestion(index);
    }

    private void showResults() {
        quizFinished = true;
        int score = 0;
        for (int i = 0; i < QUESTIONS.length; i++) {
            if (userAnswers[i] == CORRECT_ANSWERS[i]) score++;
        }

        int finalScore = score;
        scoreCircleLabel.setIcon(createScoreCircleIcon(finalScore, QUESTIONS.length));

        String msg; Color msgColor;
        if      (finalScore == QUESTIONS.length)                    { msg = "Perfect Score! 🌟";   msgColor = ACCENT_CYAN;   }
        else if (finalScore >= (int)(QUESTIONS.length * 0.8))       { msg = "Excellent Work! 🎯";  msgColor = ACCENT_GREEN;  }
        else if (finalScore >= (int)(QUESTIONS.length * 0.6))       { msg = "Good Job! 👍";         msgColor = ACCENT_BLUE;   }
        else if (finalScore >= (int)(QUESTIONS.length * 0.4))       { msg = "Keep Practicing! 💪"; msgColor = ACCENT_PURPLE; }
        else                                                         { msg = "Don't Give Up! 🔥";   msgColor = ACCENT_PINK;   }

        scoreMessageLabel.setText(msg);
        scoreMessageLabel.setForeground(msgColor);
        scoreDetailLabel.setText("You scored " + finalScore + " out of " + QUESTIONS.length + " questions correctly.");

        resultsBreakdownPanel.removeAll();
        resultsBreakdownPanel.add(Box.createVerticalStrut(10));
        for (int i = 0; i < QUESTIONS.length; i++) {
            boolean correct = userAnswers[i] == CORRECT_ANSWERS[i];
            boolean skipped = userAnswers[i] == -1;
            resultsBreakdownPanel.add(buildBreakdownRow(i, correct, skipped));
            resultsBreakdownPanel.add(Box.createVerticalStrut(8));
        }

        cardLayout.show(mainPanel, "results");
    }

    private JPanel buildBreakdownRow(int qIdx, boolean correct, boolean skipped) {
        JPanel row = new RoundedPanel(10, BG_CARD2);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 14, 10, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        String icon = skipped ? "—" : (correct ? "✓" : "✗");
        Color iconColor = skipped ? TEXT_SECONDARY : (correct ? CORRECT_GREEN : WRONG_RED);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        iconLabel.setForeground(iconColor);
        iconLabel.setPreferredSize(new Dimension(24, 24));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        String qText = QUESTIONS[qIdx][0];
        if (qText.length() > 60) qText = qText.substring(0, 57) + "…";
        JLabel qLabel = new JLabel("<html><b>Q" + (qIdx + 1) + ".</b> " + qText + "</html>");
        qLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        qLabel.setForeground(TEXT_PRIMARY);

        String ansText; Color ansColor;
        if (skipped) {
            ansText = "Skipped"; ansColor = TEXT_SECONDARY;
        } else if (correct) {
            ansText = "✓ " + QUESTIONS[qIdx][CORRECT_ANSWERS[qIdx] + 1]; ansColor = CORRECT_GREEN;
        } else {
            String ua = QUESTIONS[qIdx][userAnswers[qIdx] + 1];
            String ca = QUESTIONS[qIdx][CORRECT_ANSWERS[qIdx] + 1];
            ansText = "✗ You: " + ua + "  |  Correct: " + ca; ansColor = WRONG_RED;
        }
        if (ansText.length() > 65) ansText = ansText.substring(0, 62) + "…";
        JLabel ansLabel = new JLabel(ansText);
        ansLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        ansLabel.setForeground(ansColor);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(qLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(ansLabel);

        row.add(iconLabel,  BorderLayout.WEST);
        row.add(textPanel, BorderLayout.CENTER);
        return row;
    }

    private void restartQuiz() {
        userAnswers = new int[QUESTIONS.length];
        java.util.Arrays.fill(userAnswers, -1);
        quizFinished = false;
        loadQuestion(0);
        cardLayout.show(mainPanel, "quiz");
    }

    private JButton createNavButton(String text, Color bg, Color fg, Color hoverBg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 24, 10, 24));
        return btn;
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { thumbColor = new Color(80, 80, 120); trackColor = BG_CARD; }
            @Override protected JButton createDecreaseButton(int o) { return createZeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return createZeroButton(); }
            private JButton createZeroButton() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b; }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y, r.width - 4, r.height, 8, 8);
                g2.dispose();
            }
        });
        bar.setBackground(BG_CARD);
    }

    private Image createAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ACCENT_PURPLE);
        g2.fillOval(4, 4, 56, 56);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 32));
        FontMetrics fm = g2.getFontMetrics();
        String t = "Q";
        g2.drawString(t, (64 - fm.stringWidth(t)) / 2, (64 - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
        return img;
    }

    private Icon createScoreCircleIcon(int score, int total) {
        int size = 140;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(BG_CARD2);
        g2.fillOval(0, 0, size, size);
        double pct = (double) score / total;
        Color arcColor = pct >= 0.8 ? ACCENT_GREEN : (pct >= 0.6 ? ACCENT_BLUE : (pct >= 0.4 ? ACCENT_PURPLE : ACCENT_PINK));
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(40, 40, 70));
        g2.drawOval(10, 10, size - 20, size - 20);
        g2.setColor(arcColor);
        g2.drawArc(10, 10, size - 20, size - 20, 90, -(int)(360 * pct));
        g2.setColor(TEXT_PRIMARY);
        g2.setFont(new Font("SansSerif", Font.BOLD, 34));
        String sc = String.valueOf(score);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(sc, (size - fm.stringWidth(sc)) / 2, size / 2 - 2 + fm.getAscent() / 2 - 8);
        g2.setColor(TEXT_SECONDARY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        fm = g2.getFontMetrics();
        String sub = "/ " + total;
        g2.drawString(sub, (size - fm.stringWidth(sub)) / 2, size / 2 + fm.getAscent() + 6);
        g2.dispose();
        return new ImageIcon(img);
    }

    // ─── Custom Components ────────────────────────────────────────────────────

    static class CustomRadioPanel extends JPanel {
        static final int STATE_NORMAL  = 0;
        static final int STATE_CORRECT = 1;
        static final int STATE_WRONG   = 2;

        JRadioButton radioButton;
        private JLabel letterLabel;
        private JLabel textLabel;
        private boolean hovered  = false;
        private boolean selected = false;
        private int answerState  = STATE_NORMAL;

        private static final Color[] LETTER_COLORS = {ACCENT_PURPLE, ACCENT_BLUE, ACCENT_CYAN, ACCENT_PINK};

        CustomRadioPanel(String letter, String text, int idx) {
            setLayout(new BorderLayout(14, 0));
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(2, 2, 2, 2));
            setPreferredSize(new Dimension(0, 56));

            radioButton = new JRadioButton();
            radioButton.setVisible(false);

            letterLabel = new JLabel(letter);
            letterLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
            letterLabel.setForeground(LETTER_COLORS[idx % LETTER_COLORS.length]);
            letterLabel.setHorizontalAlignment(SwingConstants.CENTER);
            letterLabel.setPreferredSize(new Dimension(32, 32));

            textLabel = new JLabel(text);
            textLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
            textLabel.setForeground(TEXT_PRIMARY);

            JPanel inner = new JPanel(new BorderLayout(12, 0));
            inner.setOpaque(false);
            inner.setBorder(new EmptyBorder(10, 16, 10, 16));
            inner.add(letterLabel, BorderLayout.WEST);
            inner.add(textLabel,   BorderLayout.CENTER);
            add(inner, BorderLayout.CENTER);
        }

        void setText(String t)           { textLabel.setText(t); }
        void setSelected(boolean s)      { selected = s; radioButton.setSelected(s); repaint(); }
        boolean isSelected()             { return selected; }
        void setHovered(boolean h)       { hovered = h; repaint(); }
        void setAnswerState(int state)   { answerState = state; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg, border;
            if      (answerState == STATE_CORRECT) { bg = new Color(34, 197,  94, 40); border = CORRECT_GREEN;          }
            else if (answerState == STATE_WRONG)   { bg = new Color(239, 68,  68, 40); border = WRONG_RED;              }
            else if (selected)                     { bg = RADIO_SELECTED;              border = ACCENT_PURPLE;           }
            else if (hovered)                      { bg = RADIO_HOVER;                 border = ACCENT_BLUE;             }
            else                                   { bg = BG_CARD2;                    border = new Color(50, 60, 90);   }

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(selected || hovered || answerState != STATE_NORMAL ? 2f : 1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            int cy = getHeight() / 2;
            int cx = getWidth() - 22;
            g2.setColor(selected ? ACCENT_PURPLE : border);
            g2.fillOval(cx - 8, cy - 8, 16, 16);
            if (selected) { g2.setColor(Color.WHITE); g2.fillOval(cx - 4, cy - 4, 8, 8); }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class GradientPanel extends JPanel {
        private Color c1, c2;
        GradientPanel(Color c1, Color c2) { this.c1 = c1; this.c2 = c2; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    static class RoundedPanel extends JPanel {
        private int radius; private Color bg;
        RoundedPanel(int radius, Color bg) { this.radius = radius; this.bg = bg; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
        }
    }

    static class GradientProgressBar extends JProgressBar {
        GradientProgressBar() { setOpaque(false); setBorderPainted(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(40, 50, 80));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            int fill = (int)((double) getValue() / getMaximum() * getWidth());
            if (fill > 0) {
                g2.setPaint(new GradientPaint(0, 0, ACCENT_PURPLE, fill, 0, ACCENT_CYAN));
                g2.fillRoundRect(0, 0, fill, getHeight(), getHeight(), getHeight());
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(QuizApp::new);
    }
}
