package fr.univamu.solver;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestProblemBuilder {

    @Test
    void testCreateVariablesAndBuildProblem() {
        ProblemBuilder builder = new ProblemBuilder();

        // Creation de variables
        var a = builder.newVar("A", 0, 9);
        var b = builder.newVar("B", 1, 3);
        var c = builder.newConstant(5);

        // Ajout d'une contrainte : A + B = C
        builder.addConstraint('+', c, a, b);

        // Construction du problème
        Problem problem = builder.build();

        // Verifications sur les variables
        assertEquals(3, problem.variables().size(), "Le probleme doit contenir 3 variables");
        assertTrue(problem.variables().containsAll(List.of(a, b, c)), "Les variables doivent etre presentes");

        // Verification sur les contraintes
        assertEquals(1, problem.constraints().size(), "Le probleme doit contenir 1 contrainte");

        var constraint = problem.constraints().get(0);
        assertEquals('+', constraint.type());
        assertEquals(c, constraint.result());
        assertEquals(a, constraint.var1());
        assertEquals(b, constraint.var2());
    }

    @Test
    void testAddMultipleConstraints() {
        ProblemBuilder builder = new ProblemBuilder();

        var x = builder.newVar("X", 1, 9);
        var y = builder.newVar("Y", 0, 5);
        var z = builder.newVar("Z", -2, 2);

        // Plusieurs contraintes : X + Y, Y * Z, Z / X
        builder.addConstraint('+', x, y, z);
        builder.addConstraint('*', y, z, x);
        builder.addConstraint('/', z, x, y);

        Problem problem = builder.build();

        assertEquals(3, problem.constraints().size(), "Trois contraintes doivent être enregistrees");
        assertEquals(3, problem.variables().size(), "Trois variables doivent etre enregistrees");
    }

    @Test
    void testConstantVariableCreation() {
        ProblemBuilder builder = new ProblemBuilder();
        var constVar = builder.newConstant(42);

        assertTrue(constVar.isOneValue(), "Une constante doit etre a valeur unique");
        assertEquals(42, constVar.getMin());
        assertEquals(42, constVar.getMax());
    }
}
