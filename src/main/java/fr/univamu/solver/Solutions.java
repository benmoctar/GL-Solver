package fr.univamu.solver;

import java.util.ArrayList;
import java.util.List;

/**
 * Gere l'ensemble des solutions d'un probleme de contraintes.
 */
public class Solutions {

    // Liste de solutions, chacune est une liste d'affectations (SolutionEntry)
    private final List<List<SolutionEntry>> allSolutions = new ArrayList<>();

    // Ajoute une nouvelle solution a la collection.

    public void addSolution(List<Variable> variables) {
        List<SolutionEntry> entries = new ArrayList<>();
        for (Variable v : variables) {
            if (v.isNamed()) {
                // On suppose que la variable est instanciee (min = max)
                entries.add(new SolutionEntry(v.getName(), v.getMin()));
            }
        }
        allSolutions.add(entries);
    }

    // Retourne le nombre total de solutions.

    public int count() {
        return allSolutions.size();
    }

    // Affiche toutes les solutions memorisees.

    public void print() {
        int i = 1;
        for (List<SolutionEntry> sol : allSolutions) {
            System.out.println("Solution " + (i++) + " : ");
            for (SolutionEntry entry : sol) {
                System.out.println("  " + entry);
            }
            System.out.println();
        }
        System.out.println("Nombre total de solutions trouvees : " + count());
    }
    public void clear() {
        allSolutions.clear();
    }

    // Retourne la liste des solutions.

    public List<List<SolutionEntry>> getAllSolutions() {
        return allSolutions;
    }
}
