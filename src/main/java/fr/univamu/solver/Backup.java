package fr.univamu.solver;

import java.util.HashMap;
import java.util.Map;

public class Backup {
    private final Map<Variable, Interval> savedDomains = new HashMap<>();

    public void backup(Problem problem) {
        savedDomains.clear();
        for (Variable v : problem.variables()) {
            savedDomains.put(v, new Interval(v.getMin(), v.getMax()));
        }
    }

    public void restore() {
        for (var entry : savedDomains.entrySet()) {
            Variable v = entry.getKey();
            Interval i = entry.getValue();
            v.init(i.getMin(), i.getMax());
        }
    }
}
