package fr.univamu.solver;

import java.util.List;

public record Problem(
        List<Variable> variables,
        List<Constraint> constraints
) {}
