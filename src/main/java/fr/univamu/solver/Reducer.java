package fr.univamu.solver;

public class Reducer {

    private final Problem problem;
    private boolean modified;

    public Reducer(Problem problem) {
        this.problem = problem;
    }

    // --- Réduction des contraintes ---

    private void reduceAddConstraint(Constraint c) {
        modified = c.result().reduce(c.var1().add(c.var2())) || modified;
        modified = c.var1().reduce(c.result().sub(c.var2())) || modified;
        modified = c.var2().reduce(c.result().sub(c.var1())) || modified;
    }

    private void reduceSubConstraint(Constraint c) {
        modified = c.result().reduce(c.var1().sub(c.var2())) || modified;
        modified = c.var1().reduce(c.result().add(c.var2())) || modified;
        modified = c.var2().reduce(c.var1().sub(c.result())) || modified;
    }

    private void reduceMulConstraint(Constraint c) {
        for (int i = 0; i < 3; i++) {
            modified = c.result().reduce(c.var1().mul(c.var2())) || modified;
            modified = c.var2().reduce(c.result().inverseMul(c.var1())) || modified;
            modified = c.var1().reduce(c.result().inverseMul(c.var2())) || modified;
        }
    }

    private void reduceConstraint(Constraint c) {
        switch (c.constraintType()) {
            case ADD -> reduceAddConstraint(c);
            case SUB -> reduceSubConstraint(c);
            case MUL -> reduceMulConstraint(c);
            case DIFF -> reduceDiffConstraint(c);
            default -> {
                // autres types : pas de réduction à ce stade
            }
        }
    }

    // --- Réduction globale ---
    public void reduce() {
        System.out.println("Variables before reduction:");
        problem.variables().forEach(System.out::println);

        do {
            modified = false;
            problem.constraints().forEach(this::reduceConstraint);
        } while (modified);

        System.out.println("Variables after reduction:");
        problem.variables().forEach(System.out::println);
    }

    private void reduceDiffConstraint(Constraint c) {
        // Gérer les deux conventions pour les contraintes DIFF :
        // 1. Convention tests existants: DIFF(X, Y, null) -> result=X, var1=Y, var2=null
        // 2. Convention addAllDiffRelation: DIFF(null, A, B) -> result=null, var1=A, var2=B

        Variable a, b;

        if (c.result() != null && c.var2() == null) {
            // Convention 1 : result=X, var1=Y
            a = c.result();
            b = c.var1();
        } else {
            // Convention 2 : var1=A, var2=B
            a = c.var1();
            b = c.var2();
        }

        if (a == null || b == null) return;
        if (a.isEmpty() || b.isEmpty()) return;

        // Si A est fixée à une valeur unique
        if (a.isOneValue()) {
            int valueA = a.getMin();

            // Si B est également fixé à la même valeur -> contradiction
            if (b.isOneValue()) {
                if (b.getMin() == valueA) {
                    // Marquer les deux variables comme vides
                    a.init(1, 0);
                    b.init(1, 0);
                    modified = true;
                }
            } else {
                // B n'est pas fixé : on peut exclure valueA s'il est à l'extrémité
                if (b.getMin() == valueA && b.getMax() > valueA) {
                    // Exclure la borne inférieure
                    modified = b.reduce(new Interval(valueA + 1, b.getMax())) || modified;
                } else if (b.getMax() == valueA && b.getMin() < valueA) {
                    // Exclure la borne supérieure
                    modified = b.reduce(new Interval(b.getMin(), valueA - 1)) || modified;
                }
            }
        }

        // Symétrique : si B est fixée
        if (b.isOneValue() && !a.isOneValue()) {
            int valueB = b.getMin();

            if (a.getMin() == valueB && a.getMax() > valueB) {
                // Exclure la borne inférieure
                modified = a.reduce(new Interval(valueB + 1, a.getMax())) || modified;
            } else if (a.getMax() == valueB && a.getMin() < valueB) {
                // Exclure la borne supérieure
                modified = a.reduce(new Interval(a.getMin(), valueB - 1)) || modified;
            }
        }
    }

    // --- Réduction ciblee : a partir d'une variable modifiee ---
    public void reduceVariable(Variable v) {
        if (v == null || v.isEmpty()) return;

        var relatedConstraints = problem.varToConstraints().get(v);
        if (relatedConstraints == null) return;

        modified = false;
        for (Constraint c : relatedConstraints) {
            reduceConstraint(c);
        }

        // Si des changements ont eu lieu, relancer recursivement
        if (modified) {
            for (Constraint c : relatedConstraints) {
                reduceConstraint(c);
            }
        }
    }

}
