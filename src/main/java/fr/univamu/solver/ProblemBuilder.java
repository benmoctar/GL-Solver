package fr.univamu.solver;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class ProblemBuilder {

    private final List<Variable> variables = new LinkedList<>();
    private final List<Constraint> constraints = new LinkedList<>();

    public Variable newVar(String name, int min, int max) {
        var v = new Variable(name);
        v.init(min, max);
        variables.add(v);
        return v;
    }

    public Variable newConstant(int value) {
        var v = new Variable();
        v.init(value, value);
        variables.add(v);
        return v;
    }


    public Variable newVar() {
        var v = new Variable();
        v.init(Variable.MIN_VALUE, Variable.MAX_VALUE);
        variables.add(v);
        return v;
    }



    public void addConstraint(char type, Variable result, Variable var1, Variable var2) {
        constraints.add(new Constraint(type, result, var1, var2));
    }

    public Problem build() {
        simplifyTemporaryVariables();
        return new Problem(new ArrayList<>(variables), new ArrayList<>(constraints));
    }

    private boolean isZeroConst(Variable v) {
        return v != null && v.isOneValue() && v.getMin() == 0;
    }

    private Constraint replaceVariable(Constraint c, Variable oldVar, Variable newVar) {
        Variable r = (c.result() == oldVar) ? newVar : c.result();
        Variable v1 = (c.var1() == oldVar) ? newVar : c.var1();
        Variable v2 = (c.var2() == oldVar) ? newVar : c.var2();
        return new Constraint(c.type(), r, v1, v2);
    }

    private void removeUnreferencedAnonymousVariables() {
        var referenced = new java.util.HashSet<Variable>();
        for (var c : constraints) {
            if (c.result() != null) referenced.add(c.result());
            if (c.var1() != null) referenced.add(c.var1());
            if (c.var2() != null) referenced.add(c.var2());
        }
        variables.removeIf(v -> !v.isNamed() && !referenced.contains(v));
    }

    private void simplifyTemporaryVariables() {
        boolean changed;
        do {
            changed = false;

            for (int i = 0; i < constraints.size(); i++) {
                var c = constraints.get(i);

                // Cherche une contrainte d’alias : TMP = 0 + B ou TMP = B + 0
                if (c.type() == '+' && c.result() != null && !c.result().isNamed()) {
                    Variable tmp = c.result();
                    Variable replacement = null;

                    if (isZeroConst(c.var1()) && c.var2() != null) {
                        replacement = c.var2();
                    } else if (isZeroConst(c.var2()) && c.var1() != null) {
                        replacement = c.var1();
                    }

                    if (replacement != null) {
                        // Remplace TMP par replacement dans toutes les contraintes
                        for (int k = 0; k < constraints.size(); k++) {
                            constraints.set(k, replaceVariable(constraints.get(k), tmp, replacement));
                        }

                        // Supprime la contrainte d’alias et TMP inutiles
                        constraints.remove(i);
                        removeUnreferencedAnonymousVariables();

                        changed = true;
                        break;
                    }
                }
            }
        } while (changed);
    }



}
