package fr.univamu.solver;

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

    public void addConstraint(char type, Variable result, Variable var1, Variable var2) {
        constraints.add(new Constraint(type, result, var1, var2));
    }

    public Problem build() {
        return new Problem(variables, constraints);
    }
}
