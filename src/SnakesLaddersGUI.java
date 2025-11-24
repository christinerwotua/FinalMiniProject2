import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class SnakesLaddersGUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GameState gameState;
    private JPanel[][] tiles;
    private JLabel turnLabel;

    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color TILE_LIGHT = new Color(236, 240, 241);
    private static final Color TILE_DARK = new Color(189, 195, 199);

    public SnakesLaddersGUI() {
        setTitle("Snakes & Ladders Game");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        createWelcomePanel();

        add(mainPanel);
        cardLayout.show(mainPanel, "welcome");
    }

    private void createWelcomePanel() {
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.setBackground(new Color(44, 62, 80));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 20, 20, 20);

        JLabel title = new JLabel("🎲 Snakes & Ladders");
        title.setFont(new Font("Arial", Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        welcomePanel.add(title, gbc);

        gbc.gridy = 1;
        JLabel subtitle = new JLabel("Welcome to the Game");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 24));
        subtitle.setForeground(new Color(189, 195, 199));
        welcomePanel.add(subtitle, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(40, 20, 20, 20);
        JButton playButton = createStyledButton("Play Game", PRIMARY_COLOR);
        playButton.addActionListener(e -> showSetupPanel());
        welcomePanel.add(playButton, gbc);

        mainPanel.add(welcomePanel, "welcome");
    }

    private void showSetupPanel() {
        JPanel setupPanel = new JPanel(new GridBagLayout());
        setupPanel.setBackground(new Color(236, 240, 241));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel label = new JLabel("How many players?");
        label.setFont(new Font("Arial", Font.BOLD, 28));
        label.setForeground(new Color(44, 62, 80));
        setupPanel.add(label, gbc);

        gbc.gridy = 1;
        SpinnerModel model = new SpinnerNumberModel(2, 2, 6, 1);
        JSpinner playerCountSpinner = new JSpinner(model);
        playerCountSpinner.setFont(new Font("Arial", Font.PLAIN, 24));
        ((JSpinner.DefaultEditor) playerCountSpinner.getEditor()).getTextField().setEditable(false);
        JComponent editor = playerCountSpinner.getEditor();
        editor.setPreferredSize(new Dimension(100, 50));
        setupPanel.add(playerCountSpinner, gbc);

        gbc.gridy = 2;
        JButton nextButton = createStyledButton("Next", SUCCESS_COLOR);
        nextButton.addActionListener(e -> {
            int count = (Integer) playerCountSpinner.getValue();
            showPlayerNamesPanel(count);
        });
        setupPanel.add(nextButton, gbc);

        mainPanel.add(setupPanel, "setup");
        cardLayout.show(mainPanel, "setup");
    }

    private void showPlayerNamesPanel(int playerCount) {
        JPanel namesPanel = new JPanel(new GridBagLayout());
        namesPanel.setBackground(new Color(236, 240, 241));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("Enter Player Names");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(44, 62, 80));
        namesPanel.add(title, gbc);

        JTextField[] nameFields = new JTextField[playerCount];
        Color[] playerColors = {
                new Color(231, 76, 60),
                new Color(52, 152, 219),
                new Color(46, 204, 113),
                new Color(241, 196, 15),
                new Color(155, 89, 182),
                new Color(230, 126, 34)
        };

        for (int i = 0; i < playerCount; i++) {
            gbc.gridwidth = 1;
            gbc.gridy = i + 1;
            gbc.gridx = 0;
            JLabel playerLabel = new JLabel("Player " + (i + 1) + ":");
            playerLabel.setFont(new Font("Arial", Font.PLAIN, 20));
            playerLabel.setForeground(playerColors[i]);
            namesPanel.add(playerLabel, gbc);

            gbc.gridx = 1;
            nameFields[i] = new JTextField(15);
            nameFields[i].setFont(new Font("Arial", Font.PLAIN, 18));
            nameFields[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            namesPanel.add(nameFields[i], gbc);
        }

        gbc.gridx = 0;
        gbc.gridy = playerCount + 1;
        gbc.gridwidth = 2;
        JButton startButton = createStyledButton("Start Game", SUCCESS_COLOR);
        startButton.addActionListener(e -> {
            gameState = new GameState();
            for (int i = 0; i < nameFields.length; i++) {
                String name = nameFields[i].getText().trim();
                if (name.isEmpty()) name = "Player " + (i + 1);
                gameState.addPlayer(name, playerColors[i]);
            }
            showBoardPanel();
        });
        namesPanel.add(startButton, gbc);

        mainPanel.add(namesPanel, "names");
        cardLayout.show(mainPanel, "names");
    }

    private void showBoardPanel() {
        JPanel boardPanel = new JPanel(new BorderLayout(10, 10));
        boardPanel.setBackground(new Color(236, 240, 241));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top info panel
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        turnLabel = new JLabel("Current Turn: " + gameState.getCurrentPlayer().getName());
        turnLabel.setFont(new Font("Arial", Font.BOLD, 24));
        turnLabel.setForeground(gameState.getCurrentPlayer().getColor());
        infoPanel.add(turnLabel, BorderLayout.WEST);

        boardPanel.add(infoPanel, BorderLayout.NORTH);

        // Board panel with shadow effect
        JPanel boardContainer = new JPanel(new GridBagLayout());
        boardContainer.setBackground(new Color(236, 240, 241));

        JPanel board = new JPanel(new GridLayout(8, 8, 3, 3));
        board.setBackground(new Color(127, 140, 141));
        board.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(52, 73, 94), 3),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        tiles = new JPanel[8][8];

        for (int row = 7; row >= 0; row--) {
            boolean leftToRight = (7 - row) % 2 == 0;

            for (int col = 0; col < 8; col++) {
                int actualCol = leftToRight ? col : 7 - col;
                int tileNum = (7 - row) * 8 + col + 1;
                tiles[row][actualCol] = createTile(tileNum);
            }
        }

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board.add(tiles[i][j]);
            }
        }

        boardContainer.add(board);
        boardPanel.add(boardContainer, BorderLayout.CENTER);

        // Bottom control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JButton rollButton = createStyledButton("🎲 Roll Dice", SUCCESS_COLOR);
        rollButton.addActionListener(e -> {
            GameState.DiceResult result = gameState.rollDice();

            String color = result.isGreen ? "🟢 Green" : "🔴 Red";
            String direction = result.isGreen ? "forward" : "backward";

            JOptionPane.showMessageDialog(this,
                    "Dice: " + result.diceValue + " (" + color + ")\n" +
                            "Move " + direction + ": " + result.oldPosition + " → " + result.newPosition,
                    "Dice Roll",
                    JOptionPane.INFORMATION_MESSAGE);

            if (result.hasWon) {
                showWinnerPanel(gameState.getCurrentPlayer());
            } else {
                turnLabel.setText("Current Turn: " + gameState.getCurrentPlayer().getName());
                turnLabel.setForeground(gameState.getCurrentPlayer().getColor());
                updateBoard();
            }
        });

        JButton shortestPathButton = createStyledButton("⚡ Activate Shortest Path", PRIMARY_COLOR);
        shortestPathButton.addActionListener(e -> {
            if (gameState.canActivateShortestPath()) {
                gameState.activateShortestPath();
                JOptionPane.showMessageDialog(this,
                        "✅ Shortest path activated!\nNext roll will take you to tile 64!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "❌ You must be on a prime-numbered tile!\nCurrent position: " +
                                gameState.getCurrentPlayer().getPosition(),
                        "Cannot Activate",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        controlPanel.add(rollButton);
        controlPanel.add(shortestPathButton);

        boardPanel.add(controlPanel, BorderLayout.SOUTH);

        mainPanel.add(boardPanel, "board");
        cardLayout.show(mainPanel, "board");

        updateBoard();
    }

    private JPanel createTile(int number) {
        JPanel tile = new JPanel(new BorderLayout());

        if ((number / 8 + number % 8) % 2 == 0) {
            tile.setBackground(TILE_LIGHT);
        } else {
            tile.setBackground(TILE_DARK);
        }

        tile.setBorder(BorderFactory.createLineBorder(new Color(127, 140, 141), 1));

        JLabel numLabel = new JLabel(" " + number + " ");
        numLabel.setFont(new Font("Arial", Font.BOLD, 14));
        numLabel.setForeground(new Color(52, 73, 94));
        numLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        tile.add(numLabel, BorderLayout.NORTH);

        return tile;
    }

    private void updateBoard() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                tiles[i][j].removeAll();

                int row = 7 - i;
                boolean leftToRight = row % 2 == 0;
                int col = leftToRight ? j : 7 - j;
                int num = row * 8 + col + 1;

                JLabel numLabel = new JLabel(" " + num + " ");
                numLabel.setFont(new Font("Arial", Font.BOLD, 14));
                numLabel.setForeground(new Color(52, 73, 94));
                numLabel.setHorizontalAlignment(SwingConstants.RIGHT);
                tiles[i][j].add(numLabel, BorderLayout.NORTH);

                if ((num / 8 + num % 8) % 2 == 0) {
                    tiles[i][j].setBackground(TILE_LIGHT);
                } else {
                    tiles[i][j].setBackground(TILE_DARK);
                }

                // Highlight prime tiles
                if (gameState.getGraph().isPrime(num)) {
                    tiles[i][j].setBackground(new Color(255, 250, 205));
                }
            }
        }

        for (Player player : gameState.getPlayers()) {
            int pos = player.getPosition();

            int row = (pos - 1) / 8;
            boolean leftToRight = row % 2 == 0;
            int col = (pos - 1) % 8;
            if (!leftToRight) col = 7 - col;
            int displayRow = 7 - row;

            JPanel piecePanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int diameter = 30;
                    int x = (getWidth() - diameter) / 2;
                    int y = (getHeight() - diameter) / 2;

                    g2d.setColor(player.getColor());
                    g2d.fillOval(x, y, diameter, diameter);

                    g2d.setColor(player.getColor().darker());
                    g2d.setStroke(new BasicStroke(2));
                    g2d.drawOval(x, y, diameter, diameter);
                }
            };
            piecePanel.setOpaque(false);
            piecePanel.setPreferredSize(new Dimension(40, 40));
            piecePanel.setToolTipText(player.getName());

            tiles[displayRow][col].add(piecePanel, BorderLayout.CENTER);
        }

        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showWinnerPanel(Player winner) {
        JPanel winnerPanel = new JPanel(new GridBagLayout());
        winnerPanel.setBackground(new Color(46, 204, 113));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 20, 20, 20);

        JLabel winLabel = new JLabel("🎉 " + winner.getName() + " Wins! 🎉");
        winLabel.setFont(new Font("Arial", Font.BOLD, 42));
        winLabel.setForeground(Color.WHITE);
        winnerPanel.add(winLabel, gbc);

        gbc.gridy = 1;
        JLabel scoreLabel = new JLabel("Final Score: " + winner.getScore());
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 28));
        scoreLabel.setForeground(Color.WHITE);
        winnerPanel.add(scoreLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(40, 20, 20, 20);
        JButton playAgainButton = createStyledButton("Play Again", Color.WHITE);
        playAgainButton.setForeground(SUCCESS_COLOR);
        playAgainButton.addActionListener(e -> {
            mainPanel.removeAll();
            createWelcomePanel();
            cardLayout.show(mainPanel, "welcome");
        });
        winnerPanel.add(playAgainButton, gbc);

        mainPanel.add(winnerPanel, "winner");
        cardLayout.show(mainPanel, "winner");
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(250, 50));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SnakesLaddersGUI().setVisible(true);
        });
    }
}