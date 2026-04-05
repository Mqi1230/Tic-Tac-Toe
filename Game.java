package vp_project;

import javax.swing.*;
import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.awt.*;
import java.awt.event.*;


public class Game implements WindowListener, Runnable {
    Setting setting;
    JFrame f;
    JLabel lInstruction;
    JLabel lTimer;
    JLabel lSpot;
    JLabel lHuman;
    JLabel lBot;
    JPanel pBox[][];
    JLabel lCell[][];
    Thread t;
    String currXO = "X";

    private boolean isPaused = false;
    private final Object pauseLock = new Object();
    private JFrame pauseWindow;
    private JLabel pauseMessageLabel;
    private JButton resumeButton;

    private static Clip clip;
    private static AudioInputStream audioInputStream;
    private JButton muteButton;
    private boolean isMuted = false;

    private boolean isSinglePlayer;
    private Player player1;
    private Player player2;
    private char[][] board;

    public Game(boolean isSinglePlayer) {
        this.isSinglePlayer = isSinglePlayer;
        this.setting = new Setting("Game");
        createInterface();
        initializePlayers();
        initializeBoard();
        t = new Thread(this);
        t.start();
//        playMusic();
    }

    private void initializePlayers() {
        player1 = new Player('X', false);
        player2 = isSinglePlayer ? new Player('O', true) : new Player('O', false);
    }

