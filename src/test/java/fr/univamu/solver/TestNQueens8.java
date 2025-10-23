package fr.univamu.solver;

public class TestNQueens8 {
    public static void main(String[] args) {
        System.out.println("=======================================================");
        System.out.println("  Test du problème des N-Reines avec contrainte DIFF  ");
        System.out.println("=======================================================\n");

        // Test pour n=4 reines
        System.out.println("--- Test avec 4 reines ---");
        ISolver solver4 = NQueensProblem.makeQueens(4);
        long solutions4 = solver4.solve();
        System.out.println("Nombre de solutions trouvées: " + solutions4);
        System.out.println("Attendu: 2 solutions\n");

        // Test pour n=8 reines
        System.out.println("--- Test avec 8 reines ---");
        ISolver solver8 = NQueensProblem.makeQueens(8);
        long solutions8 = solver8.solve();
        System.out.println("Nombre de solutions trouvées: " + solutions8);
        System.out.println("Attendu: 92 solutions\n");

        // Résumé
        System.out.println("=======================================================");
        System.out.println("RÉSUMÉ:");
        System.out.println("  4 reines: " + solutions4 + " solutions " + (solutions4 == 2 ? "✓" : "✗"));
        System.out.println("  8 reines: " + solutions8 + " solutions " + (solutions8 == 92 ? "✓" : "✗"));
        System.out.println("=======================================================");

        if (solutions8 == 92) {
            System.out.println("\n SUCCÈS ! Le problème des 8 reines trouve bien 92 solutions !");
        } else {
            System.out.println("\n❌ ERREUR ! Attendu 92 solutions mais trouvé " + solutions8);
        }
    }
}

