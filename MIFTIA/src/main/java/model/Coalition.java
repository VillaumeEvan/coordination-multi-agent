package model;

import agents.AgentAcheteur;
import java.util.ArrayList;
import java.util.List;

public class Coalition {
    private List<AgentAcheteur> membres;

    public Coalition() {
        this.membres = new ArrayList<>();
    }

    public Coalition(List<AgentAcheteur> membres) {
        this.membres = new ArrayList<>(membres);
    }

    public void ajouterMembre(AgentAcheteur a) {
        this.membres.add(a);
    }

    public List<AgentAcheteur> getMembres() {
        return membres;
    }

    // Fonction caractéristique v(S)
    public double calculerValeur() {
        if (membres.isEmpty()) return 0;

        // Chaque membre apporte 2.0% de réduction garantie (au lieu de 20.0)
        double valeurDeBase = membres.size() * 2.0;
        double bonusSynergie = 0.0;

        if (membres.size() > 1) {
            String compRef = membres.get(0).getPreferences().getCompagniePreferee();
            boolean memePreference = true;
            for (AgentAcheteur a : membres) {
                if (!a.getPreferences().getCompagniePreferee().equals(compRef)) {
                    memePreference = false;
                    break;
                }
            }
            if (memePreference) {
                bonusSynergie = membres.size() * 2.0;
            }
        }
        return valeurDeBase + bonusSynergie;
    }

    @Override
    public String toString() {
        List<String> ids = new ArrayList<>();
        for(AgentAcheteur a : membres) ids.add(a.getIda());
        return "{" + String.join(", ", ids) + "}";
    }
}