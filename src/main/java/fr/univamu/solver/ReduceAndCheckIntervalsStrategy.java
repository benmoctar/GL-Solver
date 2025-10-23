package fr.univamu.solver;

public class ReduceAndCheckIntervalsStrategy extends DefaultStrategy {

    private final Solver solver;

    public ReduceAndCheckIntervalsStrategy(Solver solver) {
        this.solver = solver;
    }

    @Override
    public boolean before(Problem problem) {
        // On effectue la réduction avant la recherche
        solver.getReducer().reduce();

        return true;
    }

    @Override
    public boolean check(Checker checker) {
        // Vérification classique après chaque exploration
        return checker.checkAll();
    }


}
