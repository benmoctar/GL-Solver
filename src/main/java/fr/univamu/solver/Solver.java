package fr.univamu.solver;

import java.util.LinkedList;
import java.util.List;

public class Solver implements ISolver {


    private final Solutions solutions = new Solutions();
    private IStrategy strategy = new DefaultStrategy();

    private final ProblemBuilder builder = new ProblemBuilder();
    private Problem problem;
    private Checker checker;

    //private int strategy = CHECK_INTERVALS_STRATEGY;

    private long solutionsCounter = 0;
    private long nodesCounter = 0;
    private long maxNodes = 1_000_000_000L;
    private boolean verbose = true;
    private boolean modified = false;
    private Reducer reducer;


    @Override
    public void reduceAndCheckIntervalsStrategy() {
        this.strategy = new ReduceAndCheckIntervalsStrategy(this);
    }


    // --- Recherche de variables ---
    private Variable findVariable() {
        Variable best = null;
        for (Variable v : problem.variables()) {
            if (v.isOneValue()) continue;
            if (best == null || v.getSize() < best.getSize()) {
                best = v;
            }
        }
        return best;
    }

    // --- Recherche de solutions ---
    private void findSolutions() {
        if (++nodesCounter > maxNodes) {
            throw new IllegalStateException("too many nodes");
        }

        if (!strategy.check(checker)) {
            return;
        }

        var v = strategy.chooseVariable(problem);

        if (v == null) {

            solutionsCounter++;
            solutions.addSolution(problem.variables());

            if (verbose) {
                System.out.println("Solution " + solutionsCounter + " :");
                problem.variables().stream()
                        .filter(Variable::isNamed)
                        .forEach(System.out::println);
                System.out.println();
            }
            return;
        }

        int min = v.getMin();
        int max = v.getMax();

       /* int step = 1;
        if (v.getSize() > 1000) {
            if (min < 0 && max >= 0) {
                step = -min;
            } else {
                int mid = (min + max) / 2;
                step = (1 + mid - min);
            }
        }*/
        int step = strategy.step(v);


        for (int value = min; value <= max; value += step) {
            strategy.backup(problem);
            v.init(value, Math.min(value + step - 1, max));
            findSolutions();
            strategy.restore();
        }

        v.init(min, max);
    }


    // --- Creation de variables et contraintes ---
    @Override
    public Variable newVar(String name, int min, int max) {
        return builder.newVar(name, min, max);
    }

    public Variable newConstant(int value) {
        return builder.newConstant(value);
    }

    @Override
    public void addAllDiffRelation(Variable... variables) {
        for (int i = 0; i < variables.length; i++) {
            for (int j = i + 1; j < variables.length; j++) {
                builder.addConstraint(ConstraintType.DIFF, null, variables[i], variables[j]);
            }
        }
    }

    private void add(Variable result, Variable a, Variable b) {
        builder.addConstraint(ConstraintType.ADD, result, a, b);
    }

    private void sub(Variable result, Variable a, Variable b) {
        builder.addConstraint(ConstraintType.SUB, result, a, b);
    }

    private void mul(Variable result, Variable a, Variable b) {
        builder.addConstraint(ConstraintType.MUL, result, a, b);
    }

    private void div(Variable result, Variable a, Variable b) {
        builder.addConstraint(ConstraintType.DIV, result, a, b);
    }

    private void diff(Variable a, Variable b) {
        builder.addConstraint(ConstraintType.DIFF, null, a, b);
    }

    // --- Relations logiques  ---
    private void eq(Variable a, Variable b) {
        sub(builder.newConstant(0), a, b);
    }

    private void gt(Variable a, Variable b) {
        sub(builder.newVar("Z", 1, Variable.MAX_VALUE), a, b);
    }

    private void get(Variable a, Variable b) {
        sub(builder.newVar("Z", 0, Variable.MAX_VALUE), a, b);
    }

    private void lt(Variable a, Variable b) {
        gt(b, a);
    }

    private void let(Variable a, Variable b) {
        get(b, a);
    }

