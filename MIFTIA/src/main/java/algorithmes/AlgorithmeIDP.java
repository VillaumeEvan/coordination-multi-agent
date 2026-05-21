package algorithmes;

import agents.AgentAcheteur;
import model.Coalition;
import java.util.ArrayList;
import java.util.List;

public class AlgorithmeIDP {

    public static List<Coalition> executerIDP(List<AgentAcheteur> agents) {

        int n = agents.size();
        int nbSousEnsembles = 1 << n;

        double[] f = new double[nbSousEnsembles];
        double[] v = new double[nbSousEnsembles];
        int[] bestSplit = new int[nbSousEnsembles]; // mémorise les découpes optimales

        System.out.println("  [IDP] --- ÉTAPE 1 : Calcul des valeurs brutes v(S) ---");
        for (int mask = 1; mask < nbSousEnsembles; mask++) {
            List<AgentAcheteur> membres = getMembresFromMask(mask, agents);
            Coalition c = new Coalition(membres);
            v[mask] = c.calculerValeur();
            f[mask] = v[mask];
            bestSplit[mask] = 0; // par défaut : pas de découpe
            System.out.println("  [IDP] Valeur brute de la coalition " + c + " = " + v[mask]);
        }

        System.out.println("\n  [IDP] --- ÉTAPE 2 : Programmation Dynamique ---");
        for (int mask = 1; mask < nbSousEnsembles; mask++) {
            for (int subMask = mask; subMask > 0; subMask = (subMask - 1) & mask) {
                int s1 = subMask;
                int s2 = mask ^ subMask;

                if (s1 > 0 && s2 > 0) {
                    double valeurCoupe = f[s1] + f[s2];

                    if (valeurCoupe > f[mask]) {
                        f[mask] = valeurCoupe;
                        bestSplit[mask] = s1; // mémorise la découpe optimale
                    }
                }
            }
        }

        System.out.println("\n=== RÉSULTAT FINAL IDP ===");
        System.out.println("Valeur maximale générée : " + f[nbSousEnsembles - 1]);

        // Reconstruction de la meilleure partition
        return reconstruirePartition(nbSousEnsembles - 1, agents, bestSplit);
    }

    private static List<Coalition> reconstruirePartition(int mask, List<AgentAcheteur> agents, int[] bestSplit) {
        List<Coalition> resultat = new ArrayList<>();

        if (bestSplit[mask] == 0) {
            resultat.add(new Coalition(getMembresFromMask(mask, agents)));
        } else {
            int s1 = bestSplit[mask];
            int s2 = mask ^ s1;

            resultat.addAll(reconstruirePartition(s1, agents, bestSplit));
            resultat.addAll(reconstruirePartition(s2, agents, bestSplit));
        }

        return resultat;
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
