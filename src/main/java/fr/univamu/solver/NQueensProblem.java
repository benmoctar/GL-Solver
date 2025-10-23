package fr.univamu.solver;

/**
 * Class for solving the N-Queens problem using constraint programming.
 * The N-Queens problem consists of placing N queens on an N×N chessboard
 * such that no two queens attack each other.
 */
public class NQueensProblem {

    /**
     * Creates and configures a solver for the N-Queens problem.
     * Uses the "diff" reduction strategy with allDiff constraints on:
     * - queens (columns must be different)
     * - diagonals1 (ascending diagonals must be different)
     * - diagonals2 (descending diagonals must be different)
     *
     * @param n the size of the chessboard (number of queens)
     * @return an ISolver configured to solve the N-Queens problem
     */
    public static ISolver makeQueens(int n) {
        ISolver solver = new Solver();
        Variable[] queens = new Variable[n];

        // diagonals
        Variable[] diagonals1 = new Variable[n];
        Variable[] diagonals2 = new Variable[n];

        for (int i = 0; i < n; i++) {
            queens[i] = solver.newVar("R" + i, 1, n);
            diagonals1[i] = solver.expression(queens[i], "+", i);
            diagonals2[i] = solver.expression(queens[i], "-", i);
        }

        solver.addAllDiffRelation(queens);
        solver.addAllDiffRelation(diagonals1);
        solver.addAllDiffRelation(diagonals2);
        // Note: alwaysReduceStrategy() cause des problèmes avec les contraintes DIFF
        // car reduceDiffConstraint ne peut pas réduire efficacement les intervalles
        // solver.alwaysReduceStrategy();
        solver.setVerbose(false);

        return solver;
    }
}

