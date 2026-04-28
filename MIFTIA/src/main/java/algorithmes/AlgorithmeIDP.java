package algorithmes;

import agents.AgentAcheteur;
import model.Coalition;
import java.util.ArrayList;
import java.util.List;

public class AlgorithmeIDP {

    public static void executerIDP(List<AgentAcheteur> agents) {
        int n = agents.size();
        int nbSousEnsembles = 1 << n;
        double[] f = new double[nbSousEnsembles];
        double[] v = new double[nbSousEnsembles];

        System.out.println("  [IDP] --- ÉTAPE 1 : Calcul des valeurs brutes v(S) ---");
        for (int mask = 1; mask < nbSousEnsembles; mask++) {
            List<AgentAcheteur> membres = getMembresFromMask(mask, agents);
            Coalition c = new Coalition(membres);
            v[mask] = c.calculerValeur();
            f[mask] = v[mask];
            System.out.println("  [IDP] Valeur brute de la coalition " + c + " = " + v[mask]);
        }

        System.out.println("\n  [IDP] --- ÉTAPE 2 : Programmation Dynamique (Recherche de meilleures partitions) ---");
        for (int mask = 1; mask < nbSousEnsembles; mask++) {
            for (int subMask = mask; subMask > 0; subMask = (subMask - 1) & mask) {
                int s1 = subMask;
                int s2 = mask ^ subMask;

                if (s1 > 0 && s2 > 0) {
                    double valeurCoupe = f[s1] + f[s2];

                    // Si couper le groupe rapporte plus que de rester tel quel
                    if (valeurCoupe > f[mask]) {
                        List<AgentAcheteur> groupeComplet = getMembresFromMask(mask, agents);
                        List<AgentAcheteur> sousGroupe1 = getMembresFromMask(s1, agents);
                        List<AgentAcheteur> sousGroupe2 = getMembresFromMask(s2, agents);

                        System.out.println("  [IDP] AMÉLIORATION TROUVÉE ! Le groupe " + groupeComplet +
                                " gagne plus en se séparant en " + sousGroupe1 + " et " + sousGroupe2);
                        System.out.println("  [IDP] Ancienne valeur : " + f[mask] + " -> Nouvelle valeur : " + f[s1] + " + " + f[s2] + " = " + valeurCoupe);

                        f[mask] = valeurCoupe;
                    }
                }
            }
        }

        System.out.println("\n=== RÉSULTAT FINAL IDP ===");
        System.out.println("Valeur maximale générée par la meilleure structure globale (IDP) : " + f[nbSousEnsembles - 1]);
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