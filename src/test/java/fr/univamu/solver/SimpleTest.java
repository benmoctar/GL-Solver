package fr.univamu.solver;

public class SimpleTest {
    public static void main(String[] args) {
        // Test simple : 2 variables différentes
        ISolver solver = new Solver();
        solver.alwaysReduceStrategy();

        Variable a = solver.newVar("A", 1, 3);
        Variable b = solver.newVar("B", 1, 3);

        solver.addAllDiffRelation(a, b);

        solver.setVerbose(false);
        long solutions = solver.solve();

        System.out.println("Solutions pour 2 variables différentes dans [1,3]: " + solutions);
        System.out.println("Attendu: 6 (3*2)");

        // Test avec expressions
        ISolver solver2 = new Solver();
        solver2.alwaysReduceStrategy();

        Variable[] vars = new Variable[3];
        Variable[] expr = new Variable[3];

        for (int i = 0; i < 3; i++) {
            vars[i] = solver2.newVar("V" + i, 1, 3);
            expr[i] = solver2.expression(vars[i], "+", i);
        }

        solver2.addAllDiffRelation(expr);
        solver2.setVerbose(false);

        long solutions2 = solver2.solve();
        System.out.println("\nSolutions pour expressions: " + solutions2);
    }
}

