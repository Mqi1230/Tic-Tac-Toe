package vp_project;

public class Player {

    private char symbol;  // Player's symbol ('X' or 'O')
    private boolean isBot;  // Flag to check if the player is a bot (used in single-player mode)

    // Constructor for human or bot player
    public Player(char symbol, boolean isBot) {
        this.symbol = symbol;
        this.isBot = isBot;  // If true, this player is the bot
    }

    public char getSymbol() {
        return symbol;
    }

    // Check if this player is the bot
    public boolean isBot() {
        return isBot;
    }

    // Method to make a move; this will only be used for the human player in multi-player
    public boolean makeMove(int row, int col, char[][] board) {
        if (board[row][col] == ' ') {
            board[row][col] = symbol;
            return true;  // Move was successful
        }
        return false;  // Invalid move
    }

    // For bot in single-player mode, decide the move (can be expanded with AI)
    public int[] makeMove(char[][] board) {
        if (isBot) {
            // Bot's logic to make a move (simple random choice in this example)
            return getMove(board);
        }
        return null;  // Should not be called for human player
    }

    // For bot in single-player mode, decide the move (can be expanded with AI)
    public int[] getMove(char[][] board) {
        if (isBot) {
            // Bot's logic to make a move (simple random choice in this example)
            return getBotMove(board);  // Return the move for the bot (row and column)
        }
        return null;  // Should not be called for human player (multiplayer)
    }

    // Bot move logic (simple random move for now)
    public int[] getBotMove(char[][] board) {
        int row, col;
        do {
            row = (int) (Math.random() * board.length);  // Random row
            col = (int) (Math.random() * board[row].length);  // Random column
        } while (board[row][col] != ' ');  // Keep picking random spots until an empty one is found
        return new int[] { row, col };  // Return the selected move (row, col)
    }
}