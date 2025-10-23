package fr.univamu.solver;

import java.util.List;

public class Checker {

   // private static final int CHECK_INTERVALS_STRATEGY = 1;
   // private static final int REDUCE_AND_CHECK_INTERVALS_STRATEGY = 2;

    private final Problem problem;
    //private final int strategy;
    private long checksCounter = 0;

    public Checker(Problem problem) {
        this.problem = problem;
    }


    // --- Verification des contraintes spécifiques ---
    private boolean checkAddConstraintIntervalsStrategy(Constraint c) {
        return c.var1().add(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkSubConstraintIntervalsStrategy(Constraint c) {
        return c.var1().sub(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkMulConstraintIntervalsStrategy(Constraint c) {
        return c.var1().mul(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkDivConstraintIntervalsStrategy(Constraint c) {
        return c.var1().div(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkDiffConstraintIntervalsStrategy(Constraint c) {
        // Pour une contrainte DIFF, var1 et var2 doivent avoir des valeurs différentes
        // On vérifie seulement si les deux variables sont fixées à la même valeur (contradiction)
        if (c.var1().isOneValue() && c.var2().isOneValue()) {
            return c.var1().getMin() != c.var2().getMin();
        }
        // Sinon, la contrainte peut potentiellement être satisfaite
        return true;
    }

    private boolean checkConstraintIntervalsStrategy(Constraint c) {
        return switch (c.constraintType()) {
            case ADD -> checkAddConstraintIntervalsStrategy(c);
            case SUB -> checkSubConstraintIntervalsStrategy(c);
            case MUL -> checkMulConstraintIntervalsStrategy(c);
            case DIV -> checkDivConstraintIntervalsStrategy(c);
            case DIFF -> checkDiffConstraintIntervalsStrategy(c);
            default -> throw new IllegalArgumentException("bad constraint: " + c);
        };
    }

    private boolean checkConstraint(Constraint c) {
        checksCounter++;
        return checkConstraintIntervalsStrategy(c);
    }


    // --- Verification globale ---
    public boolean checkAll() {
        checksCounter = 0;
        for (Constraint c : problem.constraints()) {
            if (!checkConstraint(c)) {
                return false;
            }
        }
        return true;
    }

    // --- Gestion du compteur ---
    public long getChecksCounter() {
        return checksCounter;
    }

    public void resetCounter() {
        checksCounter = 0;
    }
    public boolean checkVariable(Variable v) {
        List<Constraint> related = problem.getConstraintsOf(v);
        for (Constraint c : related) {
            if (!checkConstraint(c)) {
                return false;
            }
        }
        return true;
    }

}
