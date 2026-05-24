package algorithmes;

import agents.AgentAcheteur;
import model.Coalition;

import java.util.ArrayList;
import java.util.List;

public class AlgorithmeHybride {

    private static double maxValeurGlobale = 0.0;
    private static List<Coalition> meilleureStructure = new ArrayList<>();

    private static double[] v;
    private static double[] bestValueBySize;

    public static List<Coalition> executerHybride(List<AgentAcheteur> agents) {
        maxValeurGlobale = 0.0;
        meilleureStructure.clear();

        int n = agents.size();
        int nbSousEnsembles = 1 << n;

        v = new double[nbSousEnsembles];
        bestValueBySize = new double[n + 1];

        for (int i = 0; i <= n; i++) {
            bestValueBySize[i] = Double.NEGATIVE_INFINITY;
        }

        for (int mask = 1; mask < nbSousEnsembles; mask++) {
            List<AgentAcheteur> membres = getMembresFromMask(mask, agents);
            Coalition c = new Coalition(membres);
            double val = c.calculerValeur();
            v[mask] = val;

            int taille = Integer.bitCount(mask);
            if (val > bestValueBySize[taille]) {
                bestValueBySize[taille] = val;
            }
        }

        List<List<Integer>> partitionsEntiers = genererPartitionsEntiers(n);

        for (List<Integer> partition : partitionsEntiers) {
            System.out.println("  [HYBRIDE] Évaluation (bornée) de la partition de tailles : " + partition);

            double upperBoundPartition = 0.0;
            boolean partitionValide = true;
            for (int taille : partition) {
                if (bestValueBySize[taille] == Double.NEGATIVE_INFINITY) {
                    partitionValide = false;
                    break;
                }
                upperBoundPartition += bestValueBySize[taille];
            }

            if (!partitionValide || upperBoundPartition <= maxValeurGlobale) {
                System.out.println("[HYBRIDE] Partition borne globale : UB=" + upperBoundPartition);
                continue;
            }

            explorerStructuresPourPartition(
                    agents,
                    partition,
                    new ArrayList<>(),
                    0,
                    0.0
            );
        }

        System.out.println("\n=== RÉSULTAT FINAL HYBRIDE ===");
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
                                                        int indexTaille,
                                                        double valeurCourante) {
        if (indexTaille == partitionTailles.size()) {
            if (valeurCourante > maxValeurGlobale) {
                maxValeurGlobale = valeurCourante;
                meilleureStructure = new ArrayList<>(structureCourante);
            }
            return;
        }

        int tailleVoulue = partitionTailles.get(indexTaille);

        double upperBoundLocal = valeurCourante;
        for (int i = indexTaille; i < partitionTailles.size(); i++) {
            int t = partitionTailles.get(i);
            if (bestValueBySize[t] == Double.NEGATIVE_INFINITY) {
                return;
            }
            upperBoundLocal += bestValueBySize[t];
        }

        if (upperBoundLocal <= maxValeurGlobale) {
            return;
        }

        List<List<AgentAcheteur>> combinaisons = genererCombinaisonsDeTaille(agentsRestants, tailleVoulue);

        for (List<AgentAcheteur> combo : combinaisons) {
            Coalition c = new Coalition(combo);
            double valCoalition = c.calculerValeur();

            structureCourante.add(c);

            List<AgentAcheteur> nouveauxRestants = new ArrayList<>(agentsRestants);
            nouveauxRestants.removeAll(combo);

            explorerStructuresPourPartition(
                    nouveauxRestants,
                    partitionTailles,
                    structureCourante,
                    indexTaille + 1,
                    valeurCourante + valCoalition
            );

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

    private static List<AgentAcheteur> getMembresFromMask(int mask, List<AgentAcheteur> agents) {
        List<AgentAcheteur> membres = new ArrayList<>();
        for (int i = 0; i < agents.size(); i++) {
            if ((mask & (1 << i)) != 0) {
                membres.add(agents.get(i));
            }
        }
        return membres;
    }
}
