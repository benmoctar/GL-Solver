package fr.univamu.solver;

import org.junit.jupiter.api.Test;

public class TestCompareStrategies {

    @Test
    public void demoCompareDefaultAndAlwaysReduce() {
        System.out.println("\n ** DEMONSTRATION : COMPARAISON DE STRATEGIES **");

        // --- Cas : A + B = C ---
        Solver solver1 = new Solver();
        solver1.setVerbose(false); // pour ne pas inonder la console

        Variable A1 = solver1.newVar("A", 0, 70);
        Variable B1 = solver1.newVar("B", 0, 70);
        Variable C1 = solver1.newVar("C", 140, 140);
        solver1.addRelation(C1, "=", solver1.expression(A1, "+", B1));

        long start1 = System.nanoTime();
        solver1.solve();
        long time1 = (System.nanoTime() - start1) / 1_000_000;
        System.out.println("Strategie par defaut terminee en " + time1 + " ms\n");

        // --- Meme probleme avec AlwaysReduce ---
        Solver solver2 = new Solver();
        solver2.setVerbose(false);

        solver2.alwaysReduceStrategy();
        Variable A2 = solver2.newVar("A", 0, 10);
        Variable B2 = solver2.newVar("B", 0, 10);
        Variable C2 = solver2.newVar("C", 10, 10);
        solver2.addRelation(C2, "=", solver2.expression(A2, "+", B2));

        long start2 = System.nanoTime();
        solver2.solve();
        long time2 = (System.nanoTime() - start2) / 1_000_000;
        System.out.println("Strategie AlwaysReduce terminee en " + time2 + " ms\n");

        // --- Resume ---
        System.out.println("Resume :");
        System.out.println("DefaultStrategy      = " + time1 + " ms");
        System.out.println("AlwaysReduceStrategy = " + time2 + " ms");
        System.out.println(time2 <= time1
                ? " AlwaysReduce est plus efficace !"
                : " Pas de gain significatif sur ce petit exemple.");
    }
}
