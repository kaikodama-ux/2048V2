import java.util.Random;
import java.util.Scanner;

public class Game {
    private static int[][] board = new int[4][4];
    private static Random rand = new Random();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean gameRunning = true;

        // Game loop: continue until player quits
        while (gameRunning) {
            // Print separator and current board state
            System.out.println("================");
            printBoard();

            // Get user input (W/A/S/D to move, Q to quit)
            System.out.print("Move (W/A/S/D) or Q to quit: ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            char direction = input.charAt(0);

            // Check for quit command
            if (direction == 'Q' || direction == 'q') {
                gameRunning = false;
            }
            // Check for valid move directions
            else if (direction == 'W' || direction == 'w' ||
                    direction == 'A' || direction == 'a' ||
                    direction == 'S' || direction == 's' ||
                    direction == 'D' || direction == 'd') {
                move(Character.toUpperCase(direction));
                spawnTile();
            }
            else {
                System.out.println("Invalid input. Use W/A/S/D to move or Q to quit.");
            }
        }

        System.out.println("Game over. Thanks for playing!");
        scanner.close();
    }

    // Handle movement in all four directions using transform-slideRow-untransform pattern
    private static void move(char direction) {
        if (direction == 'A') {
            // Left: apply slideRow directly to each row
            for (int r = 0; r < 4; r++) {
                slideRow(board[r]);
            }
        }
        else if (direction == 'D') {
            // Right: reverse → slide → reverse back
            for (int r = 0; r < 4; r++) {
                reverseRow(board[r]);
                slideRow(board[r]);
                reverseRow(board[r]);
            }
        }
        else if (direction == 'W') {
            // Up: transpose → slide → transpose back
            transpose();
            for (int r = 0; r < 4; r++) {
                slideRow(board[r]);
            }
            transpose();
        }
        else if (direction == 'S') {
            // Down: transpose → reverse → slide → reverse → transpose back
            transpose();
            for (int r = 0; r < 4; r++) {
                reverseRow(board[r]);
                slideRow(board[r]);
                reverseRow(board[r]);
            }
            transpose();
        }
    }

    // Slide a row left: compress tiles and merge where possible
    private static void slideRow(int[] row) {
        // Step 1: Compact non-zero values to the left
        int[] temp = new int[4];
        int index = 0;
        for (int i = 0; i < 4; i++) {
            if (row[i] != 0) {
                temp[index] = row[i];
                index++;
            }
        }

        // Step 2: Merge adjacent equal values
        for (int i = 0; i < 3; i++) {
            if (temp[i] != 0 && temp[i] == temp[i + 1]) {
                temp[i] *= 2;
                temp[i + 1] = 0;
            }
        }

        // Step 3: Compact again after merging
        int[] result = new int[4];
        index = 0;
        for (int i = 0; i < 4; i++) {
            if (temp[i] != 0) {
                result[index] = temp[i];
                index++;
            }
        }

        // Copy result back to original row
        for (int i = 0; i < 4; i++) {
            row[i] = result[i];
        }
    }

    // Reverse a row in place using two-pointer approach
    private static void reverseRow(int[] row) {
        int left = 0;
        int right = row.length - 1;
        while (left < right) {
            int temp = row[left];
            row[left] = row[right];
            row[right] = temp;
            left++;
            right--;
        }
    }

    // Transpose the board in place (swap board[r][c] with board[c][r])
    private static void transpose() {
        for (int r = 0; r < 4; r++) {
            for (int c = r + 1; c < 4; c++) {
                int temp = board[r][c];
                board[r][c] = board[c][r];
                board[c][r] = temp;
            }
        }
    }

    // Spawn a new tile (2 or 4) in a random empty cell
    private static void spawnTile() {
        // Find all empty cells
        int emptyCells = 0;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 0) {
                    emptyCells++;
                }
            }
        }

        if (emptyCells == 0) {
            return; // Board is full
        }

        // First pass: find a random empty cell
        int targetCell = rand.nextInt(emptyCells);
        int count = 0;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 0) {
                    if (count == targetCell) {
                        // Second pass: decide value (90% chance for 2, 10% for 4)
                        board[r][c] = (rand.nextInt(10) < 9) ? 2 : 4;
                        return;
                    }
                    count++;
                }
            }
        }
    }

    // Print the game board with proper formatting
    private static void printBoard() {
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 0) {
                    System.out.print(".    ");
                } else {
                    System.out.printf("%-5d", board[r][c]);
                }
            }
            System.out.println();
        }
    }
}