    // --- Methodes publiques de relation ---
    @Override
    public void addRelation(Variable a, String relation, int constant) {
        switch (relation) {
            case "=" -> a.init(constant, constant);
            case ">" -> a.init(Math.max(a.getMin(), constant + 1), a.getMax());
            case ">=" -> a.init(Math.max(a.getMin(), constant), a.getMax());
            case "<" -> a.init(a.getMin(), Math.min(a.getMax(), constant - 1));
            case "<=" -> a.init(a.getMin(), Math.min(a.getMax(), constant));
            case "<>" -> diff(a, newConstant(constant));
            default -> throw new IllegalArgumentException("bad relation: " + relation);
        }
    }

    @Override
    public void addRelation(Variable a, String relation, Variable b) {
        switch (relation) {
            case "=" -> eq(a, b);
            case ">" -> gt(a, b);
            case ">=" -> get(a, b);
            case "<" -> lt(a, b);
            case "<=" -> let(a, b);
            case "<>" -> diff(a, b);
            default -> throw new IllegalArgumentException("bad relation: " + relation);
        }
    }

    // --- Construction d'expressions ---
    public Variable expression(Object... terms) {
        var termsList = new LinkedList<>(List.of(terms));
        var result = parseAdditionTerm(termsList);
        if (!termsList.isEmpty()) {
            throw new IllegalArgumentException("bad expression: " + termsList);
        }
        return result;
    }

    private Variable parseSimpleTerm(List<Object> terms) {
        var first = terms.removeFirst();
        if (first instanceof Variable var) return var;
        if (first instanceof Integer cst) return builder.newConstant(cst);
        throw new IllegalArgumentException("bad expression: " + first);
    }

    private boolean parseToken(String token, List<Object> terms) {
        if (!terms.isEmpty() && token.equals(terms.getFirst())) {
            terms.removeFirst();
            return true;
        }
        return false;
    }

    private Variable parseMultiplicationTerm(List<Object> terms) {
        var first = parseSimpleTerm(terms);
        if (parseToken("*", terms)) {
            var second = parseMultiplicationTerm(terms);
            var result = builder.newVar("TMP", Variable.MIN_VALUE, Variable.MAX_VALUE);
            mul(result, first, second);
            return result;
        }
        if (parseToken("/", terms)) {
            var second = parseMultiplicationTerm(terms);
            var result = builder.newVar("TMP", Variable.MIN_VALUE, Variable.MAX_VALUE);
            div(result, first, second);
            return result;
        }
        return first;
    }

    private Variable parseAdditionTerm(List<Object> terms) {
        var first = parseMultiplicationTerm(terms);
        if (parseToken("+", terms)) {
            var second = parseAdditionTerm(terms);
            var result = builder.newVar("TMP", Variable.MIN_VALUE, Variable.MAX_VALUE);
            add(result, first, second);
            return result;
        }
        if (parseToken("-", terms)) {
            var second = parseAdditionTerm(terms);
            var result = builder.newVar("TMP", Variable.MIN_VALUE, Variable.MAX_VALUE);
            sub(result, first, second);
            return result;
        }
        return first;
    }

    // --- Resolution ---
    @Override
    public long solve() {
        this.problem = builder.build();
        this.checker = new Checker(problem);
        this.solutions.clear();
        this.solutionsCounter = 0;
        this.nodesCounter = 0;
        this.reducer = new Reducer(problem);

        for (Variable v : problem.variables()) {
            v.setObserver(reducer::reduceVariable);
        }

        // Appel de la stratégie avant la recherche
        if (!strategy.before(problem)) {
            return 0;
        }

        findSolutions();

        if (verbose) {
            System.out.println("Nombre total de solutions trouvees : " + solutions.count());
        }
        return solutionsCounter;
    }


    // --- Accesseurs ---
    public long getNodesCounter() {
        return nodesCounter;
    }

    public void setMaxNodes(long maxNodes) {
        this.maxNodes = maxNodes;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }
    public Solutions getSolutions() {
        return solutions;
    }
    public Reducer getReducer() {
        return reducer;
    }
    public void alwaysReduceStrategy() {
        strategy = new AlwaysReduceStrategy(this);
    }

}
