package fr.univamu.solver;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Variable extends Interval {

    static private long anonymousCounter = 0;
    final private String name;
    final private boolean named;

    // --- Ajouts pour la reduction efficace ---
    private Consumer<Variable> observer;              // observateur (Reducer)
    private final List<Constraint> constraints = new ArrayList<>(); // contraintes liees

    public Variable() {
        named = false;
        name = "_" + (++anonymousCounter);
    }

    public Variable(String _name) {
        named = true;
        name = _name;
    }

    public int getFixedValue() {
        if (isOneValue()) {
            return (getMin());
        }
        throw new IllegalStateException("variable not fixed: " + this);
    }

    @Override
    public String toString() {
        return (String.format("%s%s", this.name, super.toString()));
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    public String getName() {
        return name;
    }

    public boolean isNamed() {
        return named;
    }

    // --- Gestion de l’observateur et des contraintes ---
    public void addConstraint(Constraint c) {
        constraints.add(c);
    }

    public List<Constraint> getConstraints() {
        return constraints;
    }

    public void setObserver(Consumer<Variable> observer) {
        this.observer = observer;
    }

    // --- Extension du comportement de reduce() ---
    @Override
    public boolean reduce(Interval newInterval) {
        boolean changed = super.reduce(newInterval);
        if (changed && observer != null) {
            observer.accept(this); // notifie le Reducer
        }
        return changed;
    }
    public void notifyReducer(Reducer reducer) {
        if (reducer != null) {
            reducer.reduceVariable(this);
        }
    }

}
