package fr.univamu.solver;

public class AlwaysReduceStrategy extends DefaultStrategy {

    private final Solver solver;
    private final Backup backup;

    public AlwaysReduceStrategy(Solver solver) {
        this.solver = solver;
        this.backup = new Backup();
    }

    @Override
    public boolean before(Problem problem) {
        solver.getReducer().reduce(); // réduction initiale
        return true;
    }

    @Override
    public boolean check(Checker checker) {
        return checker.checkAll();
    }

    // Nouvelle méthode appelée à chaque étape de recherche
    public void backup(Problem problem) {
        backup.backup(problem);
    }

    public void restore() {
        backup.restore();
    }

    @Override
    public Variable chooseVariable(Problem problem) {
        // avant de choisir une variable, on réduit
        solver.getReducer().reduce();
        return super.chooseVariable(problem);
    }
}
