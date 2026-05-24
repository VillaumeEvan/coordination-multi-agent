package algorithmes;

import agents.AgentAcheteur;
import model.Coalition;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AlgorithmeCouplage {

    public static List<Coalition> formerGroupesCompatibles(List<AgentAcheteur> acheteurs) {
        List<Coalition> structure = new ArrayList<>();
        List<AgentAcheteur> nonAssignes = new ArrayList<>(acheteurs);

        System.out.println("  [COUPLAGE+] Début de l'algorithme glouton multi-membres");

        while (!nonAssignes.isEmpty()) {
            AgentAcheteur a1 = nonAssignes.remove(0);
            String prefA1 = a1.getPreferences().getCompagniePreferee();

            Coalition c = new Coalition();
            c.ajouterMembre(a1);

            System.out.println("  [COUPLAGE+] -> " + a1.getIda() +
                    " cherche des partenaires (Préférence : " + prefA1 + ")");

            Iterator<AgentAcheteur> it = nonAssignes.iterator();
            while (it.hasNext()) {
                AgentAcheteur a2 = it.next();
                String prefA2 = a2.getPreferences().getCompagniePreferee();

                System.out.print("  [COUPLAGE+]      Évaluation de " + a2.getIda() +
                        " (Préférence : " + prefA2 + ") ... ");

                if (prefA1.equals(prefA2)) {
                    System.out.println("COMPATIBLE -> ajouté au groupe !");
                    c.ajouterMembre(a2);
                    it.remove();
                } else {
                    System.out.println("Incompatible.");
                }
            }

            System.out.println("  [COUPLAGE+] => Coalition formée (" +
                    c.getMembres().size() + " membres) : " + c);

            structure.add(c);
        }

        return structure;
    }

}