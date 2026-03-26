import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Random;

public class Battleship extends JFrame {
    private static final int BOARD_SIZE = 10;
    private static final int[] SHIP_LENGTHS = {2, 3, 3, 4, 5};
    private int[][] board = new int[BOARD_SIZE][BOARD_SIZE];
    private boolean[][] hit = new boolean[BOARD_SIZE][BOARD_SIZE];
    private int[] shipHits = new int[SHIP_LENGTHS.length];
    private int missCounter = 0;
    private int strikeCounter = 0;
    private int totalMiss = 0;
    private int totalHit = 0;
    private JButton[][] buttons = new JButton[BOARD_SIZE][BOARD_SIZE];
    private JLabel missLabel, strikeLabel, totalMissLabel, totalHitLabel;
    private JButton playAgainBtn, quitBtn;

    public Battleship() {
        setTitle("Battleship");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("Battleship", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        // Board panel
        JPanel boardPanel = new JPanel(new GridLayout(BOARD_SIZE, BOARD_SIZE));
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                buttons[i][j] = new JButton("~");
                buttons[i][j].setBackground(Color.CYAN);
                buttons[i][j].setFont(new Font("Arial", Font.BOLD, 20));
                buttons[i][j].setFocusPainted(false);
                int row = i, col = j;
                buttons[i][j].addActionListener(e -> fire(row, col));
                boardPanel.add(buttons[i][j]);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Status panel
        JPanel statusPanel = new JPanel(new GridLayout(4, 1));
        missLabel = new JLabel("MISS: 0");
        strikeLabel = new JLabel("STRIKE: 0");
        totalMissLabel = new JLabel("TOTAL MISS: 0");
        totalHitLabel = new JLabel("TOTAL HIT: 0");
        statusPanel.add(missLabel);
        statusPanel.add(strikeLabel);
        statusPanel.add(totalMissLabel);
        statusPanel.add(totalHitLabel);
        add(statusPanel, BorderLayout.EAST);

        // Button panel
        JPanel buttonPanel = new JPanel();
        playAgainBtn = new JButton("Play Again");
        playAgainBtn.addActionListener(e -> playAgain());
        quitBtn = new JButton("Quit");
        quitBtn.addActionListener(e -> quit());
        buttonPanel.add(playAgainBtn);
        buttonPanel.add(quitBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setVisible(true);
        initGame();
    }

    private void initGame() {
        // Reset board
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = 0;
                hit[i][j] = false;
                buttons[i][j].setText("~");
                buttons[i][j].setBackground(Color.CYAN);
                buttons[i][j].setEnabled(true);
            }
        }
        // Reset counters
        missCounter = 0;
        strikeCounter = 0;
        totalMiss = 0;
        totalHit = 0;
        Arrays.fill(shipHits, 0);
        updateLabels();
        // Place ships
        placeShips();
    }

    private void placeShips() {
        Random rand = new Random();
        for (int s = 0; s < SHIP_LENGTHS.length; s++) {
            boolean placed = false;
            while (!placed) {
                int row = rand.nextInt(BOARD_SIZE);
                int col = rand.nextInt(BOARD_SIZE);
                boolean horiz = rand.nextBoolean();
                if (horiz) {
                    if (col + SHIP_LENGTHS[s] <= BOARD_SIZE) {
                        boolean canPlace = true;
                        for (int k = 0; k < SHIP_LENGTHS[s]; k++) {
                            if (board[row][col + k] != 0) canPlace = false;
                        }
                        if (canPlace) {
                            for (int k = 0; k < SHIP_LENGTHS[s]; k++) {
                                board[row][col + k] = s + 1;
                            }
                            placed = true;
                        }
                    }
                } else {
                    if (row + SHIP_LENGTHS[s] <= BOARD_SIZE) {
                        boolean canPlace = true;
                        for (int k = 0; k < SHIP_LENGTHS[s]; k++) {
                            if (board[row + k][col] != 0) canPlace = false;
                        }
                        if (canPlace) {
                            for (int k = 0; k < SHIP_LENGTHS[s]; k++) {
                                board[row + k][col] = s + 1;
                            }
                            placed = true;
                        }
                    }
                }
            }
        }
    }

    private void fire(int i, int j) {
        if (hit[i][j]) return; // Already fired
        hit[i][j] = true;
        buttons[i][j].setEnabled(false);
        if (board[i][j] != 0) {
            // Hit
            buttons[i][j].setText("X");
            buttons[i][j].setBackground(Color.RED);
            totalHit++;
            missCounter = 0;
            int shipId = board[i][j] - 1;
            shipHits[shipId]++;
            if (shipHits[shipId] == SHIP_LENGTHS[shipId]) {
                JOptionPane.showMessageDialog(this, "Ship sunk!");
            }
            if (totalHit == 17) {
                JOptionPane.showMessageDialog(this, "You win!");
                promptReplay();
            }
        } else {
            // Miss
            buttons[i][j].setText("M");
            buttons[i][j].setBackground(Color.YELLOW);
            missCounter++;
            totalMiss++;
            if (missCounter == 5) {
                strikeCounter++;
                missCounter = 0;
                if (strikeCounter == 3) {
                    JOptionPane.showMessageDialog(this, "You lose!");
                    promptReplay();
                }
            }
        }
        updateLabels();
    }

    private void updateLabels() {
        missLabel.setText("MISS: " + missCounter);
        strikeLabel.setText("STRIKE: " + strikeCounter);
        totalMissLabel.setText("TOTAL MISS: " + totalMiss);
        totalHitLabel.setText("TOTAL HIT: " + totalHit);
    }

    private void playAgain() {
        int res = JOptionPane.showConfirmDialog(this, "Are you sure you want to play again?", "Play Again", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            initGame();
        }
    }

    private void quit() {
        int res = JOptionPane.showConfirmDialog(this, "Do you want to play again?", "Quit", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            initGame();
        } else {
            System.exit(0);
        }
    }

    private void promptReplay() {
        int res = JOptionPane.showConfirmDialog(this, "Do you want to play again?", "Game Over", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            initGame();
        } else {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Battleship());
    }
}
