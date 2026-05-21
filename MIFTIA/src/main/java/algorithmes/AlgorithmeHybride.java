package algorithmes;

import agents.AgentAcheteur;
import model.Coalition;

import java.util.ArrayList;
import java.util.List;

public class AlgorithmeHybride {

    private static double maxHybrideGlobale = 0.0;
    private static List<Integer> bestMasks = new ArrayList<>();

    public static List<Coalition> executerHybride(List<AgentAcheteur> agents) {
        int n = agents.size();
        int nbSousEnsembles = 1 << n;

        System.out.println("\n  [HYBRIDE] --- ÉTAPE 1 : Précalcul DP ---");
        double[] v = new double[nbSousEnsembles];
        double[] maxValeurPourTaille = new double[n + 1];

        // Mémorisation des valeurs brutes de chaque sous-ensemble en O(2^n)
        for (int mask = 1; mask < nbSousEnsembles; mask++) {
            List<AgentAcheteur> membres = getMembresFromMask(mask, agents);
            int taille = membres.size();
            Coalition c = new Coalition(membres);
            double val = c.calculerValeur();
            v[mask] = val;

            // On retient la meilleure valeur possible pour chaque taille
            if (val > maxValeurPourTaille[taille]) {
                maxValeurPourTaille[taille] = val;
            }
        }

        System.out.println("  [HYBRIDE] --- ÉTAPE 2 : Recherche IP avec Élagage (Pruning) ---");
        List<List<Integer>> partitionsEntiers = genererPartitionsEntiers(n);
        maxHybrideGlobale = 0.0;
        bestMasks.clear();

        for (List<Integer> partition : partitionsEntiers) {
            // Calcul de la borne supérieure (Maximum théorique de cette partition)
            double upperBound = 0;
            for (int taille : partition) {
                upperBound += maxValeurPourTaille[taille];
            }

            // ÉLAGAGE : Si le max théorique est <= à notre meilleur résultat, on ignore la partition entière !
            if (upperBound <= maxHybrideGlobale) {
                System.out.println("  [HYBRIDE] Élagage (Pruning) de la partition " + partition +
                        " (Max possible: " + upperBound + " <= Meilleur actuel: " + maxHybrideGlobale + ")");
                continue;
            }

            System.out.println("  [HYBRIDE] Exploration justifiée pour la partition " + partition);
            explorerSetPartitionsAvecMasks(0, partition, nbSousEnsembles - 1, new ArrayList<>(), v);
        }

        System.out.println("\n=== RÉSULTAT FINAL HYBRIDE ===");
        System.out.println("Valeur maximale générée : " + maxHybrideGlobale);

        List<Coalition> resultats = new ArrayList<>();
        for (int mask : bestMasks) {
            resultats.add(new Coalition(getMembresFromMask(mask, agents)));
        }
        return resultats;
    }

    private static void explorerSetPartitionsAvecMasks(int indexTaille, List<Integer> tailles, int maskRestant,
                                                       List<Integer> structCourante, double[] v) {
        if (indexTaille == tailles.size()) {
            double sum = structCourante.stream().mapToDouble(m -> v[m]).sum(); // Lecture en O(1) grâce à la DP
            if (sum > maxHybrideGlobale) {
                maxHybrideGlobale = sum;
                bestMasks = new ArrayList<>(structCourante);
            }
            return;
        }

        int tailleCible = tailles.get(indexTaille);
        int lowestBit = Integer.lowestOneBit(maskRestant);

        for (int subMask = maskRestant; subMask > 0; subMask = (subMask - 1) & maskRestant) {
            if (Integer.bitCount(subMask) == tailleCible) {

                // Rupture de symétrie pour éviter d'explorer [A, B] puis [B, A] quand les tailles sont identiques
                if (indexTaille > 0 && tailles.get(indexTaille).equals(tailles.get(indexTaille - 1))) {
                    if ((subMask & lowestBit) == 0) continue;
                }

                structCourante.add(subMask);
                explorerSetPartitionsAvecMasks(indexTaille + 1, tailles, maskRestant ^ subMask, structCourante, v);
                structCourante.remove(structCourante.size() - 1);
            }
        }
    }

    private static List<List<Integer>> genererPartitionsEntiers(int n) {
        List<List<Integer>> partitions = new ArrayList<>();
        genererPartitionsRecursif(n, n, new ArrayList<>(), partitions);
        return partitions;
    }

    private static void genererPartitionsRecursif(int n, int max, List<Integer> courante, List<List<Integer>> resultat) {
        if (n == 0) { resultat.add(new ArrayList<>(courante)); return; }
        for (int i = Math.min(max, n); i >= 1; i--) {
            courante.add(i);
            genererPartitionsRecursif(n - i, i, courante, resultat);
            courante.remove(courante.size() - 1);
        }
    }

    private static List<AgentAcheteur> getMembresFromMask(int mask, List<AgentAcheteur> agents) {
        List<AgentAcheteur> membres = new ArrayList<>();
        for (int i = 0; i < agents.size(); i++) {
            if ((mask & (1 << i)) != 0) membres.add(agents.get(i));
        }
        return membres;
    }
}