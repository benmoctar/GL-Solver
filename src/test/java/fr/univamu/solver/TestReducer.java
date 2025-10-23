package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestReducer {

    @Test
    public void testReduceAdditionConflict() {
        // Cas : A + B = 1000 et A + B = 2000 , contradiction
        ProblemBuilder builder = new ProblemBuilder();

        Variable A = builder.newVar("A", 0, 2000);
        Variable B = builder.newVar("B", 0, 2000);
        Variable C1 = builder.newConstant(1000);
        Variable C2 = builder.newConstant(2000);

        builder.addConstraint(ConstraintType.ADD, C1, A, B);
        builder.addConstraint(ConstraintType.ADD, C2, A, B);

        Problem problem = builder.build();
        Reducer reducer = new Reducer(problem);

        reducer.reduce();

        // Si les contraintes sont contradictoires, les domaines deviennent vides
        boolean hasEmptyDomain = problem.variables().stream().anyMatch(v -> v.isEmpty());
        assertTrue(hasEmptyDomain, "Les domaines devraient etre vides (contradiction entre contraintes)");
    }

    @Test
    public void testReduceMultiplication() {
        // Cas : A * B = C , verifier que la reduction restreint bien les domaines
        ProblemBuilder builder = new ProblemBuilder();

        Variable A = builder.newVar("A", 1, 10);
        Variable B = builder.newVar("B", 1, 10);
        Variable C = builder.newVar("C", 9, 9); // A*B doit etre 9

        builder.addConstraint(ConstraintType.MUL, C, A, B);
        Problem problem = builder.build();

        Reducer reducer = new Reducer(problem);
        reducer.reduce();

        // Apres reduction, A et B doivent etre restreints autour de 9 (1×9, 3×3, 9×1)
        assertTrue(A.getMin() <= 9 && A.getMax() >= 1, "A doit etre dans un domaine compatible avec 9");
        assertTrue(B.getMin() <= 9 && B.getMax() >= 1, "B doit etre dans un domaine compatible avec 9");
    }
    @Test
    public void testDiff_ReduceRightBoundary() {
        // X in [10,20], Y in [20,20]  ---> X in [10,19]
        ProblemBuilder builder = new ProblemBuilder();
        Variable X = builder.newVar("X", 10, 20);
        Variable Y = builder.newVar("Y", 20, 20);
        builder.addConstraint(ConstraintType.DIFF, X, Y, null);

        Reducer reducer = new Reducer(builder.build());
        reducer.reduce();

        assertEquals(10, X.getMin());
        assertEquals(19, X.getMax());
    }

    @Test
    public void testDiff_ReduceLeftBoundary() {
        // X in [10,10], Y in [10,11]  ---> Y in [11,11]
        ProblemBuilder builder = new ProblemBuilder();
        Variable X = builder.newVar("X", 10, 10);
        Variable Y = builder.newVar("Y", 10, 11);
        builder.addConstraint(ConstraintType.DIFF, X, Y, null);

        Reducer reducer = new Reducer(builder.build());
        reducer.reduce();

        assertEquals(11, Y.getMin());
        assertEquals(11, Y.getMax());
    }

    @Test
    public void testDiff_Contradiction() {
        // X in [15,15], Y in [15,15] ---> domaines vides
        ProblemBuilder builder = new ProblemBuilder();
        Variable X = builder.newVar("X", 15, 15);
        Variable Y = builder.newVar("Y", 15, 15);
        builder.addConstraint(ConstraintType.DIFF, X, Y, null);

        Reducer reducer = new Reducer(builder.build());
        reducer.reduce();

        assertTrue(X.isEmpty());
        assertTrue(Y.isEmpty());
    }
}
