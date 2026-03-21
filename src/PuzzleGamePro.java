// File: src/PuzzleGamePro.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class PuzzleGamePro extends JFrame {
    private int rows = 3, cols = 3;
    private JPanel board;
    private ArrayList<PuzzlePiece> pieces;
    private PuzzlePiece selectedPiece = null;
    private int timerSeconds = 0;
    private JLabel timerLabel;
    // private Timer gameTimer = new Timer();
    private java.util.Timer gameTimer = new java.util.Timer();
    private boolean gameWon = false;
    private JComboBox<String> imageSelector;
    private JComboBox<String> difficultySelector;
    private boolean isDarkMode = false;
    private Color lightBg = new Color(255, 204, 255);
    private Color darkBg = new Color(51, 0, 51);

    private JPanel mainMenuPanel;
    private JLabel footerLabel;
    private java.util.Timer backgroundColorTimer;

    public PuzzleGamePro() {
        setTitle("\uD83E\uDDE9 Puzzle Game Pro");
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        setLayout(new BorderLayout());

        createMainMenu();
        startBackgroundAnimation();
        setVisible(true);
    }

    public void playSound(String soundFileName) {
        try {
            File soundFile = new File("sounds/" + soundFileName); // Adjust path as needed
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (Exception e) {
            System.out.println("Error playing sound: " + e.getMessage());
        }
    }

    private void startBackgroundAnimation() {
        backgroundColorTimer = new java.util.Timer();
        backgroundColorTimer.scheduleAtFixedRate(new TimerTask() {
            float hue = 0;

            public void run() {
                hue += 0.01f;
                if (hue > 1)
                    hue = 0;
                Color animatedBg = Color.getHSBColor(hue, 0.3f, 1f);
                SwingUtilities.invokeLater(() -> {
                    if (mainMenuPanel != null)
                        mainMenuPanel.setBackground(animatedBg);
                    getContentPane().setBackground(animatedBg);
                    if (board != null)
                        board.setBackground(animatedBg);
                });
            }
        }, 0, 100);
    }

    private void createMainMenu() {
        mainMenuPanel = new JPanel();
        mainMenuPanel.setLayout(new BoxLayout(mainMenuPanel, BoxLayout.Y_AXIS));
        mainMenuPanel.setBackground(lightBg);
        mainMenuPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel title = new JLabel("\uD83E\uDDE9 Puzzle Game Pro") {
            int y = 0;
            boolean goingDown = true;
            java.util.Timer titleTimer = new java.util.Timer();
            {
                setFont(new Font("Comic Sans MS", Font.BOLD, 34));
                setForeground(new Color(102, 0, 204));
                setHorizontalAlignment(SwingConstants.CENTER);
                setAlignmentX(Component.CENTER_ALIGNMENT);
                titleTimer.scheduleAtFixedRate(new TimerTask() {
                    public void run() {
                        SwingUtilities.invokeLater(() -> {
                            y += goingDown ? 1 : -1;
                            if (y > 10 || y < -10)
                                goingDown = !goingDown;
                            setBorder(BorderFactory.createEmptyBorder(y, 0, 0, 0));
                        });
                    }
                }, 0, 50);
            }
        };

        difficultySelector = new JComboBox<>(new String[] { "Easy (3x3)", "Medium (4x4)", "Hard (5x5)" });
        difficultySelector.setMaximumSize(new Dimension(200, 30));
        difficultySelector.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startButton = new JButton("▶️ Start Game");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.addActionListener(e -> {
            playSound("start.wav");
            getContentPane().removeAll();
            initGame();
            revalidate();
            repaint();
        });

        JButton modeToggle = new JButton("🌙 Toggle Theme");
        modeToggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        modeToggle.addActionListener(e -> toggleMode());

        footerLabel = new JLabel("✨ Prepared by Drishti Jain ✨") {
            float hue = 0;
            java.util.Timer footerTimer = new java.util.Timer();
            {
                setFont(new Font("Segoe UI", Font.ITALIC, 14));
                setAlignmentX(Component.CENTER_ALIGNMENT);
                footerTimer.scheduleAtFixedRate(new TimerTask() {
                    public void run() {
                        hue += 0.02f;
                        if (hue > 1)
                            hue = 0;
                        Color color = Color.getHSBColor(hue, 0.5f, 1);
                        SwingUtilities.invokeLater(() -> setForeground(color));
                    }
                }, 0, 100);
            }
        };

        mainMenuPanel.add(title);
        mainMenuPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        mainMenuPanel.add(new JLabel("Select Difficulty:"));
        mainMenuPanel.add(difficultySelector);
        mainMenuPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        mainMenuPanel.add(startButton);
        mainMenuPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainMenuPanel.add(modeToggle);
        mainMenuPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        mainMenuPanel.add(footerLabel);

        add(mainMenuPanel, BorderLayout.CENTER);
    }

    private void startAnimation() {
        java.util.Timer animationTimer = new java.util.Timer();
        animationTimer.scheduleAtFixedRate(new TimerTask() {
            int bounceY = 0;
            boolean goingDown = true;
            float hue = 0;

            public void run() {
                bounceY += goingDown ? 1 : -1;
                if (bounceY > 20)
                    goingDown = false;
                if (bounceY < 0)
                    goingDown = true;

                hue += 0.01f;
                if (hue > 1f)
                    hue = 0f;

                Color footerColor = Color.getHSBColor(hue, 1.0f, 1.0f);

                SwingUtilities.invokeLater(() -> {
                    footerLabel.setForeground(footerColor);
                    footerLabel.setBorder(BorderFactory.createEmptyBorder(bounceY, 0, 0, 0));
                });
            }
        }, 0, 100);
    }

    private void initGame() {
        getContentPane().setBackground(lightBg);
        updateDifficulty();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(lightBg);

        timerLabel = new JLabel("⏱ Time: 0s");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timerLabel.setForeground(new Color(102, 0, 204));

        imageSelector = new JComboBox<>(
                ImageUtils.getImageListByDifficulty((String) difficultySelector.getSelectedItem()));

        JButton resetButton = new JButton("🔁 Reset");
        resetButton.addActionListener(e -> startGame());

        JButton shuffleButton = new JButton("🔀 Shuffle");
        shuffleButton.addActionListener(e -> shufflePieces());

        JButton previewBtn = new JButton("👁️ Preview");
        previewBtn.addActionListener(e -> previewImage());

        JButton backBtn = new JButton("🔙 Menu");
        backBtn.addActionListener(e -> {
            getContentPane().removeAll();
            createMainMenu();
            revalidate();
            repaint();
        });

        JPanel controls = new JPanel();
        controls.add(new JLabel("Choose Image:"));
        controls.add(imageSelector);
        controls.add(resetButton);
        controls.add(shuffleButton);
        controls.add(previewBtn);
        controls.add(backBtn);

        topPanel.add(timerLabel, BorderLayout.NORTH);
        topPanel.add(controls, BorderLayout.CENTER);

        board = new JPanel();
        board.setLayout(new GridLayout(rows, cols, 0, 0));
        board.setBackground(lightBg);

        add(topPanel, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);

        // Resize listener for responsive UI
        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) {
                if (pieces != null && !pieces.isEmpty()) {
                    redrawBoard();
                }
            }
        });

        startGame();
    }

    private void startGame() {
        try {
            gameWon = false;
            board.setLayout(new GridLayout(rows, cols, 0, 0));
            String selectedImage = (String) imageSelector.getSelectedItem();
            BufferedImage image = ImageUtils.loadSelectedImage(selectedImage);
            pieces = ImageUtils.splitImage(image, rows, cols);
            board.removeAll();

            for (PuzzlePiece piece : pieces) {
                addPieceToBoard(piece);
            }

            startTimer();
            board.revalidate();
            board.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load image: " + e.getMessage());
        }
    }

    private void addPieceToBoard(PuzzlePiece piece) {
        int pieceWidth = board.getWidth() / cols;
        int pieceHeight = board.getHeight() / rows;
        Image scaledImage = piece.image.getScaledInstance(pieceWidth, pieceHeight, Image.SCALE_SMOOTH);
        JLabel label = new JLabel(new ImageIcon(scaledImage));
        label.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        label.setOpaque(true);
        label.setBackground(Color.WHITE);

        label.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                selectedPiece = piece;
            }

            public void mouseReleased(MouseEvent e) {
                Component c = board.getComponentAt(e.getPoint());
                if (c instanceof JLabel && selectedPiece != null) {
                    int fromIndex = pieces.indexOf(selectedPiece);
                    int toIndex = board.getComponentZOrder(c);
                    PuzzlePiece other = pieces.get(toIndex);
                    pieces.set(fromIndex, other);
                    pieces.set(toIndex, selectedPiece);
                    selectedPiece = null;
                    redrawBoard();
                    if (checkWin() && !gameWon) {
                        gameWon = true;
                        if (gameTimer != null)
                            gameTimer.cancel();
                        playSound("win.wav");
                        JOptionPane.showMessageDialog(board, "🎉 You nailed it in " + timerSeconds + " seconds!");
                    }
                }
            }
        });

        board.add(label);
    }

    private void redrawBoard() {
        board.removeAll();
        for (PuzzlePiece piece : pieces) {
            addPieceToBoard(piece);
        }
        board.revalidate();
        board.repaint();
    }

    private void shufflePieces() {
        Collections.shuffle(pieces);
        redrawBoard();
    }

    private void previewImage() {
        try {
            String selectedImage = (String) imageSelector.getSelectedItem();
            BufferedImage fullImage = ImageUtils.loadSelectedImage(selectedImage);
            JLabel label = new JLabel(new ImageIcon(fullImage));
            JOptionPane.showMessageDialog(this, label, "Full Image", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Preview failed");
        }
    }

    private void toggleMode() {
        isDarkMode = !isDarkMode;
        Color bg = isDarkMode ? darkBg : lightBg;
        getContentPane().setBackground(bg);
        if (board != null)
            board.setBackground(bg);
        if (mainMenuPanel != null)
            mainMenuPanel.setBackground(bg);
    }

    private void updateDifficulty() {
        String level = (String) difficultySelector.getSelectedItem();
        if (level.contains("3x3")) {
            rows = cols = 3;
        } else if (level.contains("4x4")) {
            rows = cols = 4;
        } else if (level.contains("5x5")) {
            rows = cols = 5;
        }
    }

    private void startTimer() {
        timerSeconds = 0;
        timerLabel.setText("Time: 0s");
        if (gameTimer != null)
            gameTimer.cancel();

        gameTimer = new java.util.Timer();

        gameTimer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                timerSeconds++;
                SwingUtilities.invokeLater(() -> timerLabel.setText("⏱ Time: " + timerSeconds + "s"));
            }
        }, 1000, 1000);
    }

    private boolean checkWin() {
        for (int i = 0; i < pieces.size(); i++) {
            PuzzlePiece piece = pieces.get(i);
            int row = i / cols;
            int col = i % cols;
            if (piece.correctRow != row || piece.correctCol != col)
                return false;
        }
        return true;
    }

    private void showLandingPage() {
        JPanel landingPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image bg = new ImageIcon("images/easy/landing_background.png").getImage();
                g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
            }
        };
        landingPanel.setLayout(null);

        JLabel title = new JLabel("🧩 Puzzle Game Pro", SwingConstants.CENTER);
        title.setBounds(200, 30, 400, 60);
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        landingPanel.add(title);

        JLabel diffLabel = new JLabel("Select Difficulty:");
        diffLabel.setBounds(300, 110, 200, 30);
        diffLabel.setForeground(Color.WHITE);
        landingPanel.add(diffLabel);

        difficultySelector = new JComboBox<>(new String[] { "Easy (3x3)", "Medium (4x4)", "Hard (5x5)" });
        difficultySelector.setBounds(300, 140, 200, 30);
        landingPanel.add(difficultySelector);

        JButton startButton = new JButton("Start Game");
        startButton.setBounds(300, 190, 200, 45);
        styleButton(startButton);
        startButton.addActionListener(e -> {
            updateDifficulty(); // sets rows & cols based on dropdown
            getContentPane().removeAll(); // remove landing panel
            initGame(); // setup game
            revalidate(); // refresh layout
            repaint(); // repaint window
        });
        landingPanel.add(startButton);

        JButton modeToggle = new JButton("🌙 Toggle Theme");
        modeToggle.setBounds(300, 245, 200, 40);
        styleButton(modeToggle);
        modeToggle.addActionListener(e -> toggleMode());
        landingPanel.add(modeToggle);

        footerLabel = new JLabel("✨ Prepared by Drishti Jain ✨", SwingConstants.CENTER);
        footerLabel.setBounds(250, 500, 300, 30);
        footerLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        footerLabel.setForeground(Color.CYAN);
        landingPanel.add(footerLabel);
        startFooterAnimation();

        // Add this panel to main JFrame
        getContentPane().add(landingPanel);
        revalidate();
        repaint();
    }

    private void startFooterAnimation() {
        java.util.Timer footerTimer = new java.util.Timer();
        footerTimer.scheduleAtFixedRate(new TimerTask() {
            float hue = 0;

            public void run() {
                hue += 0.02f;
                if (hue > 1)
                    hue = 0;
                Color color = Color.getHSBColor(hue, 0.6f, 1);
                SwingUtilities.invokeLater(() -> footerLabel.setForeground(color));
            }
        }, 0, 100);
    }

    

    private void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(new Color(0, 102, 204));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        PuzzleGamePro game = new PuzzleGamePro();
        game.showLandingPage();  // <- now using same frame!
        game.setVisible(true);
    });
    }
}
