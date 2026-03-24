package agents;

import communication.Message;
import model.Offre;
import model.ContraintesAcheteur;
import model.PreferencesAcheteur;
import negociation.StrategieAcheteur;


public class AgentAcheteur extends Agent {

    private ContraintesAcheteur contraintes;
    private PreferencesAcheteur preferences;
    private negociation.StrategieAcheteur strategie;
    private double derniereOffreEnvoyee = 0;

    public AgentAcheteur(String id, ContraintesAcheteur contraintes, PreferencesAcheteur preferences, StrategieAcheteur strategie) {
        super(id);
        this.contraintes = contraintes;
        this.preferences = preferences;
        this.strategie = strategie;
    }

    @Override
    protected void traiterMessage(Message msg) {
        String compagnie = msg.getOffre().getService().getCompagnie();
        double prixRecu = msg.getOffre().getPrix();

        System.out.println(String.format("[%-18s] REÇU        | %s : %.2f€ de %s", id, compagnie, prixRecu, msg.getEmetteur().getIda()));

        // --- RAISONNEMENT SUR LES PRÉFÉRENCES ---
        if (compagnie.equalsIgnoreCase(preferences.getCompagnieEvitee())) {
            System.out.println(String.format("[%-18s] REJET       | %s : Compagnie sur liste noire, arrêt immédiat.", id, compagnie));
            return; // Fin de la négociation
        }

        // --- RAISONNEMENT SUR LE PRIX ---
        double prochainPrix = (derniereOffreEnvoyee == 0) ? strategie.getValeurDepart() : strategie.calculerProchaineOffre(derniereOffreEnvoyee);

        if (prixRecu <= contraintes.getBudgetMax() && (derniereOffreEnvoyee == 0 || prixRecu <= derniereOffreEnvoyee)) {
            System.out.println(String.format("[%-18s] ACCEPTE     | %s : Acheté à %.2f€ à %s !", id, compagnie, prixRecu, msg.getEmetteur().getIda()));
            return;
        }

        if (!strategie.peutEncoreSoumettre()) {
            System.out.println(String.format("[%-18s] RUPTURE     | %s : Budget dépassé ou maximum de tentatives atteint.", id, compagnie));
            return;
        }

        double nouveauPrix = (derniereOffreEnvoyee == 0) ? strategie.getValeurDepart() : strategie.calculerProchaineOffre(derniereOffreEnvoyee);
        if (nouveauPrix > contraintes.getBudgetMax()) {
            nouveauPrix = contraintes.getBudgetMax();
        }

        this.derniereOffreEnvoyee = nouveauPrix;
        strategie.incrementerSoumissions();

        System.out.println(String.format("[%-18s] CONTRE-OFFRE| %s : Propose %.2f€ à %s (Tentative %d/%d)",
                id, compagnie, nouveauPrix, msg.getEmetteur().getIda(), strategie.getNombreSoumissionsActuelles(), strategie.getMaxSoumissions()));

        Offre contreOffre = new Offre(nouveauPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}