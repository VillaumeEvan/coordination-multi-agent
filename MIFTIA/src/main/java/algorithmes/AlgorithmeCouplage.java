package algorithmes;

import agents.AgentAcheteur;
import model.Coalition;
import java.util.ArrayList;
import java.util.List;

public class AlgorithmeCouplage {

    public static List<Coalition> formerCouplagesCompetitifs(List<AgentAcheteur> acheteurs) {
        List<Coalition> structure = new ArrayList<>();
        List<AgentAcheteur> nonAssignes = new ArrayList<>(acheteurs);

        System.out.println("  [COUPLAGE] Début de l'algorithme glouton (mode compétitif)");

        while (nonAssignes.size() > 1) {
            AgentAcheteur a1 = nonAssignes.remove(0);
            AgentAcheteur meilleurPartenaire = null;
            String prefA1 = a1.getPreferences().getCompagniePreferee();

            System.out.println("  [COUPLAGE] -> " + a1.getIda() + " cherche un partenaire (Préférence publique : " + prefA1 + ")");

            for (AgentAcheteur a2 : nonAssignes) {
                String prefA2 = a2.getPreferences().getCompagniePreferee();
                System.out.print("  [COUPLAGE]      Évaluation de " + a2.getIda() + " (Préférence : " + prefA2 + ") ... ");

                if (prefA1.equals(prefA2)) {
                    System.out.println("MATCH !");
                    meilleurPartenaire = a2;
                    break;
                } else {
                    System.out.println("Incompatible.");
                }
            }

            Coalition c = new Coalition();
            c.ajouterMembre(a1);
            if (meilleurPartenaire != null) {
                nonAssignes.remove(meilleurPartenaire);
                c.ajouterMembre(meilleurPartenaire);
                System.out.println("  [COUPLAGE] => Paire formée : {" + a1.getIda() + ", " + meilleurPartenaire.getIda() + "}");
            } else {
                System.out.println("  [COUPLAGE] => Aucun partenaire trouvé. " + a1.getIda() + " reste seul.");
            }
            structure.add(c);
        }

        if (!nonAssignes.isEmpty()) {
            AgentAcheteur dernier = nonAssignes.get(0);
            System.out.println("  [COUPLAGE] -> " + dernier.getIda() + " est le dernier, il reste seul.");
            Coalition c = new Coalition();
            c.ajouterMembre(dernier);
            structure.add(c);
        }

        return structure;
    }
}