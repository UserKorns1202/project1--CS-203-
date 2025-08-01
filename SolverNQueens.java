/*
 * Fast N-Queens Algorithm
 * 
 * function queen search(queen : array [1::n] of integer)
 * begin
 *   repeat
 *     Generate a random permutation of queen1 to queenN;
 *     forall i; j; where queeni or queenj is attacked do
 *          if swap(queeni ,queenj ) reduces collisions
 *          then perform swap(queeni ; queenj );
 *   until no collisions;
 * end;
 * 
 * 
 * Gradient-Based Heuristic
 * 
 * repeat
 *   swaps performed := 0;
 *   for i in [1::n] do
 *      for j in [(i + 1)::n] do
 *          if queeni is attacked or queenj is attacked then
 *              if swap(queeni ; queenj ) reduces collisions then begin
 *                  perform swap(queeni ; queenj );
 *                  swaps performed := swaps performed + 1;
 *              end;
 * until swaps performed = 0;
 * 
 * setup as one array to hold queens, index is column, value is row, size is n
 * d1 and d2 arrays to hold diagonal collisions
 * d1 for negative, size 2n-1, value holds the number of queens on that diagonal
 * d2 for positive, size 2n-1, value holds the number of queens on that diagonal
 * if d1/d2 > 1 then there is a collision
 * when swapping two queens, update the d1 and d2 arrays accordingly by adding one to diagonals of new position, subtracting one from diagonals of old position
 * outside variable to hold the number of attacks totalk in d1 and d2
 */

import java.util.ArrayList;
import java.util.Arrays;

public class SolverNQueens {
    public static void main(String[] args) {
        solveNQueens(100);
    }

    // Control Variables for output debugging
    static boolean printBoard = false;
    static boolean printQueens = false;
    static boolean printCollisions = false;


    // Arrays for diagonal collisions
    static int[] d1; // negative diagonals (i - x)
    static int[] d2; // positive diagonals (i + x)

    // Function for solving the N-Queens problem
    public static void solveNQueens(int n) {
        int maxTries = 1000;
        int tries = 0;
        boolean solved = false;
        ArrayList<Queen> queens = null;
        while (!solved) {
            queens = makeQueens(n); // Generate a random permutation of queens
            int swapsPerformed;
            do {
                swapsPerformed = 0;
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {

                        if (isAttacked(queens.get(i), queens) > 0 || isAttacked(queens.get(j), queens) > 0) {
                            int before = isAttacked(queens.get(i), queens) + isAttacked(queens.get(j), queens);
                            swap(queens.get(i), queens.get(j));
                            int after = isAttacked(queens.get(i), queens) + isAttacked(queens.get(j), queens);
                            if (after < before) {
                                swapsPerformed++;
                            } else {
                                swap(queens.get(i), queens.get(j)); // revert swap
                            }
                        }

                    }
                }
            } while (swapsPerformed != 0);
            // Check if solved
            solved = true;
            for (int k = 0; k < d1.length; k++) {
                if (d1[k] > 1 || d2[k] > 1) {
                    solved = false;
                    break;
                }
            }
            tries++;
        }
        if (solved) {
            System.out.println("Solution found after " + tries + " tries:");
            if (printQueens) {
                for (Queen q : queens) {
                    System.out.println(q);
                }
            }
            if (printCollisions) {
                System.out.println("Diagonal collisions (negative): " + Arrays.toString(d1));
                System.out.println("Diagonal collisions (positive): " + Arrays.toString(d2));
            }
            if (printBoard) plotQueens(queens, n);
        } else {
            System.out.println("No solution found after " + maxTries + " attempts.");
        }
    }

    // Function to initialize diagonal collision arrays
    public static void initDiagonals(ArrayList<Queen> queens, int n) {
        d1 = new int[2 * n - 1];
        d2 = new int[2 * n - 1];
        for (Queen q : queens) {
            d1[q.getY() - q.getX() + n - 1]++;
            d2[q.getY() + q.getX()]++;
        }
    }

    // Function to check if a queen is attacked using d1 and d2 arrays
    public static int isAttacked(Queen queen, ArrayList<Queen> queens) {
        int n = queens.size();
        int negDiag = queen.getY() - queen.getX() + n - 1;
        int posDiag = queen.getY() + queen.getX();
        int collisions = 0;
        // Subtract 1 because the queen itself is counted in d1/d2
        if (d1[negDiag] > 1) collisions += d1[negDiag] - 1;
        if (d2[posDiag] > 1) collisions += d2[posDiag] - 1;
        return collisions;
    }

    // Function to generate a random permutation of queens
    public static ArrayList<Queen> makeQueens(int n) {
        ArrayList<Integer> cols = new ArrayList<>();
        for (int i = 0; i < n; i++) cols.add(i);
        java.util.Collections.shuffle(cols);
        ArrayList<Queen> queens = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            queens.add(new Queen(cols.get(i), i)); // Row is fixed as i, column is permuted
        }
        initDiagonals(queens, n); // Initialize diagonal collision arrays
        return queens;
    }

    // Function to swap two queens and update diagonal arrays
    public static void swap(Queen queen1, Queen queen2) {
        int n = d1.length / 2 + 1;
        // Remove old diagonal counts
        d1[queen1.getY() - queen1.getX() + n - 1]--;
        d2[queen1.getY() + queen1.getX()]--;
        d1[queen2.getY() - queen2.getX() + n - 1]--;
        d2[queen2.getY() + queen2.getX()]--;
        // Swap columns
        int tempX = queen1.getX();
        queen1.setPosition(queen2.getX(), queen1.getY());
        queen2.setPosition(tempX, queen2.getY());
        // Add new diagonal counts
        d1[queen1.getY() - queen1.getX() + n - 1]++;
        d2[queen1.getY() + queen1.getX()]++;
        d1[queen2.getY() - queen2.getX() + n - 1]++;
        d2[queen2.getY() + queen2.getX()]++;
    }

    // Function to plot the queens on a chessboard
    public static void plotQueens(ArrayList<Queen> queens, int n) {
        char[][] board = new char[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                board[i][j] = '.';
            }
        }
        for (Queen q : queens) {
            board[q.getY()][q.getX()] = 'Q';
        }
        for (char[] row : board) {
            System.out.println(new String(row));
        }
    }
}

// Data structure "Queen" holding the (x, y) position of each queen
class Queen {
    private int x;
    private int y;

    public Queen(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public String toString() {
        return "Queen{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
}