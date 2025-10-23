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
        Variable a = c.result();
        Variable b = c.var1();
        if (a == null || b == null) return;
        // Si l'un des deux domaines est vide ==> inutile d'aller plus loin
        if (a.isEmpty() || b.isEmpty()) return;

        // Cas 1 : A est fixé
        if (a.isOneValue()) {
            int valueA = a.getMin();
            if (b.getMin() == valueA && b.getMax() == valueA) {
                // Cas A=[15,15], B=[15,15] ==> contradiction
                a.init(1, 0); // vide
                b.init(1, 0);
            } else if (b.getMin() == valueA) {
                // Cas A=[10,10], B=[10,11] ==> B=[11,11]
                b.init(valueA + 1, b.getMax());
            } else if (b.getMax() == valueA) {
                // Cas A=[10,10], B=[9,10] ==> B=[9,9]
                b.init(b.getMin(), valueA - 1);
            }
        }

        // Cas 2 : B est fixe
        if (b.isOneValue()) {
            int valueB = b.getMin();
            if (a.getMin() == valueB && a.getMax() == valueB) {
                // Cas A=[15,15], B=[15,15] ==> contradiction
                a.init(1, 0); // vide
                b.init(1, 0);
            } else if (a.getMin() == valueB) {
                // Cas A=[10,20], B=[10,10] ==> A=[11,20]
                a.init(valueB + 1, a.getMax());
            } else if (a.getMax() == valueB) {
                // Cas A=[10,20], B=[20,20] ==> A=[10,19]
                a.init(a.getMin(), valueB - 1);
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
