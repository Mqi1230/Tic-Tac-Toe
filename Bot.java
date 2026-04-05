package vp_project;

import java.util.Random;

public class Bot {

    private Random random;
    private char symbol; // Bot's symbol ('X' or 'O')

    public Bot(char symbol) {
        this.symbol = symbol;
        this.random = new Random();
    }

    // Get the bot's symbol
    public char getSymbol() {
        return this.symbol;
    }

    // Method to get the bot's move
    public int[] getMove(char[][] board) {
        int row, col;

        // Keep picking random spots until an empty one is found
        do {
            row = random.nextInt(board.length);  // Randomly select a row
            col = random.nextInt(board[row].length);  // Randomly select a column
        } while (board[row][col] != ' ');  // Keep looping until an empty spot is found

        return new int[] { row, col };  // Return the row and column of the chosen position
    }
}
