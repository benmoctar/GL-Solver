package fr.univamu.solver;

public class DebugQueens1 {
    public static void main(String[] args) {
        System.out.println("=== Test N-Queens simplifié pour n=4 ===");
        ISolver solver = new Solver();
        solver.alwaysReduceStrategy();

        Variable[] queens = new Variable[4];

        // Créer les reines
        for (int i = 0; i < 4; i++) {
            queens[i] = solver.newVar("R" + i, 1, 4);
        }

        // Contrainte : toutes les reines sur des colonnes différentes
        solver.addAllDiffRelation(queens);

        solver.setVerbose(false);
        long solutions = solver.solve();

        System.out.println("Solutions avec seulement contrainte colonne: " + solutions);
        System.out.println("Attendu: 24 (4!)");

        // Maintenant avec les diagonales
        System.out.println("\n=== Avec les diagonales ===");
        ISolver solver2 = new Solver();
        solver2.alwaysReduceStrategy();

        Variable[] queens2 = new Variable[4];
        Variable[] diag1 = new Variable[4];
        Variable[] diag2 = new Variable[4];

        for (int i = 0; i < 4; i++) {
            queens2[i] = solver2.newVar("R" + i, 1, 4);
        }

        // Créer les contraintes de diagonales manuellement
        for (int i = 0; i < 4; i++) {
            for (int j = i + 1; j < 4; j++) {
                // queens2[i] + i != queens2[j] + j
                Variable di = solver2.expression(queens2[i], "+", i);
                Variable dj = solver2.expression(queens2[j], "+", j);
                solver2.addRelation(di, "<>", dj);

                // queens2[i] - i != queens2[j] - j
                Variable di2 = solver2.expression(queens2[i], "-", i);
                Variable dj2 = solver2.expression(queens2[j], "-", j);
                solver2.addRelation(di2, "<>", dj2);
            }
        }

        solver2.addAllDiffRelation(queens2);
        solver2.setVerbose(false);
        long solutions2 = solver2.solve();

        System.out.println("Solutions avec diagonales (contraintes manuelles): " + solutions2);
        System.out.println("Attendu: 2");
    }
}

