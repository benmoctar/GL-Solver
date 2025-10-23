package fr.univamu.solver;

public class DefaultStrategy implements IStrategy {

    @Override
    public boolean before(Problem problem) {
        // Pas de simplification particulière avant la recherche
        return true;
    }

    @Override
    public Variable chooseVariable(Problem problem) {
        // Stratégie : choisir la variable la plus restreinte (petit domaine)
        Variable best = null;
        for (Variable v : problem.variables()) {
            if (v.isOneValue()) continue;
            if (best == null || v.getSize() < best.getSize()) {
                best = v;
            }
        }
        return best;
    }

    // DefaultStrategy.java
    @Override
    public int step(Variable v) {
        int min = v.getMin();
        int max = v.getMax();
        int size = v.getSize();

        int step = 1;
        if (size > 1000) {
            if (min < 0 && max >= 0) {
                step = -min;                 // 1er saut : [-min..0]
            } else {
                int mid = (min + max) / 2;
                step = 1 + (mid - min);      // 1er saut : [min..mid]
            }
        }
        return step;
    }


    @Override
    public boolean check(Checker checker) {
        // Vérification globale après chaque exploration
        return checker.checkAll();
    }
}
