package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestReducerReactive {

    @Test
    public void testReductionReactiveAddConstraint() {
        // --- Creation du probleme ---
        ProblemBuilder builder = new ProblemBuilder();

        Variable A = builder.newVar("A", 0, 10);
        Variable B = builder.newVar("B", 0, 10);
        Variable C = builder.newVar("C", 10, 10); // C = 10

        builder.addConstraint(ConstraintType.ADD, C, A, B);

        Problem problem = builder.build();
        Reducer reducer = new Reducer(problem);

        // On connecte le Reducer comme observateur de chaque variable
        for (Variable v : problem.variables()) {
            v.setObserver(reducer::reduceVariable);
        }

        // --- Reduction initiale ---
        reducer.reduce();

        // --- Verifie la propagation automatique ---
        // Si A est reduit, le Reducer devrait reagir tout seul et reduire B.
        A.reduce(new Interval(0, 5));

        // Apres notification automatique, B doit être reduit aussi
        // car A + B = 10 et A <= 5 ==> donc B >= 5
        assertEquals(5, B.getMin(), "B doit etre reduit automatiquement a min=5");
        assertEquals(10, B.getMax(), "B doit garder max=10");
    }
}
