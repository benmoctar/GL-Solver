# Solver

Solveur de programmation par contraintes développé en Java utilisant une approche de recherche avec backtracking et propagation de contraintes.

## Membres du projet

- BICHARA Moctar Cherif Ambadi
- BELATRECHE Samy
- Jean-Luc Massat (massat) - Encadrant technique du projet

## Description des emprunts

Ce projet implémente un solveur de contraintes basé sur des intervalles avec plusieurs stratégies de réduction :

### Fonctionnalités principales

1. **Système de variables avec intervalles** : Représentation des domaines de variables par des intervalles [min, max]

2. **Contraintes arithmétiques** : Support des contraintes d'addition, soustraction, multiplication et division entre variables

3. **Contraintes de différence (allDiff)** : Implémentation complète de la contrainte "toutes différentes" permettant de garantir que plusieurs variables prennent des valeurs distinctes

4. **Stratégies de réduction** :
   - `DefaultStrategy` : Stratégie de base avec vérification des contraintes
   - `AlwaysReduceStrategy` : Stratégie avec réduction systématique des domaines
   - `ReduceAndCheckIntervalsStrategy` : Stratégie combinant réduction et vérification

5. **Problème des N-Reines** : Résolution du problème classique des N-Reines utilisant les contraintes allDiff sur les colonnes et les diagonales

### Architecture du projet

```
src/main/java/fr/univamu/solver/
├── ISolver.java                    # Interface du solveur
├── Solver.java                     # Implémentation principale du solveur
├── Variable.java                   # Représentation des variables avec intervalles
├── Interval.java                   # Gestion des intervalles
├── Constraint.java                 # Représentation des contraintes
├── ConstraintType.java             # Types de contraintes (ADD, SUB, MUL, DIV, DIFF)
├── Checker.java                    # Vérification des contraintes
├── Reducer.java                    # Réduction des domaines
├── Problem.java                    # Représentation d'un problème
├── ProblemBuilder.java             # Construction de problèmes
├── Solutions.java                  # Gestion des solutions
├── NQueensProblem.java             # Résolution du probleme des N-Reines
├── IStrategy.java
├── DefaultStrategy.java
├── AlwaysReduceStrategy.java
└── ReduceAndCheckIntervalsStrategy.java
```

## Prérequis

- Java 21 ou supérieur
- Gradle 8.x

## Compilation et exécution

### Compiler le projet

```bash
./gradlew build
```

### Exécuter les tests

```bash
./gradlew test
```

### Voir le rapport de tests

```bash
./gradlew test
# Ouvrir build/reports/tests/test/index.html dans un navigateur
```

### Voir la couverture de code (JaCoCo)

```bash
./gradlew test jacocoTestReport
# Ouvrir build/reports/jacoco/test/html/index.html dans un navigateur
```







### Problème des N-Reines


Le problème des N-Reines consiste à placer N reines sur un échiquier N×N tel qu'aucune reine ne puisse en attaquer une autre. L'implémentation utilise trois contraintes allDiff :

1. **Colonnes différentes** : Toutes les reines doivent être sur des colonnes différentes
2. **Diagonales montantes** : `queens[i] + i` doit être différent pour chaque reine
3. **Diagonales descendantes** : `queens[i] - i` doit être différent pour chaque reine

### Résultats pour différentes tailles :

| Taille | Solutions |
|--------|-----------|
| n=1    | 1         |
| n=2    | 0         |
| n=3    | 0         |
| n=4    | 2         |
| n=8    | 92        |

## Implémentation des contraintes DIFF

L'implémentation des contraintes de différence (`allDiff`) a nécessité :

1. **Ajout de la méthode `addAllDiffRelation(Variable... variables)` dans ISolver et Solver**
   - Crée automatiquement des contraintes DIFF entre toutes les paires de variables

2. **Implémentation de `checkDiffConstraintIntervalsStrategy()` dans Checker**
   - Vérifie qu'aucune paire de variables n'est fixée à la même valeur

3. **Implémentation de `reduceDiffConstraint()` dans Reducer**
   - Réduit les domaines des variables lorsqu'une variable est fixée
   - Exclut les valeurs impossibles aux extrémités des intervalles
   - Gère deux conventions de stockage des contraintes DIFF pour compatibilité

4. **Ajout de la méthode `alwaysReduceStrategy()` dans ISolver**
   - Permet d'activer la stratégie de réduction systématique


    

### Stratégies de réduction

La stratégie `AlwaysReduceStrategy` effectue une réduction proactive des domaines :
- Appel de `reducer.reduce()` avant chaque choix de variable
- Propagation en cascade des réductions
- Sauvegarde/restauration des domaines pour le backtracking

## Limitations connues

1. **Contraintes DIFF sur intervalles** : La réduction des contraintes de différence est limitée aux extrémités des intervalles car il n'est pas possible de représenter des "trous" dans les domaines (ex: [1,5]\{3} ne peut pas être représenté).

2. **Performance avec AlwaysReduceStrategy** : Pour certains problèmes, la stratégie de réduction systématique peut être moins efficace que la stratégie par défaut en raison du coût des réductions répétées.

## Licence

Ce projet a été développé dans le cadre d'un cours de Génie Logiciel à l'Université d'Aix-Marseille.

