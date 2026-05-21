package algorithmes;

import agents.AgentAcheteur;
import model.Coalition;

import java.util.ArrayList;
import java.util.List;

public class AlgorithmeIP {

    private static double maxValeurGlobale = 0.0;
    private static List<Coalition> meilleureStructure = new ArrayList<>();

    public static List<Coalition> executerIP(List<AgentAcheteur> agents) {
        maxValeurGlobale = 0.0;
        meilleureStructure.clear();
        int n = agents.size();

        System.out.println("\n  [IP] --- Début de l'exploration par Partitions d'Entiers ---");

        // 1. Génération des partitions d'entiers (ex: 3 -> [3], [2,1], [1,1,1])
        List<List<Integer>> partitionsEntiers = genererPartitionsEntiers(n);

        // 2. Exploration des structures pour chaque partition
        for (List<Integer> partition : partitionsEntiers) {
            System.out.println("  [IP] Évaluation de la structure de tailles : " + partition);
            explorerStructuresPourPartition(agents, partition, new ArrayList<>(), 0);
        }

        System.out.println("\n=== RÉSULTAT FINAL IP ===");
        System.out.println("Valeur maximale générée : " + maxValeurGlobale);
        return meilleureStructure;
    }

    private static List<List<Integer>> genererPartitionsEntiers(int n) {
        List<List<Integer>> partitions = new ArrayList<>();
        genererPartitionsRecursif(n, n, new ArrayList<>(), partitions);
        return partitions;
    }

    private static void genererPartitionsRecursif(int n, int max, List<Integer> courante, List<List<Integer>> resultat) {
        if (n == 0) {
            resultat.add(new ArrayList<>(courante));
            return;
        }
        for (int i = Math.min(max, n); i >= 1; i--) {
            courante.add(i);
            genererPartitionsRecursif(n - i, i, courante, resultat);
            courante.remove(courante.size() - 1);
        }
    }

    private static void explorerStructuresPourPartition(List<AgentAcheteur> agentsRestants,
                                                        List<Integer> partitionTailles,
                                                        List<Coalition> structureCourante,
                                                        int indexTaille) {
        if (indexTaille == partitionTailles.size()) {
            // Évaluation à la volée (pas de DP, donc plus lent sur de grandes instances)
            double valeurStructure = structureCourante.stream().mapToDouble(Coalition::calculerValeur).sum();
            if (valeurStructure > maxValeurGlobale) {
                maxValeurGlobale = valeurStructure;
                meilleureStructure = new ArrayList<>(structureCourante);
            }
            return;
        }

        int tailleVoulue = partitionTailles.get(indexTaille);
        List<List<AgentAcheteur>> combinaisons = genererCombinaisonsDeTaille(agentsRestants, tailleVoulue);

        for (List<AgentAcheteur> combo : combinaisons) {
            Coalition c = new Coalition(combo);
            structureCourante.add(c);

            List<AgentAcheteur> nouveauxRestants = new ArrayList<>(agentsRestants);
            nouveauxRestants.removeAll(combo);

            explorerStructuresPourPartition(nouveauxRestants, partitionTailles, structureCourante, indexTaille + 1);

            structureCourante.remove(structureCourante.size() - 1);
        }
    }

    private static List<List<AgentAcheteur>> genererCombinaisonsDeTaille(List<AgentAcheteur> liste, int taille) {
        List<List<AgentAcheteur>> resultat = new ArrayList<>();
        genererCombinaisonsRecursif(liste, taille, 0, new ArrayList<>(), resultat);
        return resultat;
    }

    private static void genererCombinaisonsRecursif(List<AgentAcheteur> liste, int taille, int debut,
                                                    List<AgentAcheteur> courante, List<List<AgentAcheteur>> resultat) {
        if (courante.size() == taille) {
            resultat.add(new ArrayList<>(courante));
            return;
        }
        for (int i = debut; i < liste.size(); i++) {
            courante.add(liste.get(i));
            genererCombinaisonsRecursif(liste, taille, i + 1, courante, resultat);
            courante.remove(courante.size() - 1);
        }
    }
}