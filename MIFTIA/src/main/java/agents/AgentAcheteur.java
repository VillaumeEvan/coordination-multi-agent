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
        double prixBillet = msg.getOffre().getService().getPrix();

        double budgetMaxDynamique = prixBillet * contraintes.getRatioBudgetMax();

        // Le calcul de prochainPrix se fait proprement ici
        double prochainPrix = (derniereOffreEnvoyee == 0) ? (prixBillet * strategie.getRatioDepart()) : strategie.calculerProchaineOffre(derniereOffreEnvoyee);

        System.out.println(String.format("[%-18s] REÇU        | %s : %.2f€ de %s", id, compagnie, prixRecu, msg.getEmetteur().getIda()));

        // --- RAISONNEMENT SUR LES PRÉFÉRENCES ---
        if (compagnie.equalsIgnoreCase(preferences.getCompagnieEvitee())) {
            System.out.println(String.format("[%-18s] REJET       | %s : Compagnie sur liste noire, arrêt immédiat.", id, compagnie));
            return; // Fin de la négociation
        }

        // --- RAISONNEMENT SUR LE PRIX ---
        // (L'ancienne ligne redondante a été supprimée d'ici)

        if (prixRecu <= budgetMaxDynamique && (derniereOffreEnvoyee == 0 || prixRecu <= derniereOffreEnvoyee)) {
            System.out.println(String.format("[%-18s] ACCEPTE     | %s : Acheté à %.2f€ à %s !", id, compagnie, prixRecu, msg.getEmetteur().getIda()));
            return;
        }

        if (!strategie.peutEncoreSoumettre()) {
            System.out.println(String.format("[%-18s] RUPTURE     | %s : Budget dépassé ou maximum de tentatives atteint.", id, compagnie));
            return;
        }

        if (prochainPrix > budgetMaxDynamique) {
            prochainPrix = budgetMaxDynamique; // Plafonne au budget max calculé
        }

        this.derniereOffreEnvoyee = prochainPrix;
        strategie.incrementerSoumissions();

        // Remplacement de 'nouveauPrix' par 'prochainPrix' dans le log et dans l'Offre
        System.out.println(String.format("[%-18s] CONTRE-OFFRE| %s : Propose %.2f€ à %s (Tentative %d/%d)",
                id, compagnie, prochainPrix, msg.getEmetteur().getIda(), strategie.getNombreSoumissionsActuelles(), strategie.getMaxSoumissions()));

        Offre contreOffre = new Offre(prochainPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}