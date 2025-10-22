package fr.univamu.solver;


public record SolutionEntry(String name, int value) {
    @Override
    public String toString() {
        return name + "[" + value + "]";
    }
}
