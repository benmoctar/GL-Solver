package fr.univamu.solver;

import java.util.*;

public record Problem(
        List<Variable> variables,
        List<Constraint> constraints,
        Map<Variable, List<Constraint>> varToConstraints
) {
    public List<Constraint> getConstraintsOf(Variable v) {
        return varToConstraints.getOrDefault(v, List.of());
    }
}
