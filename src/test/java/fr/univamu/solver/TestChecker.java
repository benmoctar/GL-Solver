package fr.univamu.solver;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class TestChecker {

    @Test
    public void testCheckAll_PositiveCase() {
        // --- Cas positif : A + B = C ---
        ProblemBuilder builder = new ProblemBuilder();

        Variable A = builder.newConstant(2);
        Variable B = builder.newConstant(3);
        Variable C = builder.newConstant(5);

        builder.addConstraint(ConstraintType.ADD, C, A, B);

        Problem problem = builder.build();
        var checker = new Checker(problem);


        assertTrue(checker.checkAll(), "Toutes les contraintes devraient etre satisfaites");
    }

    @Test
    public void testCheckAll_NegativeCase() {
        // --- Cas negatif : A + B != C ---
        ProblemBuilder builder = new ProblemBuilder();

        Variable A = builder.newConstant(2);
        Variable B = builder.newConstant(3);
        Variable C = builder.newConstant(10);

        builder.addConstraint(ConstraintType.ADD, C, A, B);

        Problem problem = builder.build();
        var checker = new Checker(problem);

        assertFalse(checker.checkAll(), "La contrainte devrait echouer (2 + 3 ≠ 10)");
    }

    @Test
    public void testCheckCounterIncrements() {
        // --- Verifie que le compteur fonctionne ---
        ProblemBuilder builder = new ProblemBuilder();

        Variable A = builder.newConstant(1);
        Variable B = builder.newConstant(2);
        Variable C = builder.newConstant(3);

        builder.addConstraint(ConstraintType.ADD, C, A, B);

        Problem problem = builder.build();
        var checker = new Checker(problem);


        checker.resetCounter();
        checker.checkAll();

        assertEquals(1, checker.getChecksCounter(), "Le compteur doit etre incremente une fois");
    }
}
