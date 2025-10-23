package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestAlwaysReduceStrategy {

    @Test
    public void testAlwaysReduceStrategy() {
        Solver solver = new Solver();
        solver.alwaysReduceStrategy();

        Variable A = solver.newVar("A", 0, 10);
        Variable B = solver.newVar("B", 0, 10);
        Variable C = solver.newVar("C", 10, 10);

        solver.addRelation(C, "=", solver.expression(A, "+", B));

        long solutions = solver.solve();

        assertTrue(solutions > 0, "La strategie alwaysReduce doit trouver au moins une solution");
    }
}
