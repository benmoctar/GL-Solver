package fr.univamu.solver;

public class DebugNQueens {
    public static void main(String[] args) {
        System.out.println("=== Test N-Queens pour n=4 ===");
        ISolver solver = NQueensProblem.makeQueens(4);
        solver.setVerbose(true);
        long solutions = solver.solve();
        System.out.println("Nombre de solutions trouvées: " + solutions);
        System.out.println("Nombre de noeuds explorés: " + solver.getNodesCounter());
    }
}