    private void toggleMute() {
        isMuted = !isMuted;
        if (clip != null) {
            if (isMuted) clip.stop();
            else clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
        updateMuteButtonText();
    }

    private void updateMuteButtonText() {
        muteButton.setIcon(
                new ImageIcon(getClass().getResource(
                        isMuted ? "/sound_off.png" : "/sound_on.png"
                ))
        );
    }

//    public void playMusic() {
//        try {
//            String musicFilePath = "Song/Song.wav";
//            audioInputStream = AudioSystem.getAudioInputStream(new File(musicFilePath));
//            clip = AudioSystem.getClip();
//            clip.open(audioInputStream);
//            clip.loop(Clip.LOOP_CONTINUOUSLY);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    public static void playMusicOnce() {
        if (clip != null && clip.isRunning()) return; // already playing, do nothing
        try {
            String musicFilePath = "Song/Song.wav";
            audioInputStream = AudioSystem.getAudioInputStream(new File(musicFilePath));
            clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void check() {
        int size = board.length;
        for (int i = 0; i < size; i++) {
            boolean rowWin = true, colWin = true;
            for (int j = 1; j < size; j++) {
                if (board[i][j] != board[i][0] || board[i][0] == ' ') rowWin = false;
                if (board[j][i] != board[0][i] || board[0][i] == ' ') colWin = false;
            }
            if (rowWin) { announceWinner(board[i][0]); return; }
            if (colWin) { announceWinner(board[0][i]); return; }
        }
        boolean mainDiag = true, antiDiag = true;
        for (int i = 1; i < size; i++) {
            if (board[i][i] != board[0][0] || board[0][0] == ' ') mainDiag = false;
            if (board[i][size-1-i] != board[0][size-1] || board[0][size-1] == ' ') antiDiag = false;
        }
        if (mainDiag) { announceWinner(board[0][0]); return; }
        if (antiDiag) { announceWinner(board[0][size-1]); return; }

        boolean full = true;
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                if (board[i][j] == ' ') full = false;

        if (full) {
            JOptionPane.showMessageDialog(f, "It's a Draw!");
            resetGame();
        }
    }

    public void announceWinner(char symbol) {
        if (isSinglePlayer) {
            if (symbol == 'X') {
                JOptionPane.showMessageDialog(f, "Human Wins!");
                lHuman.setText(String.valueOf(Integer.parseInt(lHuman.getText()) + 1));
            } else {
                JOptionPane.showMessageDialog(f, "Bot Wins!");
                lBot.setText(String.valueOf(Integer.parseInt(lBot.getText()) + 1));
            }
        } else {
            if (symbol == 'X') {
                JOptionPane.showMessageDialog(f, "Player 1 Wins!");
                lHuman.setText(String.valueOf(Integer.parseInt(lHuman.getText()) + 1));
            } else {
                JOptionPane.showMessageDialog(f, "Player 2 Wins!");
                lBot.setText(String.valueOf(Integer.parseInt(lBot.getText()) + 1));
            }
        }
        resetGame();
    }

    public void resetGame() {
        initializeBoard();
        currXO = "X";

        if (setting.isTimer()) {
            if (t != null && t.isAlive()) t.interrupt();
            lTimer.setText("0");
            t = new Thread(this); t.start();
        }

        int size = setting.getBoard() + 3;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                lCell[i][j].setText("");
                lCell[i][j].setForeground(Color.BLACK);
                pBox[i][j].setBackground(new Color(245,245,245));
                pBox[i][j].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }
    }

    private void makeMove(int row, int col) {
        if (board[row][col] != ' ') return; // prevent overwriting
        lCell[row][col].setText(currXO);
        lCell[row][col].setForeground(currXO.equals("X") ? new Color(0,102,204) : new Color(220,20,60));
        board[row][col] = currXO.charAt(0);
        currXO = currXO.equals("X") ? "O" : "X";

        if (setting.isInfo()) lSpot.setText(String.valueOf(Integer.parseInt(lSpot.getText()) + 1));
        check();

        if (isSinglePlayer && !isPaused) botMove();
    }

    private void initializeBoard() {
        int size = setting.getBoard() + 3;
        board = new char[size][size];
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                board[i][j] = ' ';
    }

    public void createInterface() {
        f = new JFrame("Tic-Tac-Toe");
        f.setLayout(new GridBagLayout());
        JPanel pInstruction = new JPanel();
        lInstruction = new JLabel("Tic-Tac-Toe");
        lInstruction.setFont(new Font("Arial", Font.BOLD, 23));
        pInstruction.add(lInstruction);

        muteButton = new JButton(new ImageIcon(getClass().getResource("/sound_on.png")));
        muteButton.setBackground(Color.WHITE);
        muteButton.setFocusPainted(false);
        muteButton.setContentAreaFilled(false);
        muteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        muteButton.addActionListener(e -> toggleMute());
        pInstruction.add(muteButton);

        JPanel pInfo = new JPanel(new GridBagLayout());
        GridBagConstraints gInfo = new GridBagConstraints();
        gInfo.gridx = 1; gInfo.gridy = 1; gInfo.insets = new Insets(1, 20, 1, 20);

        if (setting.isTimer()) {
            lTimer = new JLabel("0");
            lTimer.setFont(new Font("Arial", Font.BOLD, 13));
            lTimer.setIcon(new ImageIcon(getClass().getResource("/clock.png")));
            pInfo.add(lTimer, gInfo); gInfo.gridx++;
        }
        if (setting.isInfo()) {
            lSpot = new JLabel("0");
            lSpot.setFont(new Font("Arial", Font.BOLD, 13));
            lSpot.setIcon(new ImageIcon(getClass().getResource("/copy-file.png")));
            pInfo.add(lSpot, gInfo); gInfo.gridx++;
        }
        if (setting.isCounter()) {
            lHuman = new JLabel("0"); lHuman.setIcon(new ImageIcon(getClass().getResource("/people.png")));
            pInfo.add(lHuman, gInfo); gInfo.gridx++;
            lBot = new JLabel("0"); lBot.setIcon(new ImageIcon(getClass().getResource(isSinglePlayer ? "/robot.png" : "/people.png")));
            pInfo.add(lBot, gInfo);
        }

        JPanel pGame = new JPanel(new GridLayout(setting.getBoard() + 3, setting.getBoard() + 3, 10, 10));
        pGame.setPreferredSize(new Dimension(400,400));
        pBox = new JPanel[setting.getBoard() + 3][setting.getBoard() + 3];
        lCell = new JLabel[setting.getBoard() + 3][setting.getBoard() + 3];

        for (int i = 0; i < setting.getBoard() + 3; i++) {
            for (int j = 0; j < setting.getBoard() + 3; j++) {
                final int row = i, col = j;
                pBox[i][j] = new JPanel(new BorderLayout());
                lCell[i][j] = new JLabel("", SwingConstants.CENTER);
                lCell[i][j].setFont(new Font("Arial", Font.BOLD, 24));
                pBox[i][j].add(lCell[i][j], BorderLayout.CENTER);
                pBox[i][j].setPreferredSize(new Dimension(100,100));
                pBox[i][j].setBackground(new Color(245,245,245));
                pBox[i][j].setBorder(BorderFactory.createLineBorder(new Color(100,100,100),2));
                pBox[i][j].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                pBox[i][j].addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        if (isPaused) return;
                        if (!lCell[row][col].getText().isEmpty()) return;
                        makeMove(row, col);
                    }
                });

                pGame.add(pBox[i][j]);
            }
        }

        JPanel pAgain = new JPanel();
        JButton bAgain = new JButton("Play Again");
        bAgain.setIcon(new ImageIcon(getClass().getResource("/repeat.png")));
        bAgain.addActionListener(e -> resetGame());
        pAgain.add(bAgain);

        JButton pauseButton = new JButton("Pause");
        pauseButton.addActionListener(e -> togglePause());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20,10,20,10); gbc.gridx = 1; gbc.gridy = 1;
        f.add(pInstruction, gbc); gbc.gridy++;
        f.add(pInfo, gbc); gbc.gridy++;
        gbc.weighty = 4; f.add(pGame, gbc); gbc.gridy++;
        gbc.weighty = 1; f.add(pAgain, gbc); gbc.gridy++;
        gbc.weighty = 0; f.add(pauseButton, gbc);

        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        f.addWindowListener(this);
    }

    public void botMove() {
        int[] move = player2.getMove(board); 
        int row = move[0], col = move[1];
        if (board[row][col] != ' ') return;
        board[row][col] = player2.getSymbol();
        lCell[row][col].setText(String.valueOf(player2.getSymbol()));
        lCell[row][col].setForeground(new Color(220,20,60));
        currXO = "X";
        check();
    }

    public void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            pauseWindow = new JFrame("Game Paused");
            pauseWindow.setSize(300,150);
            pauseWindow.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            pauseMessageLabel = new JLabel("Game is on pause!", SwingConstants.CENTER);
            pauseMessageLabel.setFont(new Font("Arial", Font.BOLD,18));
            pauseMessageLabel.setForeground(Color.RED);
            resumeButton = new JButton("Resume");
            resumeButton.addActionListener(e -> resumeGame());
            pauseWindow.setLayout(new BorderLayout());
            pauseWindow.add(pauseMessageLabel, BorderLayout.CENTER);
            pauseWindow.add(resumeButton, BorderLayout.SOUTH);
            pauseWindow.setLocationRelativeTo(f); pauseWindow.setVisible(true);
        } else {
            if (pauseWindow != null) pauseWindow.dispose();
            synchronized(pauseLock) { pauseLock.notify(); }
        }
    }

    public void resumeGame() {
        if (pauseWindow != null) pauseWindow.dispose();
        isPaused = false;
        if (setting.isTimer()) {
            if (t == null || !t.isAlive()) {
                t = new Thread(this); t.start();
            }
        }
        synchronized(pauseLock) { pauseLock.notify(); }
    }

    @Override public void windowOpened(WindowEvent e) {}
    @Override public void windowClosing(WindowEvent e) { new Menu(); }
    @Override public void windowClosed(WindowEvent e) {}
    @Override public void windowIconified(WindowEvent e) {}
    @Override public void windowDeiconified(WindowEvent e) {}
    @Override public void windowActivated(WindowEvent e) {}
    @Override public void windowDeactivated(WindowEvent e) {}

    @Override
    public void run() {
        int seconds = 0;
        if (setting.isTimer()) {
            while (true) {
                final int displaySeconds = seconds;
                SwingUtilities.invokeLater(() -> lTimer.setText(String.valueOf(displaySeconds)));

                seconds++;
                try {
                    synchronized (pauseLock) {
                        if (isPaused) pauseLock.wait();
                    }
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }
    

}
