package fr.univamu.solver;

public class TestDiffBasic {
    public static void main(String[] args) {
        // Test sans stratégie spéciale
        System.out.println("=== Test sans AlwaysReduceStrategy ===");
        ISolver solver1 = new Solver();

        Variable[] vars1 = new Variable[4];
        for (int i = 0; i < 4; i++) {
            vars1[i] = solver1.newVar("V" + i, 1, 4);
        }

        solver1.addAllDiffRelation(vars1);
        solver1.setVerbose(false);

        long solutions1 = solver1.solve();
        System.out.println("Solutions sans stratégie: " + solutions1);
        System.out.println("Attendu: 24 (4!)");

        // Test avec AlwaysReduceStrategy
        System.out.println("\n=== Test avec AlwaysReduceStrategy ===");
        ISolver solver2 = new Solver();
        solver2.alwaysReduceStrategy();

        Variable[] vars2 = new Variable[4];
        for (int i = 0; i < 4; i++) {
            vars2[i] = solver2.newVar("V" + i, 1, 4);
        }

        solver2.addAllDiffRelation(vars2);
        solver2.setVerbose(false);

        long solutions2 = solver2.solve();
        System.out.println("Solutions avec AlwaysReduceStrategy: " + solutions2);
        System.out.println("Attendu: 24 (4!)");
    }
}

