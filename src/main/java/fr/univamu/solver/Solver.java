package fr.univamu.solver;

import java.util.LinkedList;
import java.util.List;

public class Solver implements ISolver {

    private static final int CHECK_INTERVALS_STRATEGY = 1;
    private static final int REDUCE_AND_CHECK_INTERVALS_STRATEGY = 2;
    private final Solutions solutions = new Solutions();

    private final ProblemBuilder builder = new ProblemBuilder();
    private Problem problem;

    private int strategy = CHECK_INTERVALS_STRATEGY;

    private long solutionsCounter = 0;
    private long nodesCounter = 0;
    private long maxNodes = 1_000_000_000L;
    private boolean verbose = true;
    private boolean modified = false;

    // --- Configuration de la strategie ---
    public void reduceAndCheckIntervalsStrategy() {
        strategy = REDUCE_AND_CHECK_INTERVALS_STRATEGY;
    }

    // --- Verification des contraintes ---
    private boolean checkAddConstraintIntervalsStrategy(Constraint c) {
        return c.var1().add(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkSubConstraintIntervalsStrategy(Constraint c) {
        return c.var1().sub(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkMulConstraintIntervalsStrategy(Constraint c) {
        return c.var1().mul(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkDivConstraintIntervalsStrategy(Constraint c) {
        return c.var1().div(c.var2()).inter(c.result()).isNotEmpty();
    }

    private boolean checkDiffConstraintIntervalsStrategy(Constraint c) {
        var result = c.result();
        var ko = result.equals(c.var1()) && result.isOneValue();
        return !ko;
    }



    private boolean checkConstraintIntervalsStrategy(Constraint c) {
        return switch (c.constraintType()) {
            case ADD -> checkAddConstraintIntervalsStrategy(c);
            case SUB -> checkSubConstraintIntervalsStrategy(c);
            case MUL -> checkMulConstraintIntervalsStrategy(c);
            case DIV -> checkDivConstraintIntervalsStrategy(c);
            case DIFF -> checkDiffConstraintIntervalsStrategy(c);
            default -> throw new IllegalArgumentException("bad constraint: " + c);
        };
    }



    // --- Reduction des contraintes ---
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

    private void reduce(Constraint c) {
        switch (c.constraintType()) {
            case ADD -> reduceAddConstraint(c);
            case SUB -> reduceSubConstraint(c);
            case MUL -> reduceMulConstraint(c);
            default -> {
                // autres types : pas de réduction à ce stade
            }
        }
    }

    private void reduce() {
        if (verbose) {
            System.out.println("Variables before reduction:");
            problem.variables().forEach(System.out::println);
        }

        do {
            modified = false;
            problem.constraints().forEach(this::reduce);
        } while (modified);

        if (verbose) {
            System.out.println("Variables after reduction:");
            problem.variables().forEach(System.out::println);
        }
    }

    // --- Verification des contraintes ---
    private boolean checkConstraint(Constraint c) {
        return switch (strategy) {
            case CHECK_INTERVALS_STRATEGY, REDUCE_AND_CHECK_INTERVALS_STRATEGY -> checkConstraintIntervalsStrategy(c);
            default -> throw new IllegalStateException("bad strategy: " + strategy);
        };
    }

    private boolean checkConstraints() {
        for (Constraint c : problem.constraints()) {
            if (!checkConstraint(c)) {
                return false;
            }
        }
        return true;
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

        if (!checkConstraints()) {
            return;
        }

        var v = findVariable();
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

        int step = 1;
        if (v.getSize() > 1000) {
            if (min < 0 && max >= 0) {
                step = -min;
            } else {
                int mid = (min + max) / 2;
                step = (1 + mid - min);
            }
        }

        for (int value = min; value <= max; value += step) {
            v.init(value, Math.min(value + step - 1, max));
            findSolutions();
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
        builder.addConstraint(ConstraintType.DIFF, a, b, null);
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
        this.solutionsCounter = 0;
        this.nodesCounter = 0;
        this.solutions.clear();

        if (strategy == REDUCE_AND_CHECK_INTERVALS_STRATEGY) {
            reduce();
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

}
