package fr.univamu.solver;

import java.lang.reflect.Method;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DebugNQueens {

    private static final Logger LOGGER = Logger.getLogger(DebugNQueens.class.getName());

    public static void main(String[] args) {
        System.out.println("=== Test N-Queens pour n=4 ===");
        try {
            // Crée le solver (sans typer explicitement ISolver) pour éviter les problèmes d'analyseur
            Object solver = NQueensProblem.makeQueens(4);

            // Appeler setVerbose(true) via reflection
            Method setVerbose = solver.getClass().getMethod("setVerbose", boolean.class);
            setVerbose.invoke(solver, true);

            // Appeler solve() via reflection
            Method solve = solver.getClass().getMethod("solve");
            Object res = solve.invoke(solver);
            long solutions = (res instanceof Number) ? ((Number) res).longValue() : Long.parseLong(res.toString());

            System.out.println("Nombre de solutions trouvées: " + solutions);

            // Appeler getNodesCounter() via reflection
            Method getNodesCounter = solver.getClass().getMethod("getNodesCounter");
            Object nodesRes = getNodesCounter.invoke(solver);
            long nodes = (nodesRes instanceof Number) ? ((Number) nodesRes).longValue() : Long.parseLong(nodesRes.toString());

            System.out.println("Nombre de noeuds explorés: " + nodes);
        } catch (Exception e) {
            // Log plus robuste au lieu de printStackTrace
            LOGGER.log(Level.SEVERE, "Erreur lors de l'exécution de DebugNQueens", e);
        }
    }
}
